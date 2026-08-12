#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Alibaba cluster-trace-microservices-v2021 数据处理流水线（方案 A · 子模型 1）

**推荐**：同等功能已迁移至 `analytics/` 子工程（PyCharm、.env、CLI），见 `analytics/README.md`。
本脚本仍可单独复制运行。

功能概要：
  1) 读取 MSRTQps（长表）→ pivot 成宽表（各 *_MCR / *_RT）
  2) 读取 MSResource → 与宽表按 (timestamp, msname, msinstanceid) inner merge
  3) 构造吞吐总和、缺失填充、简单阈值告警
  4) 训练 IsolationForest（按时间前 80% 训练，不对整段 shuffle）
  5) 可选：Prophet 预测实例 CPU（需 pip install prophet）

使用前：
  pip install pandas scikit-learn matplotlib joblib pyarrow  # parquet 可选

说明：
  - 若 MSRT/MSResource 列名与脚本不符，请改「配置区」或下方 rename 逻辑。
  - 内存不足时：保持 ONLY_FIRST_MSNAME=True，或减小 MSRT_NROWS。
"""

from __future__ import annotations

import os
from typing import Tuple

import joblib
import matplotlib.pyplot as plt
import pandas as pd
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler

# ---------------------------------------------------------------------------
# 配置区：按你的文件路径修改
# ---------------------------------------------------------------------------
MSRT_PATH = r"E:\data\v2021\MSRTQps_0.csv"
MS_RESOURCE_PATH = r"E:\data\v2021\MSResource_0.csv"

OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "output_v2021")

MSRT_NROWS: int | None = None

ONLY_FIRST_MSNAME = True

IF_CONTAMINATION = 0.02

TRY_PROPHET = False


def ensure_output_dir() -> None:
    os.makedirs(OUTPUT_DIR, exist_ok=True)


def read_msrt(path: str, nrows: int | None) -> Tuple[pd.DataFrame, str]:
    df = pd.read_csv(path, nrows=nrows, low_memory=False)
    df.columns = [str(c).strip().lstrip("\ufeff") for c in df.columns]
    if "Unnamed: 0" in df.columns:
        df = df.drop(columns=["Unnamed: 0"])
    metric_col = "metric" if "metric" in df.columns else "metrics"
    if metric_col not in df.columns:
        raise ValueError(f"找不到 metric/metrics 列，当前列: {df.columns.tolist()}")
    return df, metric_col


def read_ms_resource(path: str) -> pd.DataFrame:
    res = pd.read_csv(path, low_memory=False)
    res.columns = [str(c).strip().lstrip("\ufeff") for c in res.columns]
    if "Unnamed: 0" in res.columns:
        res = res.drop(columns=["Unnamed: 0"])
    rename_map = {}
    if "cpu_utilization" in res.columns and "instance_cpu_usage" not in res.columns:
        rename_map["cpu_utilization"] = "instance_cpu_usage"
    if "memory_utilization" in res.columns and "instance_memory_usage" not in res.columns:
        rename_map["memory_utilization"] = "instance_memory_usage"
    if rename_map:
        res = res.rename(columns=rename_map)
    need = {"timestamp", "msname", "msinstanceid", "instance_cpu_usage", "instance_memory_usage"}
    missing = need - set(res.columns)
    if missing:
        raise ValueError(f"MSResource 缺少列 {missing}，实际列: {res.columns.tolist()}")
    return res


def pivot_msrt(sub: pd.DataFrame, metric_col: str) -> pd.DataFrame:
    wide = sub.pivot_table(
        index=["timestamp", "msname", "msinstanceid"],
        columns=metric_col,
        values="value",
        aggfunc="mean",
    )
    wide = wide.reset_index()
    wide.columns.name = None
    return wide


def main() -> None:
    ensure_output_dir()

    df, metric_col = read_msrt(MSRT_PATH, MSRT_NROWS)
    if ONLY_FIRST_MSNAME:
        top_ms = df["msname"].value_counts().index[0]
        sub = df[df["msname"] == top_ms].copy()
        print(f"[INFO] 仅使用 msname = {top_ms[:16]}... ，子集行数 = {len(sub)}")
    else:
        sub = df.copy()

    wide = pivot_msrt(sub, metric_col)
    print(f"[INFO] wide shape = {wide.shape}")

    res = read_ms_resource(MS_RESOURCE_PATH)
    try:
        merged = wide.merge(
            res,
            on=["timestamp", "msname", "msinstanceid"],
            how="inner",
            validate="many_to_one",
        )
    except pd.errors.MergeError:
        merged = wide.merge(
            res,
            on=["timestamp", "msname", "msinstanceid"],
            how="inner",
        )
    print(f"[INFO] merged shape = {merged.shape}")

    mcr_cols = [c for c in merged.columns if str(c).endswith("_MCR")]
    merged["throughput_total"] = merged[mcr_cols].sum(axis=1, min_count=1)

    numeric_candidates = (
        ["throughput_total", "instance_cpu_usage", "instance_memory_usage"]
        + mcr_cols
        + [c for c in merged.columns if str(c).endswith("_RT")]
    )
    for c in numeric_candidates:
        if c in merged.columns:
            merged[c] = pd.to_numeric(merged[c], errors="coerce").fillna(0.0)

    merged["ds"] = pd.to_datetime(merged["timestamp"], unit="ms", utc=True)
    merged = merged.sort_values(["msinstanceid", "ds"]).reset_index(drop=True)

    base_out = os.path.join(OUTPUT_DIR, "merged_v2021")
    try:
        merged.to_parquet(base_out + ".parquet", index=False)
        print(f"[INFO] 已保存 {base_out}.parquet")
    except Exception as e:
        print(f"[WARN] Parquet 不可用 ({e})，改存 CSV")
        merged.to_csv(base_out + ".csv", index=False)

    inst = merged["msinstanceid"].value_counts().index[0]
    d = merged[merged["msinstanceid"] == inst].copy()
    print(f"[INFO] IF 使用实例 msinstanceid = {inst[:16]}... ，行数 = {len(d)}")

    feat_cols = [
        "throughput_total",
        "instance_cpu_usage",
        "instance_memory_usage",
        "HTTP_RT",
        "consumerRPC_RT",
        "providerRPC_RT",
    ]
    feat_cols = [c for c in feat_cols if c in d.columns]
    if len(feat_cols) < 2:
        raise RuntimeError(f"可用特征列过少: {feat_cols}")

    X = d[feat_cols].values.astype("float64")
    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    split_idx = int(len(X_scaled) * 0.8)
    X_train = X_scaled[:split_idx]

    model = IsolationForest(
        n_estimators=200,
        contamination=IF_CONTAMINATION,
        random_state=42,
    )
    model.fit(X_train)

    d["if_pred"] = model.predict(X_scaled)
    d["if_score"] = model.decision_function(X_scaled)

    train_cpu_thr = d.iloc[:split_idx]["instance_cpu_usage"].quantile(0.95)
    rt_col = "HTTP_RT" if "HTTP_RT" in d.columns else feat_cols[-1]
    train_rt_thr = d.iloc[:split_idx][rt_col].quantile(0.95)
    d["rule_alert"] = (
        (d["instance_cpu_usage"] > train_cpu_thr) | (d[rt_col] > train_rt_thr)
    ).astype(int)

    joblib.dump(
        {"model": model, "scaler": scaler, "feat_cols": feat_cols, "msinstanceid_sample": inst},
        os.path.join(OUTPUT_DIR, "if_v2021.joblib"),
    )
    print(f"[INFO] 模型已保存 {os.path.join(OUTPUT_DIR, 'if_v2021.joblib')}")

    fig, ax = plt.subplots(figsize=(12, 3))
    ax.plot(d["ds"], d["throughput_total"], label="throughput_total")
    ax.legend()
    ax.set_title("v2021 throughput_total (sample instance)")
    fig.tight_layout()
    fig.savefig(os.path.join(OUTPUT_DIR, "fig_v2021_throughput.png"), dpi=150)

    fig2, ax2 = plt.subplots(figsize=(12, 3))
    ax2.plot(d["ds"], d["if_score"], label="IF score (lower = more anomalous)")
    ax2.legend()
    fig2.tight_layout()
    fig2.savefig(os.path.join(OUTPUT_DIR, "fig_v2021_if_score.png"), dpi=150)

    print("[INFO] v2021 流水线完成，输出目录:", OUTPUT_DIR)

    if not TRY_PROPHET:
        return
    try:
        from prophet import Prophet
    except ImportError:
        print("[WARN] 未安装 prophet，跳过。安装: pip install prophet")
        return

    pt = d[["ds", "instance_cpu_usage", "throughput_total"]].rename(
        columns={"instance_cpu_usage": "y"}
    )
    m = Prophet()
    m.add_regressor("throughput_total")
    m.fit(pt.iloc[:split_idx])
    future = m.predict(pt.iloc[split_idx:])
    fig3 = m.plot(future)
    fig3.savefig(os.path.join(OUTPUT_DIR, "fig_v2021_prophet_cpu.png"), dpi=150)
    print("[INFO] Prophet 图已保存 fig_v2021_prophet_cpu.png")


if __name__ == "__main__":
    main()
