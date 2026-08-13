"""
Alibaba v2021 — 模型层（与数据处理解耦）。

职责：四维 Isolation Forest 训练/打分、P95 规则、joblib 持久化、结果图。
"""

from __future__ import annotations

import json
import os
from dataclasses import dataclass
from pathlib import Path

import joblib
import matplotlib.pyplot as plt
import pandas as pd
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler

from bank_analytics.v2021_data import FourDimFeatureSpec


@dataclass
class IsolationForestRunResult:
    scored_df: pd.DataFrame
    model: IsolationForest
    scaler: StandardScaler
    feat_spec: FourDimFeatureSpec
    split_idx: int
    msinstanceid: str
    p95_thresholds: dict[str, float] | None = None


def compute_split_idx(n_rows: int, train_ratio: float) -> int:
    if n_rows <= 0:
        return 0
    idx = int(n_rows * train_ratio)
    return max(1, min(idx, n_rows - 1)) if n_rows > 1 else n_rows


def save_train_eval_split_info(
    instance_df: pd.DataFrame,
    split_idx: int,
    output_dir: str | os.PathLike[str],
    *,
    train_ratio: float,
    msinstanceid: str = "",
) -> str:
    """写入 train_eval_split.json：10h/2h 切分边界，供论文附表。"""
    d = instance_df.sort_values("ds").reset_index(drop=True)
    n = len(d)
    train = d.iloc[:split_idx]
    eval_ = d.iloc[split_idx:]
    t0 = train["ds"].iloc[0] if len(train) else None
    t1 = train["ds"].iloc[-1] if len(train) else None
    t2 = eval_["ds"].iloc[0] if len(eval_) else None
    t3 = eval_["ds"].iloc[-1] if len(eval_) else None

    def _span_hours(a, b) -> float | None:
        if a is None or b is None:
            return None
        return float((b - a).total_seconds() / 3600.0)

    info = {
        "train_ratio": train_ratio,
        "train_ratio_label": f"{train_ratio:.4f} (论文口径 10h 训 + 2h 评请设 TRAIN_RATIO=10/12)",
        "msinstanceid": msinstanceid,
        "total_rows": n,
        "train_rows": int(len(train)),
        "eval_rows": int(len(eval_)),
        "split_idx": split_idx,
        "train_ds_start": str(t0) if t0 is not None else None,
        "train_ds_end": str(t1) if t1 is not None else None,
        "eval_ds_start": str(t2) if t2 is not None else None,
        "eval_ds_end": str(t3) if t3 is not None else None,
        "train_span_hours": _span_hours(t0, t1),
        "eval_span_hours": _span_hours(t2, t3),
        "note": "训练段用于 IF fit、P95、容量回归；评测段仅 predict/告警统计",
    }
    os.makedirs(output_dir, exist_ok=True)
    path = os.path.join(output_dir, "train_eval_split.json")
    Path(path).write_text(json.dumps(info, ensure_ascii=False, indent=2), encoding="utf-8")
    print(
        f"[INFO] 切分: train {len(train)} 行 (~{info['train_span_hours']:.2f}h), "
        f"eval {len(eval_)} 行 (~{info['eval_span_hours']:.2f}h) → {path}"
    )
    return path


def compute_p95_thresholds(
    df: pd.DataFrame,
    split_idx: int,
    rt_key: str,
) -> dict[str, float]:
    train = df.iloc[:split_idx]
    return {
        "cpu": float(train["instance_cpu_usage"].quantile(0.95)),
        "rt": float(train[rt_key].quantile(0.95)),
    }


def _apply_p95_rule_alerts(
    df: pd.DataFrame,
    thresholds: dict[str, float],
    rt_key: str,
) -> pd.Series:
    rule = (df["instance_cpu_usage"] > thresholds["cpu"]) | (df[rt_key] > thresholds["rt"])
    return rule.astype(int)


def run_isolation_forest(
    instance_df: pd.DataFrame,
    feat_spec: FourDimFeatureSpec,
    msinstanceid: str,
    contamination: float,
    train_ratio: float = 0.8,
) -> IsolationForestRunResult:
    d = instance_df.copy()
    X = d[feat_spec.feat_cols].values.astype("float64")
    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    split_idx = compute_split_idx(len(X_scaled), train_ratio)
    model = IsolationForest(
        n_estimators=200,
        contamination=contamination,
        random_state=42,
    )
    model.fit(X_scaled[:split_idx])

    p95_thresholds = compute_p95_thresholds(d, split_idx, feat_spec.rt_key)
    d["if_pred"] = model.predict(X_scaled)
    d["if_score"] = model.decision_function(X_scaled)
    d["rule_alert"] = _apply_p95_rule_alerts(d, p95_thresholds, feat_spec.rt_key)

    return IsolationForestRunResult(
        scored_df=d,
        model=model,
        scaler=scaler,
        feat_spec=feat_spec,
        split_idx=split_idx,
        msinstanceid=msinstanceid,
        p95_thresholds=p95_thresholds,
    )


def save_model_artifact(result: IsolationForestRunResult, output_dir: str | os.PathLike[str]) -> str:
    path = os.path.join(output_dir, "if_v2021.joblib")
    p95 = getattr(result, "p95_thresholds", None) or compute_p95_thresholds(
        result.scored_df, result.split_idx, result.feat_spec.rt_key
    )
    joblib.dump(
        {
            "model": result.model,
            "scaler": result.scaler,
            "feat_cols": result.feat_spec.feat_cols,
            "feat_semantic": result.feat_spec.feat_semantic,
            "rt_key": result.feat_spec.rt_key,
            "msinstanceid_sample": result.msinstanceid,
            "split_idx": result.split_idx,
            "p95_thresholds": p95,
            "note": "四维对齐: QPS/RT/CPU/Memory",
        },
        path,
    )
    print(f"[INFO] 模型已保存 {path}")
    return path


def save_result_plots(scored_df: pd.DataFrame, output_dir: str | os.PathLike[str]) -> None:
    fig, ax = plt.subplots(figsize=(12, 3))
    ax.plot(scored_df["ds"], scored_df["throughput_total"], label="throughput_total")
    ax.legend()
    ax.set_title("v2021 throughput_total (sample instance)")
    fig.tight_layout()
    fig.savefig(os.path.join(output_dir, "fig_v2021_throughput.png"), dpi=150)

    fig2, ax2 = plt.subplots(figsize=(12, 3))
    ax2.plot(scored_df["ds"], scored_df["if_score"], label="IF score (lower = more anomalous)")
    ax2.legend()
    fig2.tight_layout()
    fig2.savefig(os.path.join(output_dir, "fig_v2021_if_score.png"), dpi=150)
