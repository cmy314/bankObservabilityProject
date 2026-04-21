银行可观测性演示系统（Bank Observability Demo）

## 1. 项目简介
本项目用于演示在“多微服务 + 网关转发”的银行业务场景下，如何暴露监控指标并进行异常定位与容量趋势分析。

- **业务能力（前端多页路由）**：登录/注册、账户查询、交易、贷款、风控、报表、商户等功能页
- **分层规范**：各服务采用“抽象类 + 实现类”模式（Controller/Service/DAO/Model/DTO）
- **指标暴露**：Micrometer + Actuator + Prometheus
- **可视化**：Grafana（可扩展 ECharts）
- **压测模拟**：load-test（仓库内）

> 提示：前端统一通过 Gateway 的 `POST /api/request` 代理调用各微服务，避免浏览器跨多个端口的 CORS 问题。

---

## 2. 微服务与接口（最新代码）
### 2.1 端口与路由
- **Gateway**：`:8080`
  - **统一入口**：`POST /api/request`（参数：`service`、`path`、`method`；Body 为 JSON 字符串）
  - **Spring Cloud Gateway 路由转发**：`/auth/**`、`/account/**`、`/transaction/**`、`/loan/**`、`/risk/**`、`/report/**`、`/merchant/**`
- **Auth Service**：`:8081`
- **Account Service**：`:8082`
- **Transaction Service**：`:8083`
- **Loan Service**：`:8084`
- **Risk Service**：`:8085`
- **Report Service**：`:8086`
- **Merchant Service**：`:8087`

### 2.2 业务接口一览（各服务自身端口下）
> 前端默认通过 Gateway 代理调用；以下列的是“服务内部”接口路径（不含 `/api/request`）。

- **Auth（:8081）**
  - `POST /register`
  - `POST /login`
- **Account（:8082）**
  - `POST /queryBalance`
  - `POST /queryHistory`
  - `POST /updateProfile`
- **Transaction（:8083）**
  - `POST /transfer`
  - `POST /pay`
  - `POST /refund`
- **Loan（:8084）**
  - `POST /creditLimit`（授信额度：含信用等级、参考年化等字段）
  - `POST /borrow`（借款申请：含批复金额、月利率、状态等字段）
  - `POST /repaymentPlan`（还款计划：含 `totalPayment` 等字段）
- **Risk（:8085）**
  - `POST /ruleList`（结构化规则列表）
  - `POST /toggleRule`（启停规则）
  - `POST /intercept`（交易拦截：返回 allowed/riskLevel/riskScore）
  - `POST /blacklist`（action：LIST/ADD/REMOVE）
- **Report（:8086）**
  - `POST /eodReconcile`（日终对账：summary + records）
  - `POST /regulatoryReport`（监管报表：reports 列表）
  - `POST /operationReport`（经营报表：summary + details）
- **Merchant（:8087）**
  - `POST /onboard`（商户接入：含联系人/电话）
  - `POST /rateConfig`（更新基础费率）
  - `POST /rateTable`（费率表）
  - `POST /settlement`（结算试算：含 feeDeducted）
  - `POST /settlementOverview`（清结算总览：含 records）
  - `POST /merchantList`（商户列表）

---

## 3. 本地启动步骤（Windows）

### 3.1 环境准备

- JDK 17+（非常重要：后端使用 Java 17 编译目标）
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
mvn -pl loan-service spring-boot:run
mvn -pl risk-service spring-boot:run
mvn -pl report-service spring-boot:run
mvn -pl merchant-service spring-boot:run
mvn -pl gateway spring-boot:run
```

### 3.4 启动前端（Vue3 + Element 组件）

```bash
cd frontend
npm install
npm run dev
```

访问：`http://localhost:5173`

- **登录页**：`/login`（支持注册）
- 登录后进入：`/home`，并可通过侧栏访问各服务子页面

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

Prometheus 抓取目标以 `monitoring/prometheus.yml` 为准。当前配置如下（与仓库代码保持同步）：

```yaml
global:
  scrape_interval: 5s

scrape_configs:
  - job_name: gateway
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8080"]
  - job_name: auth-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8081"]
  - job_name: account-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8082"]
  - job_name: transaction-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8083"]
  - job_name: loan-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8084"]
  - job_name: risk-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8085"]
  - job_name: report-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8086"]
  - job_name: merchant-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8087"]
```

> 说明：`host.docker.internal` 适用于 Prometheus/Grafana 以 Docker 方式运行、而各微服务运行在宿主机的场景。
> 若 Prometheus 也运行在宿主机，可将 `targets` 改为 `localhost:<port>`。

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

### 5.1.1 注册

```bash
curl -X POST "http://localhost:8080/api/request?service=auth&path=/register&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"tom\",\"password\":\"123456\",\"fullName\":\"Tom\"}"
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

### 5.4 授信额度（loan-service）

```bash
curl -X POST "http://localhost:8080/api/request?service=loan&path=/creditLimit&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1}"
```

### 5.5 借款申请（loan-service）

```bash
curl -X POST "http://localhost:8080/api/request?service=loan&path=/borrow&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1,\"amount\":10000,\"purpose\":\"个人消费\",\"months\":12}"
```

### 5.6 风控拦截（risk-service）

```bash
curl -X POST "http://localhost:8080/api/request?service=risk&path=/intercept&method=POST" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1,\"scene\":\"TRANSFER\",\"amount\":60000}"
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
- `loan-service/target/loan-service-1.0.0.jar`
- `risk-service/target/risk-service-1.0.0.jar`
- `report-service/target/report-service-1.0.0.jar`
- `merchant-service/target/merchant-service-1.0.0.jar`

前端打包：

```bash
cd frontend
npm install
npm run build
```

### 6.2 服务器部署方式（推荐）

- 方式 A：每个服务以 systemd 管理（简单直观）
- 方式 B：Docker 化每个服务 + docker compose（一致性更高）

建议先沿用当前 `docker-compose.yml` 启动 MySQL/Prometheus/Grafana，再将各服务 jar 用 systemd 托管。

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
├── loan-service
├── risk-service
├── report-service
├── merchant-service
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
- `loan-service`
  - `api`：`LoanController` + `LoanDtos`
  - `dao`：`LoanDao`（抽象）+ `LoanDaoImpl`（实现）
  - `service`：`LoanService`（抽象）+ `LoanServiceImpl`（实现）
- `risk-service`
  - `api`：`RiskController` + `RiskDtos`
  - `dao`：`RiskDao`（抽象）+ `RiskDaoImpl`（实现）
  - `service`：`RiskService`（抽象）+ `RiskServiceImpl`（实现）
- `report-service`
  - `api`：`ReportController` + `ReportDtos`
  - `dao`：`ReportDao`（抽象）+ `ReportDaoImpl`（实现）
  - `service`：`ReportService`（抽象）+ `ReportServiceImpl`（实现）
- `merchant-service`
  - `api`：`MerchantController` + `MerchantDtos`
  - `dao`：`MerchantDao`（抽象）+ `MerchantDaoImpl`（实现）
  - `service`：`MerchantService`（抽象）+ `MerchantServiceImpl`（实现）
- `gateway`
  - `api`：`RequestProxyController`（`POST /api/request`，按 `service` 代理转发到各微服务）
- `frontend`
  - `src/router/index.js`：多页面路由 + 登录守卫（未登录跳转 `/login`）
  - `src/views/AuthPage.vue`：独立登录/注册页
  - `src/api/index.js`：`gatewayPost(service, path, body)` 统一经网关调用后端
