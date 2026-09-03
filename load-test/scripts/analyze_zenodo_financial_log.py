#!/usr/bin/env python3
"""
分析 Zenodo financial_queries.csv → Locust 权重与日内节律建议。

下载：https://doi.org/10.5281/zenodo.17454612
放置：load-test/data/financial_queries.csv

示例：
  python scripts/analyze_zenodo_financial_log.py --csv data/financial_queries.csv
"""

from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

import pandas as pd

# Zenodo 三类核心 + 噪声
BALANCE_PATTERNS = ("balance check", "balance_check", "balancecheck")
TRANSFER_PATTERNS = ("transfer",)
PURCHASE_PATTERNS = ("purchase",)
NOISE_PATTERNS = ("audit", "read_system")

TYPE_COL_CANDIDATES = (
    "transaction_type",
    "transaction_pattern",
    "query_type",
    "operation",
    "pattern",
    "type",
    "txn_type",
)
TIME_COL_CANDIDATES = (
    "timestamp",
    "ts",
    "time",
    "datetime",
    "created_at",
    "event_time",
    "query_time",
)

# Balance Check 权重分配到多个读接口（相对比例）
READ_TASK_SPLIT = {
    "query_balance": 0.35,
    "query_history": 0.20,
    "profile": 0.08,
    "credit_limit": 0.12,
    "merchant_list": 0.10,
    "repayment_plan": 0.08,
    "rate_table": 0.07,
}


def _find_col(columns: list[str], candidates: tuple[str, ...]) -> str | None:
    lower = {c.lower(): c for c in columns}
    for cand in candidates:
        if cand in lower:
            return lower[cand]
    for col in columns:
        cl = col.lower()
        for cand in candidates:
            if cand in cl:
                return col
    return None


def _normalize_type(raw: str) -> str:
    s = str(raw).strip().lower()
    if any(p in s for p in BALANCE_PATTERNS):
        return "balance_check"
    if any(p in s for p in TRANSFER_PATTERNS):
        return "transfer"
    if any(p in s for p in PURCHASE_PATTERNS):
        return "purchase"
    if any(p in s for p in NOISE_PATTERNS):
        return "noise"
    return "other"


def _parse_time(series: pd.Series) -> pd.Series:
    if pd.api.types.is_numeric_dtype(series):
        mx = float(series.max())
        unit = "ms" if mx > 1e12 else "s" if mx > 1e9 else None
        if unit == "ms":
            return pd.to_datetime(series, unit="ms", utc=True)
        if unit == "s":
            return pd.to_datetime(series, unit="s", utc=True)
    return pd.to_datetime(series, utc=True, errors="coerce")


