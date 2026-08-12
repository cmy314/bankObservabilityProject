# Python 分析工程（独立仓库）

`analytics/` 已从本仓库 **拆分为独立 Git 项目**，与 Java 微服务、Docker、监控配置分离。

| 项 | 说明 |
|----|------|
| 建议仓库名 | `bank-analytics` |
| 迁移步骤 | 见独立仓内 `docs/独立仓库迁移.md` |
| 首次拆出 | 主仓库 `scripts/init-standalone-analytics.ps1` |
| **日常同步** | 主仓库 `scripts/sync-analytics-to-bank-analytics.ps1` → 再在 `F:\bank-analytics` 里 `git commit && git push` |

## 克隆与运行（拆出后）

```bash
git clone https://github.com/你的用户名/bank-analytics.git
cd bank-analytics
python -m venv .venv
pip install -r requirements.txt
cp .env.example .env
python -m bank_analytics v2021-shards --msrt-shards 0,1,2,3 --resource-shards 0,1
```

## 与本仓库（bank-observability-demo）的关系

- **本仓库**：银行演示微服务 + `monitoring/` + 课题 `docs/`（SRS、开题等）
- **bank-analytics**：Alibaba v2021 离线流水线、IF、短窗容量、Kaggle 指南

论文中可写两个仓库地址；实验验证需同时启动本仓库 Docker 与独立仓训练产物 `if_v2021.joblib`。

> 若主仓库仍保留 `analytics/` 子目录，仅为过渡期副本；以独立远程仓库为准。
