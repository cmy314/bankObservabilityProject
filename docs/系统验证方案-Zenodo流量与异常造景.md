# 系统验证方案 — Zenodo 银行 OLTP 流量 + v2021 模型 + 异常造景

**适用题目**：基于可观测性的银行仿真系统性能异常检测与短窗容量预测  
**数据分工**：

| 阶段 | 数据来源 | 作用 |
|------|----------|------|
| **离线训练** | Alibaba v2021 | 训练 `if_v2021.joblib` + 容量系数（**不在本方案中重复训练**） |
| **压测参考** | [Zenodo 金融 OLTP 日志](https://doi.org/10.5281/zenodo.17454612) | 交易类型比例 + 日内节律 → Locust |
| **在线验证** | 自建 `bank-observability-demo` + Prometheus | 导出 CSV → 加载 v2021 模型推理 |
| **异常对照** | Nezha / RCAEval / 开题三类异常 | 造景依据（不必部署这些系统） |

**答辩口径**：训练用 v2021；验证流量参照 Zenodo 公开金融 OLTP 日志；异常类型参照微服务 fault benchmark；**不在验证流量上重新 fit 模型**。

---

## 一、总流程（7 步）

```text
① 确认 v2021 模型已就绪（if_v2021.joblib）
② 下载 Zenodo financial_queries.csv → 运行分析脚本 → 生成 Locust 权重 JSON
③ 启动 MySQL / Prometheus / Grafana / 各 Java 微服务 / 网关 8080
④ 按 V1～V5 场景表执行 Locust（记录每段起止 UTC 时间）
⑤ Grafana 导出 Prometheus 宽表 CSV（覆盖整个验证窗口）
⑥ infer_from_joblib.py 推理 → infer_alerts.csv
⑦ merge_validation_labels.py 合并场景标签 → 计算检出率 / 作论文表图
```

---

## 二、前置条件

### 2.1 模型与代码

```powershell
# 已有训练产物（路径按你的机器修改）
# analytics/output/v2021/if_v2021.joblib
# analytics/output/v2021/capacity_model_v2021.txt

cd F:\bank-observability-demo\analytics
python -m bank_analytics --version
python infer_from_joblib.py --help
```

### 2.2 Python 依赖（分析脚本）

```powershell
pip install pandas
```

### 2.3 服务端口

| 组件 | 端口 |
|------|------|
| 网关 | 8080 |
| Prometheus | 9090 |
| Grafana | 3000 |
| Locust Web UI | 8089 |

---

## 三、步骤 ① — 确认 v2021 模型

1. 确认 `if_v2021.joblib` 存在且为 **四维**（QPS/RT/CPU/Memory）训练产物。  
2. 打开 joblib 内应含 `p95_thresholds`（推理脚本需要）。  
3. **本验证方案不重新训练**；若更换 v2021 训练窗，需重新生成 joblib 后再验证。

---

## 四、步骤 ② — 下载并分析 Zenodo 日志

### 4.1 下载

1. 打开 https://doi.org/10.5281/zenodo.17454612  
2. 下载 `financial_queries.csv`（约 22MB）  
3. 放到：

```text
load-test/data/financial_queries.csv
```

（`load-test/data/` 已在 `.gitignore` 中忽略大 CSV，勿提交 Git。）

### 4.2 数据集说明（论文引用）

- **Citation**：Zenodo Record 17454612, ICCPEAS 2025 金融 OLTP 查询日志  
- **三类核心交易**：`Balance Check`、`Transfer`、`Purchase`（CSV 列 **`event_type`**，如 `purchase_success`）  
- **不要用 `query_type` 当交易类型**：那是 SQL 步骤名（`read_user_profile` 等），会把约 98% 标成 `other`  
- **特征**：Zipf 热点用户、**昼夜节律**、约 5% 失败、2% 审计噪声  

### 4.3 运行分析脚本

必须在 **`load-test` 目录**（不要在 `load-test\data`），且用真正的 Python（`py -3`，不要用 WindowsApps 空壳）：

```powershell
cd D:\bank-observability-demo\load-test
py -3 -u scripts\analyze_zenodo_financial_log.py --csv data\financial_queries.csv --out data
```

`zenodo_type_mix.csv` 应出现 `purchase` / `transfer` / `balance_check`，**不应**几乎全是 `other`。小时量用 `zenodo_hourly_volume.csv`（昼夜峰谷有效）。

**产出文件**：

| 文件 | 内容 |
|------|------|
| `data/zenodo_locust_weights.json` | Locust 任务权重 + 高峰/低谷 `-u` 建议 |
| `data/zenodo_hourly_volume.csv` | 按小时事件数（论文附图） |
| `data/zenodo_type_mix.csv` | 三类交易占比（论文附表） |

### 4.4 与本系统 API 映射（固定，写进论文）

| Zenodo 类型 | 读/写 | 本系统 Locust 任务 |
|-------------|-------|-------------------|
| **Balance Check** | 读 | `queryBalance`, `queryHistory`, `profile`, `creditLimit`, `merchantList` 等查询 |
| **Transfer** | 写 | `transfer`（行内；异常窗可加 `TXN_CROSS`） |
| **Purchase** | 写 | `pay` |
| **read_system_audit_log**（噪声） | 读 | `ruleList`、报表类低频查询 |
| （辅助） | — | `login` 固定小权重 |

分析脚本会把 Balance Check 权重分给多个查询 task，Transfer/Purchase 分给写 task。

---

## 五、步骤 ③ — 启动仿真系统

### 5.1 基础设施

```powershell
cd F:\bank-observability-demo
docker compose up -d mysql prometheus grafana
```

### 5.2 业务微服务

按项目惯例启动 gateway（8080）、auth/account/transaction/loan/risk/report/merchant（8081–8087）、前端（可选）。

### 5.3 确认 Prometheus targets

1. 打开 http://localhost:9090/targets  
2. 各 `*-service` 为 **UP**  
3. 可选：http://localhost:3000 登录 Grafana（admin/admin）

### 5.4 记录验证开始时间

**务必用 UTC 或固定时区**，写入 `load-test/validation_run_log.txt`，例如：

```text
2026-05-30T08:00:00+08:00  VALIDATION_START
```

后续 Grafana 导出、场景标签都依赖此时间轴。

---

## 六、步骤 ④ — Locust 场景 V1～V5

使用 **`ZenodoValidationUser`**（权重来自 `data/zenodo_locust_weights.json`）。

### 6.1 启动 Locust

```powershell
cd F:\bank-observability-demo\load-test
locust -f locustfile.py --host=http://localhost:8080 ZenodoValidationUser
```

浏览器打开 http://localhost:8089 ，或 **无头模式**（见下）。

### 6.2 场景表（复制到实验记录 / 论文）

**总时长建议 ≥2h**（答辩可压缩为 ~40min，比例不变即可）。

| 场景 | 代号 | 时长 | Locust 参数 | 标注 y |
|------|------|------|-------------|--------|
| **正常** | V1 | 30 min | `-u` = JSON 中 `users_baseline`（通常 40～60） | **0** |
| **突发** | V2 | 10 min | 2 min 内 `-u` 从 baseline → `users_peak`（×2～3） | **1** |
| **持续** | V3 | 25 min | `-u` = `users_peak` 恒定 | **1** |
| **趋势** | V4 | 25 min | 每 5 min `-u` +15，直至触 CPU 警戒线 | **1** |
| **边界 RT** | V5 | 10 min | 仅跑 `DegradedBurstUser` 或 transfer 带 `TXN_DEGRADED` | **1** |

**V1 无头示例**：

```powershell
locust -f locustfile.py --host=http://localhost:8080 ZenodoValidationUser `
  --headless -u 50 -r 5 --run-time 30m
```

**V2 突发（分两段）**：

```powershell
# 段 A：正常 5min
locust ... -u 50 -r 5 --run-time 5m
# 段 B：阶跃 5min（另开终端或脚本，记录切换时刻 T_burst）
locust ... -u 150 -r 30 --run-time 5m
```

**或使用编排脚本**（记录时间戳）：

```powershell
.\scripts\run_validation_scenarios.ps1 -BaselineUsers 50 -PeakUsers 140
```

每段开始前在 `validation_run_log.txt` 追加：

```text
2026-05-30T08:00:00+08:00  V1_NORMAL start u=50
2026-05-30T08:30:00+08:00  V1_NORMAL end
2026-05-30T08:30:00+08:00  V2_BURST start u=50->150
...
```

### 6.3 异常造景与公开文献对照（论文表）

| 本系统造法 | 观测指标 | 参考 |
|------------|----------|------|
| V2 并发阶跃 | QPS/RT/CPU 尖峰 | Nezha CPU 突增；Dean *Tail at Scale* |
| V3 长跑高 `-u` | CPU/内存持续偏高 | RCAEval RE2 资源 fault |
| V4 阶梯加压 | pred_cpu 缓升触线 | 开题「趋势型」+ 容量回归 |
| V5 `TXN_DEGRADED` | P95 RT 超 2s | `rules.yml` BankHighHttpLatencyP95 |
| Zenodo 内建 5% 失败 | 可选：极大额转账 | 日志「insufficient funds」语义 |

---

## 七、步骤 ⑤ — 导出 Prometheus CSV

### 7.1 时间范围

Grafana 时间选择器 = **V1 开始 ～ V5 结束**（与 `validation_run_log.txt` 一致）。

### 7.2 查询列（与 v2021 四维对齐）

对 **`transaction-service`**（主验证服务；也可对 gateway 或多服务各导出一份）：

| 导出列名 | PromQL |
|----------|--------|
| `throughput_total` | `bank:http_qps:rate1m{application="transaction-service"}` |
| `rt` | `bank:http_latency_p95:5m{application="transaction-service"}` |
| `instance_cpu_usage` | `avg(process_cpu_usage{application="transaction-service"}) * 100` |
| `instance_memory_usage` | `sum(jvm_memory_used_bytes{application="transaction-service",area="heap"}) / sum(jvm_memory_max_bytes{application="transaction-service",area="heap"}) * 100` |

Min step：**1m**。  
保存为：

```text
analytics/output/prometheus_validation.csv
```

详细说明见 `analytics/docs/Prometheus-CSV推理.md`。

---

## 八、步骤 ⑥ — 加载 v2021 模型推理

```powershell
cd F:\bank-observability-demo\analytics
python infer_from_joblib.py `
  --csv output/prometheus_validation.csv `
  --model output/v2021/if_v2021.joblib `
  --out output/infer_alerts_validation.csv
```

**关注输出**：

- `IF异常` / `P95规则` / `合并告警` 行数  
- 终端打印的 `combined_alert=1` 样例时间点  

**输出列**：`if_alert`, `rule_alert`, `combined_alert`, `if_score`, `p95_cpu_thr`, `p95_rt_thr` 等。

---

## 九、步骤 ⑦ — 合并场景标签并评估

### 9.1 编辑场景窗口

复制模板并填写实际时间：

```text
load-test/validation_scenarios.json
```

### 9.2 运行合并脚本

```powershell
cd F:\bank-observability-demo\load-test
python scripts/merge_validation_labels.py `
  --infer ..\analytics\output\infer_alerts_validation.csv `
  --scenarios validation_scenarios.json `
  --out ..\analytics\output\validation_eval.csv
```

### 9.3 评估指标（论文用）

脚本输出：

| 指标 | 含义 |
|------|------|
| **Precision** | 告警点中真正异常窗的比例 |
| **Recall** | 异常窗中被检出的比例 |
| **F1** | 综合 |
| **Lead time** | V4 趋势场景下，首次 `combined_alert` 早于 CPU>70% 的分钟数（可选） |

**注意**：V1 正常窗应 **低告警率**；V2～V5 应 **明显高于 V1**。若 V1 告警过多，降低 `-u` 或检查 `bank.workload.enabled`。

---

## 十、论文必备图表清单

1. **表：Zenodo 交易类型占比**（`zenodo_type_mix.csv`）  
2. **图：按小时事件量 / 日内节律**（`zenodo_hourly_volume.csv`）  
3. **表：Zenodo 类型 → 银行 API 映射**（本文 §4.4）  
4. **表：V1～V5 场景参数与 fault 参考**（本文 §6.3）  
5. **图：验证窗 QPS/CPU + combined_alert 叠加**（Grafana 或 validation_eval.csv）  
6. **表：Precision/Recall/F1**（merge 脚本输出）  

---

## 十一、常见问题

**Q：Zenodo CSV 列名对不上？**  
A：分析脚本支持 `--type-col`、`--time-col` 手动指定；或打开 CSV 首行查看后传入。

**Q：验证窗 IF 全为 0？**  
A：检查 CSV 列单位（CPU/内存 0–100 vs 0–1）；检查 `--rt-unit`；确认压测确实打到了 transaction-service。

**Q：V1 正常窗告警很多？**  
A：降低 `-u`；确认未误开 V2；joblib 的 P95 阈值是否来自过高负载的训练段。

**Q：要和 v2021 训练数据混淆吗？**  
A：**不要**。Zenodo 只用于 Locust；Prometheus 只用于验证推理；论文中分开写 E_train（v2021）与 E_validate（本方案）。

---

## 十二、参考文献（GB/T 7714 示例）

1. Zenodo. A Realistic, High-Skew Financial Transaction Query Log …[EB/OL]. https://doi.org/10.5281/zenodo.17454612  
2. Luo Q, et al. Characterizing Microservice Dependency and Performance: Alibaba Trace Analysis[C]//SoCC 2021. （v2021 训练）  
3. Liu F T, et al. Isolation Forest[C]//ICDM 2008.  
4. Wang H, et al. DeepTraLog …[C]//ICSE 2022. （fault 对照）  
5. RCAEval Benchmark[EB/OL]. Zenodo 14590730.  

---

## 十三、命令速查

完整步骤见上文；仓库内文件：

| 路径 | 作用 |
|------|------|
| `docs/系统验证方案-Zenodo流量与异常造景.md` | 本文 |
| `load-test/scripts/analyze_zenodo_financial_log.py` | Zenodo CSV → 权重 JSON |
| `load-test/scripts/merge_validation_labels.py` | 场景标签 + 推理结果 → F1 |
| `load-test/scripts/run_validation_scenarios.ps1` | 一键 V1～V5 压测 |
| `load-test/validation_scenarios.json` | 异常时间窗（需按实际运行修改） |
| `load-test/locustfile.py` | `ZenodoValidationUser` / `DegradedBurstUser` |

```powershell
# 分析 Zenodo
python load-test/scripts/analyze_zenodo_financial_log.py --csv load-test/data/financial_queries.csv

# 正常压测 30min
cd load-test
locust -f locustfile.py --host=http://localhost:8080 ZenodoValidationUser --headless -u 50 -r 5 --run-time 30m

# 或一键 V1～V5（约 100min）
.\scripts\run_validation_scenarios.ps1 -BaselineUsers 50 -PeakUsers 140

# 推理
cd analytics
python infer_from_joblib.py --csv output/prometheus_validation.csv --model output/v2021/if_v2021.joblib --out output/infer_alerts_validation.csv

# 评估（先改 validation_scenarios.json 时间）
python load-test/scripts/merge_validation_labels.py --infer analytics/output/infer_alerts_validation.csv --scenarios load-test/validation_scenarios.json
```
