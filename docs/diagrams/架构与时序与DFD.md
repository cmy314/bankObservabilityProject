# 系统架构图、数据流图、时序图

下列图源：**bank-observability-demo** 银行业务系统 + **监控模块** + **机器学习模块**（`analytics/`）。

> **Draw.io（推荐导出 Word/答辩用）**：打开 [`系统总体架构图-三模块数据流.drawio`](./系统总体架构图-三模块数据流.drawio) → 文件 → 导出为 PNG/SVG。  
> **Mermaid**：复制下文代码到 [mermaid.live](https://mermaid.live)，或 VS Code 安装 **Markdown Preview Mermaid Support** 预览。

---

## 0. 系统总体架构图（完整版 · 数据流）

三大模块并列：**银行业务系统**（运行时）、**监控模块**（指标采集与展示）、**机器学习模块**（离线训练 + 演示系统验证）。微服务仅标注中文名称，不展开 REST 接口。

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'fontSize': '15px', 'fontFamily': 'Microsoft YaHei, sans-serif'}}}%%
flowchart TB
  subgraph L1[" "]
    direction TB

    subgraph ACCESS["接入层"]
      direction LR
      U(["👤 用户 / 运营人员"])
      FE["Vue 业务前端"]
      LT["Locust 压测"]
    end

    subgraph BIZ["银行业务系统 · 运行时"]
      direction TB
      GW["API 网关"]
      subgraph MS["微服务集群 · Spring Boot"]
        direction LR
        S1["认证服务"]
        S2["账户服务"]
        S3["交易服务"]
        S4["借贷服务"]
        S5["风控服务"]
        S6["报表服务"]
        S7["商户服务"]
      end
      DBA["数据库管理服务\n不参与指标采集"]
      MYSQL[("MySQL\n业务库 bank_demo")]
    end

    subgraph MON["监控模块 · monitoring/"]
      direction TB
      M1["指标产生\nMicrometer 埋点\nHTTP / JVM / 进程资源"]
      M2["指标暴露\nActuator → Prometheus 文本格式"]
      M3["Prometheus\n定时抓取 · prometheus.yml"]
      TSDB[("TSDB 时序库\nDocker 卷 prometheus_data")]
      M4["Grafana\nPromQL 查询 · 预置大盘"]
    end

    subgraph ML["机器学习模块 · analytics/"]
      direction TB
      subgraph ML_TRAIN["路径 A · 离线训练"]
        direction LR
        CSV[("公开数据集\nAlibaba v2021 CSV")]
        PIPE["数据处理 · 特征工程\n孤立森林 / Prophet"]
        ART[("模型与图表\njoblib · PNG · 宽表")]
      end
      subgraph ML_VALID["路径 B · 演示系统验证"]
        direction LR
        EXP["Prometheus API\nquery_range 导出宽表"]
        INF["加载模型 + 推理\nP95 规则 · Connection 规则"]
        RPT["验证结果\n突发 / 持续 / 趋势"]
      end
    end
  end

  U --> FE
  FE -->|"① 业务 HTTP 请求"| GW
  LT -->|"① 模拟负载（造异常场景）"| GW
  GW -->|"② 路由转发"| MS
  S1 & S2 & S3 & S4 & S5 & S6 & S7 -->|"③ 读写业务数据"| MYSQL
  DBA -->|"③ 库表维护"| MYSQL

  MS -->|"④ 请求处理时自动记录指标"| M1
  GW --> M1
  M1 -->|"⑤ 聚合为可导出指标"| M2
  M2 -->|"⑥ 抓取 scrape 每 15s"| M3
  M3 -->|"⑦ 写入持久化"| TSDB
  M4 -->|"⑧ PromQL 只读查询"| M3
  TSDB -->|"⑪ 按时间窗拉取"| EXP

  CSV -->|"⑨ 训练读盘"| PIPE
  PIPE -->|"⑩ 写出"| ART
  ART -->|"⑫ 加载已训练模型"| INF
  EXP --> INF
  INF -->|"⑬ 联合判定"| RPT

  classDef access fill:#ECEFF1,stroke:#546E7A,stroke-width:2px,color:#263238
  classDef biz fill:#E3F2FD,stroke:#1565C0,stroke-width:2px,color:#0D47A1
  classDef mon fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px,color:#1B5E20
  classDef ml fill:#FFF8E1,stroke:#EF6C00,stroke-width:2px,color:#E65100
  classDef store fill:#F3E5F5,stroke:#6A1B9A,stroke-width:2px,color:#4A148C

  class U,FE,LT access
  class GW,S1,S2,S3,S4,S5,S6,S7,DBA biz
  class M1,M2,M3,M4 mon
  class CSV,PIPE,ART,EXP,INF,RPT ml
  class MYSQL,CSV,ART,TSDB store
