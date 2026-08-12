#!/usr/bin/env python3
"""
将 infer_alerts CSV 与 validation_scenarios.json 中的异常时间窗合并，计算 Precision/Recall/F1。

示例：
  python scripts/merge_validation_labels.py \\
    --infer ../analytics/output/infer_alerts_validation.csv \\
    --scenarios validation_scenarios.json
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import pandas as pd


def _load_infer(path: Path) -> pd.DataFrame:
    df = pd.read_csv(path, low_memory=False)
    if "ds" not in df.columns:
        for c in ("timestamp", "Time", "time"):
            if c in df.columns:
                df["ds"] = pd.to_datetime(df[c], utc=True, errors="coerce")
                break
    else:
        df["ds"] = pd.to_datetime(df["ds"], utc=True, errors="coerce")
    if df["ds"].isna().all():
        raise SystemExit("推理 CSV 缺少可解析的时间列（ds / timestamp / Time）")
    return df.sort_values("ds").reset_index(drop=True)


def _load_scenarios(path: Path) -> list[dict]:
    data = json.loads(path.read_text(encoding="utf-8"))
    return list(data.get("windows", []))


def _label_row(ts: pd.Timestamp, windows: list[dict]) -> int:
    if ts.tzinfo is None:
        ts = ts.tz_localize("UTC")
    else:
        ts = ts.tz_convert("UTC")
    for w in windows:
        start = pd.Timestamp(w["start"], tz="UTC")
        end = pd.Timestamp(w["end"], tz="UTC")
        if start <= ts <= end:
            return int(w.get("y_true", 1))
    return 0


def _metrics(y_true: pd.Series, y_pred: pd.Series) -> dict[str, float]:
    tp = int(((y_true == 1) & (y_pred == 1)).sum())
    fp = int(((y_true == 0) & (y_pred == 1)).sum())
    fn = int(((y_true == 1) & (y_pred == 0)).sum())
    tn = int(((y_true == 0) & (y_pred == 0)).sum())
    prec = tp / (tp + fp) if (tp + fp) else 0.0
    rec = tp / (tp + fn) if (tp + fn) else 0.0
    f1 = 2 * prec * rec / (prec + rec) if (prec + rec) else 0.0
    return {
        "tp": tp,
        "fp": fp,
        "fn": fn,
        "tn": tn,
        "precision": round(prec, 4),
        "recall": round(rec, 4),
        "f1": round(f1, 4),
    }


def main() -> None:
    parser = argparse.ArgumentParser(description="验证窗标签 + IF 告警 → 评估指标")
    parser.add_argument("--infer", type=Path, required=True)
    parser.add_argument("--scenarios", type=Path, default=Path("validation_scenarios.json"))
    parser.add_argument("--out", type=Path, default=Path("../analytics/output/validation_eval.csv"))
    parser.add_argument(
        "--pred-col",
        default="combined_alert",
        help="预测列：combined_alert | if_alert | rule_alert",
    )
    args = parser.parse_args()

    df = _load_infer(args.infer)
    windows = _load_scenarios(args.scenarios)
    if not windows:
        raise SystemExit(f"{args.scenarios} 中 windows 为空，请先填写场景时间")

    if args.pred_col not in df.columns:
        raise SystemExit(f"推理 CSV 无列 {args.pred_col}，现有: {df.columns.tolist()}")

    df["y_true"] = df["ds"].map(lambda t: _label_row(t, windows))
    df["y_pred"] = (df[args.pred_col].astype(int) == 1).astype(int)

    stats = _metrics(df["y_true"], df["y_pred"])
    args.out.parent.mkdir(parents=True, exist_ok=True)
    df.to_csv(args.out, index=False)

    summary_path = args.out.with_name("validation_metrics.json")
    summary = {"pred_col": args.pred_col, "scenarios_file": str(args.scenarios), **stats}
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"[INFO] 评估完成 → {args.out}")
    print(f"[INFO] 指标 → {summary_path}")
    print(
        f"[INFO] Precision={stats['precision']}, Recall={stats['recall']}, F1={stats['f1']} "
        f"(TP={stats['tp']}, FP={stats['fp']}, FN={stats['fn']}, TN={stats['tn']})"
    )


if __name__ == "__main__":
    main()
