# Grafana 告警配置说明

## 文件

| 文件 | 作用 |
|------|------|
| `contact_points.yml` | 告警通知出口（答辩可改为钉钉 Webhook） |
| `policies.yml` | 通知路由与分组策略 |
| `alert_rules.yml` | Grafana 统一告警规则（与 Prometheus `rules.yml` 对齐） |

## 启用步骤

1. `docker-compose up -d` 重启 Grafana（已挂载 `monitoring/grafana/provisioning`）。
2. 登录 Grafana `http://localhost:3000`（admin/admin）。
3. **Alerting → Alert rules**，确认 `Bank Demo` 文件夹下规则为 Normal。
4. **Alerting → Contact points**，将 `bank-demo-default` 的 Webhook URL 改为实际通知地址。

## 与离线 ML 告警的关系

| 层级 | 来源 | 示例 |
|------|------|------|
| 规则层 | Prometheus / Grafana | P95 RT、CPU>70%、服务 Down |
| 模型层 | `if_v2021.joblib` 推理 | IF score 低于训练阈值 |
| 容量层 | `v2021_capacity.py` 系数 | pred_cpu > 0.7 |

论文联合策略：`告警 = 规则 OR IF OR 容量触线`（实验章固定）。