```

### 数据流编号说明

| 编号 | 数据内容 | 起止 |
|:----:|----------|------|
| ① | 业务请求 / 压测流量 | 接入层 → API 网关 |
| ② | 路由后的内部调用 | 网关 → 各微服务 |
| ③ | SQL 持久化 | 微服务 / 库管服务 → MySQL |
| ④⑤ | 运行时指标（QPS、延迟、5xx、CPU 等） | 微服务内 Micrometer → Actuator 端点 |
| ⑥⑦ | 抓取后的时序样本 | Prometheus → TSDB（Docker 卷） |
| ⑧ | 可视化查询 | Grafana → Prometheus（不存业务指标） |
| ⑨⑩ | 公开 CSV → 模型文件 | **训练路径**，与演示系统解耦 |
| ⑪⑫⑬ | 演示系统时间窗指标 → 打分与规则 | **验证路径**，依赖 ①～⑦ 已产生的 TSDB 数据 |

---

## 1. 模块边界图（监控 · 机器学习 独立展开）

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'fontSize': '14px'}}}%%
flowchart LR
  subgraph BIZ2["银行业务系统"]
    direction TB
    APP["网关 + 七个业务微服务\n处理交易 / 账户 / 风控等"]
    APP --> DB2[("MySQL")]
  end

  subgraph MON2["监控模块"]
    direction TB
    SCR["配置\nmonitoring/prometheus/prometheus.yml"]
    STO[("TSDB 存储\n容器卷 prometheus_data")]
    VIS["Grafana 大盘\nbank-dashboard.json"]
    SCR --> PROM2["Prometheus"]
    PROM2 --> STO
    VIS --> PROM2
  end

  subgraph ML2["机器学习模块"]
    direction TB
    T2["训练：analytics/data/*.csv"]
    V2["验证：Prometheus HTTP API"]
    O2[("output/ 模型与报告")]
    T2 --> CORE["bank_analytics 流水线"]
    CORE --> O2
    V2 --> CORE
  end

  APP -.->|"指标端点"| PROM2
  STO -.->|"query_range"| V2

  classDef biz fill:#E3F2FD,stroke:#1565C0,stroke-width:2px
  classDef mon fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px
  classDef ml fill:#FFF8E1,stroke:#EF6C00,stroke-width:2px
  class BIZ2 biz
  class MON2 mon
  class ML2 ml
```

---

## 2. 系统架构图（分层简版）

```mermaid
flowchart TB
  subgraph clients["接入层"]
    U[用户]
    FE[Vue 前端]
    LT[Locust 压测]
  end

  subgraph edge["银行业务 · 网关"]
    GW[API 网关]
  end

  subgraph svc["银行业务 · 微服务"]
    direction LR
    AUTH[认证服务]
    ACC[账户服务]
    TXN[交易服务]
    LOAN[借贷服务]
    RISK[风控服务]
    RPT[报表服务]
    MER[商户服务]
  end

  subgraph data["数据层"]
    MYSQL[(MySQL)]
  end

  subgraph mon_simp["监控模块"]
    PROM[Prometheus]
    GRAF[Grafana]
  end

  subgraph ml_simp["机器学习模块"]
    PY[Python analytics]
    DS[(公开 CSV)]
    OUT[(模型产物)]
  end

  U --> FE
  FE -->|"业务流量"| GW
  LT -->|"压测流量"| GW
  GW --> AUTH & ACC & TXN & LOAN & RISK & RPT & MER
  AUTH & ACC & TXN & LOAN & RISK & RPT & MER --> MYSQL

  AUTH & ACC & TXN & LOAN & RISK & RPT & MER -.->|"指标暴露"| PROM
  GW -.-> PROM
  GRAF -->|"查询"| PROM

  PY -->|"训练读入"| DS
  PY --> OUT
  PROM -.->|"验证导出"| PY
```

---

## 3. 数据流图 DFD — 0 层（上下文）

```mermaid
flowchart LR
  subgraph sources["外部实体"]
    E1[用户 / 前端]
    E2[压测工具]
    E3[研究人员]
    E4[(公开数据集)]
  end

  P_BIZ((银行业务系统))
  P_MON((监控模块))
  P_ML((机器学习模块))

  E1 -->|业务请求| P_BIZ
  E2 -->|负载压力| P_BIZ
  P_BIZ -->|页面响应| E1

  P_BIZ -->|运行时指标| P_MON
  P_MON -->|仪表盘查询| E3
  P_MON -->|验证用时间序列| P_ML

  E4 -->|训练数据| P_ML
  E3 -->|触发训练 / 验证脚本| P_ML
  P_ML -->|模型 · 报告 · 图表| E3
```

---

