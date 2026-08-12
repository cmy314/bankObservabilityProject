# 用例图、ER 图

---

## 1. 用例图（课题视角）

说明：Mermaid 无标准 UML 用例椭圆，采用 **参与者 ──→ 用例** 的等价表达。

```mermaid
flowchart LR
  subgraph actors["参与者"]
    A1((研究人员))
    A2((系统运维))
    A3((模拟客户\n前端/脚本))
    A4((压测工具\nLocust))
  end

  subgraph uc_bank["银行业务模拟"]
    UC1[登录/认证]
    UC2[账户查询与开户]
    UC3[转账充值支付]
    UC4[信贷额度]
    UC5[风控规则维护]
    UC6[商户入驻结算]
    UC7[报表查看]
  end

  subgraph uc_obs["观测与可视化"]
    UC8[查看 Prometheus/Grafana\n指标]
    UC9[采集 JVM/HTTP\n延迟与吞吐]
  end

  subgraph uc_ml["机器学习与时序"]
    UC10[公开数据训练\nIF / Prophet]
    UC11[导出 Prometheus\n构造验证宽表]
    UC12[四维 IF 打分 +\nConnection 规则]
    UC13[容量预测\n支线A 业务量驱动]
    UC14[容量预测\n支线B 纯资源序列]
  end

  subgraph uc_data["数据管理"]
    UC15[db-admin\n受控表维护]
  end

  A3 --> UC1 & UC2 & UC3 & UC4 & UC5 & UC6 & UC7
  A4 --> UC3
  A2 --> UC8 & UC9
  A1 --> UC10 & UC11 & UC12 & UC13 & UC14
  A2 --> UC15
```

---

## 2. ER 图 — MySQL `bank_demo`（`sql/init.sql`）

逻辑关系与脚本一致；`transactions` 与 `accounts` 未声明 FK，图中按业务含义标注可选关联。

```mermaid
erDiagram
  users ||--o{ accounts : "user_id"
  users ||--o{ loans : "biz_user_id"
  users ||--|| loan_credit_limits : "biz_user_id"
  merchants ||--o{ transactions : "merchant_id"

  users {
    BIGINT id PK
    VARCHAR user_id UK
    VARCHAR phone UK
    VARCHAR id_number
    VARCHAR password
    TIMESTAMP created_at
  }

  loan_credit_limits {
    BIGINT id PK
    VARCHAR biz_user_id FK
    DECIMAL credit_limit
    DECIMAL annual_rate
    VARCHAR status
  }

  merchants {
    BIGINT id PK
    VARCHAR merchant_code UK
    VARCHAR merchant_name
    DECIMAL fee_rate
  }

  accounts {
    BIGINT id PK
    VARCHAR user_id FK
    VARCHAR card_no UK
    VARCHAR card_pin
    DECIMAL balance
  }

  loans {
    BIGINT id PK
    VARCHAR biz_user_id FK
    DECIMAL principal
    INT term_months
    VARCHAR status
  }

  transactions {
    BIGINT id PK
    BIGINT from_account_id
    BIGINT to_account_id
    DECIMAL amount
    VARCHAR type
    VARCHAR status
    BIGINT merchant_id FK
    TIMESTAMP created_at
  }
```

> 说明：`transactions.from_account_id`、`to_account_id` 在脚本中**未建外键**，逻辑上引用 `accounts.id`。

---

## 3. 可选：概念层「观测数据」实体（非物理表）

用于论文说明 Prometheus 侧宽表，**不落库**，可与 ER 分开展示。

```mermaid
erDiagram
  METRIC_SERIES {
    string job_name "gateway/auth/..."
    string instance "host:port"
    string metric_name
    double value
    timestamp ts
  }

  FEATURE_ROW {
    timestamp bucket_ts
    float cpu
    float memory
    float qps
    float rt
    float connection "可选"
  }

  MODEL_ARTIFACT {
    string path "if_v2021.joblib"
    string feat_cols
    float contamination
  }

  METRIC_SERIES ||--o{ FEATURE_ROW : "聚合对齐"
  MODEL_ARTIFACT ||--o{ FEATURE_ROW : "推断打分"
```
