#!/usr/bin/env python3
"""
分析 Zenodo financial_queries.csv → Locust 权重与日内节律建议。

下载：https://doi.org/10.5281/zenodo.17454612
放置：load-test/data/financial_queries.csv

该 CSV 是「查询日志」不是「一笔一行」：
  event_type  = 业务模式（purchase_success / transfer_success / balance_check_success / noise_audit）
  query_type  = SQL 步骤名（read_user_profile 等），不能当交易类型

示例：
  py -3 -u scripts/analyze_zenodo_financial_log.py --csv data/financial_queries.csv --out data
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import pandas as pd

BALANCE_PATTERNS = ("balance check", "balance_check", "balancecheck")
TRANSFER_PATTERNS = ("transfer",)
PURCHASE_PATTERNS = ("purchase",)
NOISE_PATTERNS = ("audit", "read_system", "noise")

# event_type 必须优先于 query_type，否则会把几乎全部行标成 other
TYPE_COL_CANDIDATES = (
    "event_type",
    "transaction_type",
    "transaction_pattern",
    "operation",
    "pattern",
    "txn_type",
    "type",
    "query_type",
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
    if any(p in s for p in NOISE_PATTERNS):
        return "noise"
    if any(p in s for p in BALANCE_PATTERNS):
        return "balance_check"
    if any(p in s for p in TRANSFER_PATTERNS):
        return "transfer"
    if any(p in s for p in PURCHASE_PATTERNS):
        return "purchase"
    return "other"


def _save_df(df: pd.DataFrame, path: Path) -> Path:
    """Excel 占用文件时 Windows 会 PermissionError，改写到 *_new.csv。"""
    try:
        df.to_csv(path, index=False)
        return path
    except PermissionError:
        alt = path.with_name(path.stem + "_new" + path.suffix)
        df.to_csv(alt, index=False)
        print(
            f"[WARN] 无法写入 {path}（请关闭 Excel 中已打开的该文件）。已改写到 {alt}",
            flush=True,
        )
        return alt


def _parse_time(series: pd.Series) -> pd.Series:
    if pd.api.types.is_numeric_dtype(series):
        mx = float(series.max())
        unit = "ms" if mx > 1e12 else "s" if mx > 1e9 else None
        if unit == "ms":
            return pd.to_datetime(series, unit="ms", utc=True)
        if unit == "s":
            return pd.to_datetime(series, unit="s", utc=True)
    return pd.to_datetime(series, utc=True, errors="coerce")


def _mix_frame(df: pd.DataFrame, mix_unit: str) -> pd.DataFrame:
    """transaction：一笔业务一行（推荐 Locust）；query：每条 SQL 一行。"""
    if mix_unit == "transaction" and "transaction_id" in df.columns:
        return df.sort_values(["transaction_id", "step"] if "step" in df.columns else ["transaction_id"]).drop_duplicates(
            "transaction_id", keep="first"
        )
    return df


def analyze(
    csv_path: Path,
    type_col: str | None,
    time_col: str | None,
    out_dir: Path,
    mix_unit: str,
) -> dict:
    df = pd.read_csv(csv_path, low_memory=False)
    print(f"[INFO] 已读入 {len(df)} 行, 列={list(df.columns)}", flush=True)
    df.columns = [str(c).strip().lstrip("\ufeff") for c in df.columns]

    if "event_type" in df.columns and type_col is None:
        tc = "event_type"
    else:
        tc = type_col or _find_col(list(df.columns), TYPE_COL_CANDIDATES)
    if not tc:
        raise SystemExit(
            f"无法识别交易类型列。当前列: {df.columns.tolist()}\n"
            "请使用 --type-col event_type（不要用 query_type）。"
        )
    if tc.lower() == "query_type":
        print(
            "[WARN] 正在使用 query_type。它是 SQL 步骤名，不是 Purchase/Transfer/Balance Check。"
            "请改用 --type-col event_type。",
            flush=True,
        )

    tm = time_col or _find_col(list(df.columns), TIME_COL_CANDIDATES)
    if not tm:
        raise SystemExit(
            f"无法识别时间列。当前列: {df.columns.tolist()}\n"
            "请使用 --time-col timestamp。"
        )

    df["_type"] = df[tc].map(_normalize_type)
    df["_ts"] = _parse_time(df[tm])
    df = df.dropna(subset=["_ts"])

    print(f"[INFO] {tc} 原始取值:\n{df[tc].value_counts().to_string()}", flush=True)

    mix_df = _mix_frame(df, mix_unit)
    type_counts = mix_df["_type"].value_counts()
    total = len(mix_df)
    type_mix = (type_counts / total * 100).round(2).to_dict()
    if type_mix.get("other", 0) >= 20:
        print(
            f"[WARN] other 占比 {type_mix.get('other')}%，类型列可能仍不对。应看到 purchase/transfer/balance_check。",
            flush=True,
        )

    hourly = df.set_index("_ts").resample("1h").size()
    hourly_df = hourly.reset_index()
    hourly_df.columns = ["hour_utc", "event_count"]
    peak = int(hourly.max()) if len(hourly) else 1
    trough = int(hourly[hourly > 0].min()) if (hourly > 0).any() else 1
    peak_ratio = round(peak / max(trough, 1), 2)

    bc = type_mix.get("balance_check", 0.0)
    tr = type_mix.get("transfer", 0.0)
    pu = type_mix.get("purchase", 0.0)
    core_sum = bc + tr + pu
    if core_sum < 1:
        bc, tr, pu = 60.0, 25.0, 15.0
        core_sum = 100.0
        print("[WARN] 核心三类占比过低，Locust 权重回退为 60/25/15（查/转/付）。", flush=True)

    login_w = max(3, int(round(100 * 0.05)))
    write_pool = int(round(100 * (tr + pu) / core_sum * 0.95))
    read_pool = 100 - login_w - write_pool

    transfer_w = max(1, int(round(write_pool * (tr / max(tr + pu, 0.01)))))
    pay_w = max(1, write_pool - transfer_w)

    locust_tasks: dict[str, int] = {"login": login_w, "transfer": transfer_w, "pay": pay_w}
    for task, frac in READ_TASK_SPLIT.items():
        locust_tasks[task] = max(1, int(round(read_pool * frac)))

    baseline_u = 50
    peak_u = min(200, int(round(baseline_u * min(peak_ratio, 3.0))))

    out_dir.mkdir(parents=True, exist_ok=True)
    type_mix_path = _save_df(
        pd.DataFrame(
            [{"type": k, "count": int(type_counts.get(k, 0)), "pct": type_mix.get(k, 0.0)} for k in type_counts.index]
        ),
        out_dir / "zenodo_type_mix.csv",
    )
    hourly_path = _save_df(hourly_df, out_dir / "zenodo_hourly_volume.csv")

    if "query_type" in df.columns:
        qvc = df["query_type"].value_counts()
        qpath = _save_df(
            pd.DataFrame(
                {"query_type": qvc.index, "count": qvc.values, "pct": (qvc / len(df) * 100).round(2).values}
            ),
            out_dir / "zenodo_query_type_mix.csv",
        )
        print(f"[INFO] SQL 步骤占比（附录，不用于 Locust）→ {qpath}", flush=True)

    payload = {
        "source": "Zenodo 17454612 financial_queries.csv",
        "source_doi": "10.5281/zenodo.17454612",
        "columns_used": {"type_col": tc, "time_col": tm},
        "mix_unit": mix_unit if (mix_unit == "query" or "transaction_id" in df.columns) else "query",
        "query_rows": int(len(df)),
        "mix_rows": int(total),
        "rows_analyzed": int(total),
        "type_mix_pct": type_mix,
        "peak_to_trough_ratio": peak_ratio,
        "users_baseline": baseline_u,
        "users_peak": peak_u,
        "locust_tasks": locust_tasks,
        "notes": (
            "Locust 比例按业务笔数（transaction_id）统计；小时量按查询行统计。"
            "weights for ZenodoValidationUser; not used for v2021 training"
        ),
    }
    json_path = out_dir / "zenodo_locust_weights.json"
    json_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"[INFO] 统计单位={payload['mix_unit']}  mix行数={total}  查询行数={len(df)}  类型列={tc}  时间列={tm}", flush=True)
    print(f"[INFO] 类型占比(%): {type_mix}", flush=True)
    print(f"[INFO] 峰/谷比≈{peak_ratio}, 建议 -u baseline={baseline_u}, peak={peak_u}", flush=True)
    print(f"[INFO] locust_tasks={locust_tasks}", flush=True)
    print(f"[INFO] 已写入 {json_path}", flush=True)
    print(f"[INFO] 已写入 {type_mix_path}, {hourly_path}", flush=True)
    return payload


def main() -> None:
    parser = argparse.ArgumentParser(description="Zenodo 金融 OLTP CSV → Locust 权重")
    parser.add_argument("--csv", type=Path, default=Path("data/financial_queries.csv"))
    parser.add_argument("--out", type=Path, default=Path("data"))
    parser.add_argument("--type-col", default=None, help="默认 event_type；不要用 query_type")
    parser.add_argument("--time-col", default=None)
    parser.add_argument(
        "--mix-unit",
        choices=("transaction", "query"),
        default="transaction",
        help="transaction=按业务笔数（推荐）；query=按 SQL 行",
    )
    args = parser.parse_args()
    print(f"[INFO] 开始分析 csv={args.csv.resolve()}  out={args.out.resolve()}", flush=True)
    if not args.csv.is_file():
        raise SystemExit(
            f"找不到 {args.csv}。请从 https://doi.org/10.5281/zenodo.17454612 下载 financial_queries.csv"
        )
    size_mb = args.csv.stat().st_size / (1024 * 1024)
    print(f"[INFO] 文件大小约 {size_mb:.1f} MB，正在读入...", flush=True)
    analyze(args.csv, args.type_col, args.time_col, args.out, args.mix_unit)


if __name__ == "__main__":
    main()