## 4. 数据流图 DFD — 1 层（三模块分解）

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'fontSize': '14px'}}}%%
flowchart TB
  E1[用户 / 前端]
  E2[压测工具]
  E3[研究人员]

  subgraph MOD_BIZ["银行业务系统"]
    P1["1.0 网关路由与业务处理"]
    P2["1.1 持久化"]
    D1[("MySQL bank_demo")]
  end

  subgraph MOD_MON["监控模块"]
    P3["2.0 指标产生 Micrometer"]
    P4["2.1 采集与存储 Prometheus"]
    P5["2.2 可视化 Grafana"]
    D2[("TSDB")]
  end

  subgraph MOD_ML["机器学习模块"]
    P6["3.0 离线训练 analytics"]
    P7["3.1 演示系统验证 导出+推理"]
    D3[("公开 CSV")]
    D4[("模型产物 joblib")]
  end

  E1 -->|"F1 业务请求"| P1
  E2 -->|"F2 压测流量"| P1
  P1 -->|"F3 SQL"| P2
  P2 --> D1

  P1 -->|"F4 指标事件"| P3
  P3 -->|"F5 暴露端点"| P4
  P4 -->|"F6 时序样本"| D2
  P4 --> P5
  E3 -->|"F7 查看大盘"| P5

  D3 -->|"F8 训练读入"| P6
  P6 -->|"F9 模型文件"| D4
  E3 --> P6

  D2 -->|"F10 query_range"| P7
  D4 -->|"F11 加载模型"| P7
  E3 --> P7
  P7 -->|"F12 验证报告"| E3

  classDef biz fill:#E3F2FD,stroke:#1565C0,stroke-width:2px
  classDef mon fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px
  classDef ml fill:#FFF8E1,stroke:#EF6C00,stroke-width:2px
  class MOD_BIZ biz
  class MOD_MON mon
  class MOD_ML ml
```

---

## 5. 数据流图 — 机器学习子过程（细化）

```mermaid
flowchart LR
  subgraph inputs["输入"]
    CSV1[MSRT 长表]
    CSV2[MSResource]
    PM[Prometheus 导出宽表\n验证]
  end

  subgraph proc["加工"]
    T1[pivot 合并\n宽表]
    T2[特征工程\nCPU Mem QPS RT]
    T3[StandardScaler\n+ IsolationForest]
    T4[P95 规则\nConnection 规则]
    T5[短窗容量\nα·QPS+β]
  end

  subgraph outputs["输出"]
    O1[joblib 模型]
    O2[图表 PNG]
    O3[capacity CSV\n系数 txt]
    O4[告警/评分\n验证]
  end

  CSV1 & CSV2 --> T1 --> T2
  T2 --> T3 & T4 & T5
  T3 --> O1 & O2 & O4
  T4 --> O4
  T5 --> O3 & O2
  PM --> T2
  T3 & T4 & T5 --> O4
```

---

## 6. 时序图 — 业务请求经网关调用微服务（典型）

```mermaid
sequenceDiagram
  autonumber
  participant C as 客户端 / 前端
  participant G as API 网关
  participant S as 交易服务
  participant D as MySQL
  participant M as Micrometer

  C->>G: 业务 HTTP 请求
  G->>S: 路由转发
  S->>M: 记录耗时与状态码
  S->>D: JDBC 读写
  D-->>S: 结果
  S-->>G: 业务响应
  G-->>C: 返回页面数据
  Note over M: 指标在 Prometheus 抓取时从 Actuator 读出
```

---

## 7. 时序图 — 监控模块 · Prometheus 抓取

```mermaid
sequenceDiagram
  autonumber
  participant PROM as Prometheus
  participant SVC as 网关 / 业务微服务
  participant TSDB as TSDB 存储

  loop 每 15s scrape_interval
    PROM->>SVC: 拉取 Actuator Prometheus 端点
    SVC-->>PROM: 文本格式指标
    PROM->>TSDB: 写入时序块
  end
```

---

## 8. 时序图 — 机器学习模块 · 离线训练 v2021

```mermaid
sequenceDiagram
  autonumber
  participant R as 研究人员
  participant CLI as python -m bank_analytics v2021
  participant FS as 本地文件系统\nCSV
  participant SK as sklearn\nIF + Scaler

  R->>CLI: 配置 .env 路径并执行
  CLI->>FS: 读取 MSRT / MSResource
  CLI->>CLI: pivot / merge / 特征列
  CLI->>SK: fit Scaler + IF(训练段)
  SK-->>CLI: 模型对象
  CLI->>CLI: predict / decision_function\n全序列 + P95 示例规则
  CLI->>FS: 写出 joblib / 图 / parquet
  CLI-->>R: 日志完成
```

---

## 9. 时序图 — 机器学习模块 · 演示系统验证

```mermaid
sequenceDiagram
  autonumber
  participant LT as Locust / 前端
  participant BIZ as 银行业务系统
  participant PROM as Prometheus TSDB
  participant ETL as 导出脚本
  participant JOB as 已训练模型
  participant RULE as P95 / Connection 规则

  LT->>BIZ: 注入突发 / 持续 / 趋势负载
  BIZ->>PROM: 经监控链路写入指标
  ETL->>PROM: query_range 选取验证时间窗
  ETL->>ETL: 对齐 CPU · 内存 · QPS · RT · 错误率
  ETL->>JOB: 四维推理
  JOB-->>ETL: IF 分数与离群标签
  ETL->>RULE: 独立阈值判定
  RULE-->>ETL: 规则告警
  ETL->>ETL: 合并输出验证报告
```
