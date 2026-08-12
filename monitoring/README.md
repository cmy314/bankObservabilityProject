# 监控与告警配置

## 启动

```bash
docker-compose up -d mysql prometheus grafana
```

- Prometheus: http://localhost:9090  
- Grafana: http://localhost:3000 （admin / admin）  
- 业务服务在本机启动后，Prometheus 通过 `host.docker.internal:8080–8087` 抓取。

## 文件说明

| 文件 | 作用 |
|------|------|
| `prometheus/prometheus.yml` | 抓取配置 |
| `prometheus/rules.yml` | **P95 recording + 告警规则** |
| `grafana/provisioning/alerting/*.yml` | Grafana 联系点、策略、告警规则草案 |

## 验证告警

1. Prometheus → **Alerts** 页查看 `bank_alert_rules` 状态  
2. Grafana → **Alerting → Alert rules** 查看 `Bank Demo` 文件夹  
3. 压测触发：`cd load-test && locust -f locustfile.py --host=http://localhost:8080`

## 联系点

`contact_points.yml` 默认 Webhook 指向 `host.docker.internal:9999`（答辩演示占位）。  
可在 Grafana UI 改为邮件、钉钉或企业微信机器人。

## 与 ML 告警合并（论文口径）

```text
最终告警 = Prometheus/Grafana 规则告警  OR  离线 IF 推理异常  OR  容量 pred 触线
```

IF 与容量推理见 `analytics/`；Prometheus 规则负责在线 P95、CPU、错误率与连接池。
