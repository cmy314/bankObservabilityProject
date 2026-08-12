# Prometheus 配置说明

## 文件

- `prometheus.yml` — 抓取各微服务 `:8080–8087` 的 `/actuator/prometheus`
- `rules.yml` — Recording 规则（QPS、P95、错误率）与 Alert 规则

## 验证

```bash
docker-compose up -d prometheus
# 浏览器打开 http://localhost:9090/rules  — 规则应为 GREEN
# http://localhost:9090/alerts — 查看活动告警
```

## 注意

- 抓取目标使用 `host.docker.internal`，需本机已启动 Java 微服务。
- `BankConnectionPoolHigh` 依赖 HikariCP Micrometer 指标；若未暴露可忽略或注释该条。