def analyze(
    csv_path: Path,
    type_col: str | None,
    time_col: str | None,
    out_dir: Path,
) -> dict:
    df = pd.read_csv(csv_path, low_memory=False)
    print(f"[INFO] 已读入 {len(df)} 行, 列={list(df.columns)}", flush=True)
    df.columns = [str(c).strip().lstrip("\ufeff") for c in df.columns]

    tc = type_col or _find_col(list(df.columns), TYPE_COL_CANDIDATES)
    if not tc:
        raise SystemExit(
            f"无法识别交易类型列。当前列: {df.columns.tolist()}\n"
            "请使用 --type-col 指定（常见值含 transaction_type / pattern）。"
        )

    tm = time_col or _find_col(list(df.columns), TIME_COL_CANDIDATES)
    if not tm:
        raise SystemExit(
            f"无法识别时间列。当前列: {df.columns.tolist()}\n"
            "请使用 --time-col 指定。"
        )

    df["_type"] = df[tc].map(_normalize_type)
    df["_ts"] = _parse_time(df[tm])
    df = df.dropna(subset=["_ts"])

    type_counts = df["_type"].value_counts()
    total = len(df)
    type_mix = (type_counts / total * 100).round(2).to_dict()

    hourly = df.set_index("_ts").resample("1h").size()
    hourly_df = hourly.reset_index()
    hourly_df.columns = ["hour_utc", "event_count"]
    peak = int(hourly.max()) if len(hourly) else 1
    trough = int(hourly[hourly > 0].min()) if (hourly > 0).any() else 1
    peak_ratio = round(peak / max(trough, 1), 2)

    # 缩放为 Locust 整数权重（总和约 100）
    bc = type_mix.get("balance_check", 0.0)
    tr = type_mix.get("transfer", 0.0)
    pu = type_mix.get("purchase", 0.0)
    core_sum = bc + tr + pu
    if core_sum < 1:
        bc, tr, pu = 60.0, 25.0, 15.0
        core_sum = 100.0

    login_w = max(3, int(round(100 * 0.05)))
    write_pool = int(round(100 * (tr + pu) / core_sum * 0.95))
    read_pool = 100 - login_w - write_pool

    transfer_w = max(1, int(round(write_pool * (tr / max(tr + pu, 0.01)))))
    pay_w = max(1, write_pool - transfer_w)

    locust_tasks: dict[str, int] = {"login": login_w, "transfer": transfer_w, "pay": pay_w}
    for task, frac in READ_TASK_SPLIT.items():
        locust_tasks[task] = max(1, int(round(read_pool * frac)))

    # 并发建议：baseline 50，按 peak/trough 缩放 peak
    baseline_u = 50
    peak_u = min(200, int(round(baseline_u * min(peak_ratio, 3.0))))

    out_dir.mkdir(parents=True, exist_ok=True)
    type_mix_path = out_dir / "zenodo_type_mix.csv"
    pd.DataFrame(
        [{"type": k, "count": int(type_counts.get(k, 0)), "pct": type_mix.get(k, 0.0)} for k in type_counts.index]
    ).to_csv(type_mix_path, index=False)
    hourly_path = out_dir / "zenodo_hourly_volume.csv"
    hourly_df.to_csv(hourly_path, index=False)

    payload = {
        "source": "Zenodo 17454612 financial_queries.csv",
        "source_doi": "10.5281/zenodo.17454612",
        "columns_used": {"type_col": tc, "time_col": tm},
        "rows_analyzed": total,
        "type_mix_pct": type_mix,
        "peak_to_trough_ratio": peak_ratio,
        "users_baseline": baseline_u,
        "users_peak": peak_u,
        "locust_tasks": locust_tasks,
        "notes": "weights for ZenodoValidationUser; not used for v2021 training",
    }
    json_path = out_dir / "zenodo_locust_weights.json"
    json_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"[INFO] 行数={total}, 类型列={tc}, 时间列={tm}")
    print(f"[INFO] 类型占比(%): {type_mix}")
    print(f"[INFO] 峰/谷比≈{peak_ratio}, 建议 -u baseline={baseline_u}, peak={peak_u}")
    print(f"[INFO] 已写入 {json_path}")
    print(f"[INFO] 已写入 {type_mix_path}, {hourly_path}")
    return payload


def main() -> None:
    parser = argparse.ArgumentParser(description="Zenodo 金融 OLTP CSV → Locust 权重")
    parser.add_argument("--csv", type=Path, default=Path("data/financial_queries.csv"))
    parser.add_argument("--out", type=Path, default=Path("data"))
    parser.add_argument("--type-col", default=None)
    parser.add_argument("--time-col", default=None)
    args = parser.parse_args()
    print(f"[INFO] 开始分析 csv={args.csv.resolve()}  out={args.out.resolve()}", flush=True)
    if not args.csv.is_file():
        raise SystemExit(
            f"找不到 {args.csv}。请从 https://doi.org/10.5281/zenodo.17454612 下载 financial_queries.csv"
        )
    size_mb = args.csv.stat().st_size / (1024 * 1024)
    print(f"[INFO] 文件大小约 {size_mb:.1f} MB，正在读入（可能几十秒无新输出）...", flush=True)
    analyze(args.csv, args.type_col, args.time_col, args.out)


if __name__ == "__main__":
    main()
