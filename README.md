# 银行交易模拟系统（性能监控版）

## 1. 项目目标

搭建一个可观测的银行交易微服务系统，覆盖：

- 业务层逻辑：登录/注册、余额查询、流水查询、资料更新、转账/支付/退款。
- 分层规范：后端采用 `controller + dao + service` 三层，`dao/service` 使用“抽象类 + 实现类”。
- 监控数据暴露：Micrometer + Actuator + Prometheus。
- 可视化：Grafana（后续可扩展 ECharts）。
- 压测模拟：Locust。
- 数据存储：MySQL。

> 当前版本按你的要求只实现业务层，不包含 Isolation Forest / Prophet 的 ML 分析引擎代码。

---

## 2. 微服务与接口

- Gateway: `:8080`
  - `POST /api/request`（统一请求入口）
  - 路由转发：`/auth/**`、`/account/**`、`/transaction/**`
- Auth Service: `:8081`
  - `POST /register`
  - `POST /login`
- Account Service: `:8082`
  - `POST /queryBalance`
  - `POST /queryHistory`
  - `POST /updateProfile`
- Transaction Service: `:8083`
  - `POST /transfer`
  - `POST /pay`
  - `POST /refund`

---

## 3. 本地启动步骤（Windows）

### 3.1 环境准备

- JDK 17+
- Maven 3.9+
- Node.js 18+
- JAVA_HOME 指向 JDK 17（非常重要）
- Docker Desktop（用于 MySQL / Prometheus / Grafana）

### 3.2 启动基础设施

在项目根目录执行：

```bash
docker compose up -d
```

启动后：

- MySQL: `localhost:3306`（`bank/bank123`）
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`（`admin/admin`）

### 3.3 启动后端微服务

每个服务开一个终端：

```bash
mvn -pl auth-service spring-boot:run
mvn -pl account-service spring-boot:run
mvn -pl transaction-service spring-boot:run
mvn -pl gateway spring-boot:run
```

### 3.4 启动前端（Vue3 + Element 组件）

```bash
cd frontend
npm install
npm run dev
```

访问：`http://localhost:5173`

### 3.5 压测（Locust）

先安装：

```bash
pip install locust
```

执行：

```bash
locust -f load-test/locustfile.py --host http://localhost:8080
```

打开 `http://localhost:8089` 发起压测。

---

## 4. 监控指标说明

各服务均启用：

- `http://localhost:<port>/actuator/prometheus`
- 指标含 HTTP 响应时间、请求计数、错误计数、JVM、系统 CPU 等

Prometheus 已默认抓取 8080~8083 的 `prometheus` 端点。

常见 PromQL 示例：

- TPS（网关）
  - `sum(rate(http_server_requests_seconds_count{application="gateway"}[1m]))`
- 错误率
  - `sum(rate(http_server_requests_seconds_count{status=~"5.."}[1m])) / sum(rate(http_server_requests_seconds_count[1m]))`
- 平均响应时间
  - `sum(rate(http_server_requests_seconds_sum[1m])) / sum(rate(http_server_requests_seconds_count[1m]))`
- CPU 利用率（进程）
  - `process_cpu_usage`

---

## 5. API 示例

### 5.1 登录

```bash
curl -X POST "http://localhost:8080/api/request?service=auth&path=/login&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"alice\",\"password\":\"123456\"}"
```

### 5.2 查询余额

```bash
curl -X POST "http://localhost:8080/api/request?service=account&path=/queryBalance&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1}"
```

### 5.3 转账

```bash
curl -X POST "http://localhost:8080/api/request?service=transaction&path=/transfer&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"fromUserId\":1,\"toUserId\":2,\"amount\":100,\"remark\":\"demo\"}"
```

---

## 6. 后续迁移到服务器建议

### 6.1 打包

```bash
mvn clean package -DskipTests
```

生成各服务 jar：

- `gateway/target/gateway-1.0.0.jar`
- `auth-service/target/auth-service-1.0.0.jar`
- `account-service/target/account-service-1.0.0.jar`
- `transaction-service/target/transaction-service-1.0.0.jar`

前端打包：

```bash
cd frontend
npm install
npm run build
```

### 6.2 服务器部署方式（推荐）

- 方式 A：每个服务以 systemd 管理（简单直观）
- 方式 B：Docker 化每个服务 + docker compose（一致性更高）

建议先沿用当前 `docker-compose.yml` 启动 MySQL/Prometheus/Grafana，再将四个 jar 用 systemd 托管。

### 6.3 配置外部化

- 将 `application.yml` 的数据库地址、账号密码改为环境变量。
- 网关目标地址改为服务器内网地址。
- 防火墙/安全组放通：`8080,9090,3000`（和你实际暴露端口）。

---

## 7. 目录结构

```text
bank-observability-demo
├── gateway
├── auth-service
├── account-service
├── transaction-service
├── frontend
├── load-test
├── monitoring
├── sql
└── docker-compose.yml
```

---

## 8. 分层代码说明（核心）

- `auth-service`
  - `api`：`AuthController` + `AuthDtos`
  - `dao`：`AuthUserDao`（抽象）+ `AuthUserDaoImpl`（实现）
  - `service`：`AuthService`（抽象）+ `AuthServiceImpl`（实现）
- `account-service`
  - `api`：`AccountController` + `AccountDtos`
  - `dao`：`AccountDao`/`AccountTxnDao`/`AccountUserDao` 及对应实现
  - `service`：`AccountService`（抽象）+ `AccountServiceImpl`（实现）
- `transaction-service`
  - `api`：`TransactionController` + `TransactionDtos`
  - `dao`：`TxnAccountDao`/`TxnRecordDao` 及对应实现
  - `service`：`TransactionService`（抽象）+ `TransactionServiceImpl`（实现）
