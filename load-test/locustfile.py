"""
Locust 压测脚本（经网关 :8080/api/request 转发）。

| User 类 | 覆盖微服务 | 说明 |
|---------|------------|------|
| ZenodoValidationUser | 七微服务 | **系统验证**：权重来自 Zenodo OLTP 分析 JSON |
| DegradedBurstUser | transaction | **V5 边界 RT**：仅 TXN_DEGRADED 转账 |
| FullChannelBankUser | 七微服务 | 全渠道（论文压测） |
| RealisticBankUser | account + transaction | 读多写少 |
| RandomWorkloadUser | account + transaction | 随机 workloadProfile |
| BankUser | auth + account + transaction | 轻量联调 |

验证方案见 docs/系统验证方案-Zenodo流量与异常造景.md
"""
from datetime import date
from locust import HttpUser, task, between
import json
import random
from pathlib import Path

# ---------- 压测常量（与 init.sql 一致）----------
PIN = "123456"
ADMIN_PHONE = "13800000001"
CARDS = ["6222020000000001", "6222020000000002", "6222020000000003"]
CARD_BIZ = {
    "6222020000000001": "1000000001",
    "6222020000000002": "1000000001",
    "6222020000000003": "1000000002",
}
PREPAID_CARD = "9999000000000001"
BIZ_USER_IDS = ["1000000001", "1000000002"]
MERCHANT_IDS = [1000, 1001]

# 转账：加权随机档位（None=用服务端默认 TXN_INTRA 100–300ms）
TRANSFER_PROFILE_WEIGHTS = [
    (None, 6),              # 档3 默认
    ("TXN_INTRA", 3),       # 显式档3
    ("TXN_CROSS", 2),       # 档4 200–600
    ("TXN_DEGRADED", 1),    # 异常 450–1200
]

PAY_PROFILE_WEIGHTS = [
    (None, 5),
    ("TXN_PAYMENT", 3),
    ("TXN_RECHARGE", 1),    # 仅当想强行拉高单笔 pay 延迟时（一般不用于 /pay）
]


def _weighted_choice(pairs: list[tuple]) -> str | None:
    values, weights = zip(*pairs)
    return random.choices(values, weights=weights, k=1)[0]


def _load_zenodo_weights() -> dict[str, int]:
    """load-test/data/zenodo_locust_weights.json → locust_tasks；缺省用文档默认 mix。"""
    path = Path(__file__).resolve().parent / "data" / "zenodo_locust_weights.json"
    defaults = {
        "login": 5,
        "query_balance": 22,
        "query_history": 12,
        "profile": 5,
        "credit_limit": 8,
        "merchant_list": 7,
        "repayment_plan": 5,
        "rate_table": 4,
        "transfer": 18,
        "pay": 14,
    }
    if not path.is_file():
        return defaults
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
        tasks = data.get("locust_tasks") or {}
        merged = {**defaults, **{k: int(v) for k, v in tasks.items()}}
        return merged
    except (json.JSONDecodeError, OSError, TypeError, ValueError):
        return defaults


_ZENODO_W = _load_zenodo_weights()
# 种子卡余额有限；pay/transfer 权重大时必须充值，否则会大量 400「余额不足」
_ZENODO_RECHARGE_W = max(12, int(_ZENODO_W.get("pay", 14)) // 3)


class _GatewayMixin:
    wait_time = between(0.05, 0.4)

    def _post(self, service: str, path: str, body: dict):
        self.client.post(
            "/api/request",
            params={"service": service, "path": path, "method": "POST"},
            json=body,
        )

    def _card_body(self, card: str | None = None) -> dict:
        return {"cardNo": card or random.choice(CARDS), "pin": PIN}


class ZenodoValidationUser(_GatewayMixin, HttpUser):
    """
    系统验证用：任务权重来自 scripts/analyze_zenodo_financial_log.py 产出 JSON。
    启动：locust -f locustfile.py --host=http://localhost:8080 ZenodoValidationUser
    """

    @task(_ZENODO_W.get("login", 5))
    def auth_login(self):
        self._post("auth", "/login", {"phone": ADMIN_PHONE, "password": PIN})

    @task(_ZENODO_W.get("query_balance", 22))
    def account_query_balance(self):
        self._post("account", "/queryBalance", self._card_body())

    @task(_ZENODO_W.get("query_history", 12))
    def account_query_history(self):
        self._post("account", "/queryHistory", self._card_body())

    @task(_ZENODO_W.get("profile", 5))
    def account_profile(self):
        self._post("account", "/profile", {"bizUserId": random.choice(BIZ_USER_IDS)})

    @task(_ZENODO_W.get("credit_limit", 8))
    def loan_credit_limit(self):
        self._post("loan", "/creditLimit", self._card_body())

    @task(_ZENODO_W.get("merchant_list", 7))
    def merchant_list(self):
        self._post("merchant", "/merchantList", {})

    @task(_ZENODO_W.get("repayment_plan", 5))
    def loan_repayment_plan(self):
        self._post("loan", "/repaymentPlan", self._card_body())

    @task(_ZENODO_W.get("rate_table", 4))
    def merchant_rate_table(self):
        self._post("merchant", "/rateTable", {"merchantId": str(random.choice(MERCHANT_IDS))})

    @task(_ZENODO_W.get("transfer", 18))
    def txn_transfer(self):
        src, dst = random.sample(CARDS, 2)
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": src,
                "pin": PIN,
                "toCardNo": dst,
                "amount": round(random.uniform(0.5, 5.0), 2),
                "remark": "zenodo-txn",
            },
        )

    @task(_ZENODO_W.get("pay", 14))
    def txn_pay(self):
        card = random.choice(CARDS)
        self._post(
            "transaction",
            "/pay",
            {
                "cardNo": card,
                "pin": PIN,
                "merchantId": random.choice(MERCHANT_IDS),
                "amount": round(random.uniform(0.5, 5.0), 2),
                "remark": "zenodo-pay",
            },
        )

    @task(_ZENODO_RECHARGE_W)
    def txn_recharge(self):
        """压测补余额，不改变 Zenodo 读/转/付相对比例的论文口径。"""
        card = random.choice(CARDS)
        self._post(
            "transaction",
            "/recharge",
            {
                "prepaidCardNo": PREPAID_CARD,
                "bizUserId": CARD_BIZ[card],
                "toCardNo": card,
                "amount": round(random.uniform(80, 200), 2),
                "remark": "zenodo-recharge",
            },
        )


class DegradedBurstUser(_GatewayMixin, HttpUser):
    """V5：仅降级转账，拉高 P95 RT。locust ... DegradedBurstUser"""

    wait_time = between(0.02, 0.15)

    @task
    def degraded_transfer(self):
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": random.choice(CARDS),
                "pin": PIN,
                "toCardNo": random.choice(CARDS),
                "amount": round(random.uniform(1, 30), 2),
                "remark": "v5-degraded",
                "workloadProfile": "TXN_DEGRADED",
            },
        )


class BankUser(HttpUser):
    wait_time = between(1, 3)

    @task(2)
    def login(self):
        self.client.post(
            "/api/request",
            params={"service": "auth", "path": "/login", "method": "POST"},
            json={"phone": "13800000001", "password": "123456"},
        )

    @task(3)
    def query_balance(self):
        card = random.choice(["6222020000000001", "6222020000000003"])
        self.client.post(
            "/api/request",
            params={"service": "account", "path": "/queryBalance", "method": "POST"},
            json={"cardNo": card, "pin": "123456"},
        )

    @task(2)
    def transfer(self):
        amount = round(random.uniform(1, 50), 2)
        self.client.post(
            "/api/request",
            params={"service": "transaction", "path": "/transfer", "method": "POST"},
            json={
                "fromCardNo": "6222020000000001",
                "pin": "123456",
                "toCardNo": "6222020000000003",
                "amount": amount,
                "remark": "locust",
            },
        )


class RealisticBankUser(HttpUser):
    """读多写少；默认档位已内置，跨行/降级需显式覆盖 workloadProfile。"""

    wait_time = between(0.05, 0.35)

    def _post(self, service: str, path: str, body: dict):
        self.client.post(
            "/api/request",
            params={"service": service, "path": path, "method": "POST"},
            json=body,
        )

    @task(5)
    def query_balance(self):
        card = random.choice(["6222020000000001", "6222020000000002", "6222020000000003"])
        self._post("account", "/queryBalance", {"cardNo": card, "pin": "123456"})

    @task(3)
    def intra_transfer(self):
        amount = round(random.uniform(1, 30), 2)
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": "6222020000000001",
                "pin": "123456",
                "toCardNo": "6222020000000003",
                "amount": amount,
                "remark": "locust-intra",
            },
        )

    @task(2)
    def payment(self):
        amount = round(random.uniform(5, 80), 2)
        self._post(
            "transaction",
            "/pay",
            {
                "cardNo": "6222020000000001",
                "pin": "123456",
                "merchantId": random.choice([1000, 1001]),
                "amount": amount,
                "remark": "locust-pay",
            },
        )

    @task(1)
    def cross_transfer(self):
        amount = round(random.uniform(10, 200), 2)
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": "6222020000000002",
                "pin": "123456",
                "toCardNo": "6222020000000003",
                "amount": amount,
                "remark": "locust-cross",
                "workloadProfile": "TXN_CROSS",
            },
        )

    @task(1)
    def degraded_transfer(self):
        amount = round(random.uniform(1, 20), 2)
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": "6222020000000001",
                "pin": "123456",
                "toCardNo": "6222020000000002",
                "amount": amount,
                "remark": "locust-degraded",
                "workloadProfile": "TXN_DEGRADED",
            },
        )


class FullChannelBankUser(HttpUser):
    """
    全渠道压测：auth/account/transaction/loan/merchant/risk/report 七个业务服务均有请求。

    启动：
      locust -f locustfile.py --host=http://localhost:8080 FullChannelBankUser
    """

    wait_time = between(0.05, 0.4)

    def _post(self, service: str, path: str, body: dict):
        self.client.post(
            "/api/request",
            params={"service": service, "path": path, "method": "POST"},
            json=body,
        )

    def _card_body(self, card: str | None = None) -> dict:
        return {"cardNo": card or random.choice(CARDS), "pin": PIN}

    # --- auth-service ---
    @task(4)
    def auth_login(self):
        self._post("auth", "/login", {"phone": ADMIN_PHONE, "password": PIN})

    # --- account-service ---
    @task(10)
    def account_query_balance(self):
        self._post("account", "/queryBalance", self._card_body())

    @task(5)
    def account_query_history(self):
        self._post("account", "/queryHistory", self._card_body())

    @task(2)
    def account_profile(self):
        self._post("account", "/profile", {"bizUserId": random.choice(BIZ_USER_IDS)})

    # --- transaction-service ---
    @task(6)
    def txn_transfer(self):
        self._post(
            "transaction",
            "/transfer",
            {
                "fromCardNo": "6222020000000001",
                "pin": PIN,
                "toCardNo": "6222020000000003",
                "amount": round(random.uniform(1, 40), 2),
                "remark": "locust-txn",
            },
        )

    @task(4)
    def txn_pay(self):
        self._post(
            "transaction",
            "/pay",
            {
                "cardNo": "6222020000000001",
                "pin": PIN,
                "merchantId": random.choice(MERCHANT_IDS),
                "amount": round(random.uniform(5, 60), 2),
                "remark": "locust-pay",
            },
        )

    @task(1)
    def txn_recharge(self):
        self._post(
            "transaction",
            "/recharge",
            {
                "prepaidCardNo": "9999000000000001",
                "bizUserId": "1000000001",
                "toCardNo": "6222020000000001",
                "amount": round(random.uniform(10, 100), 2),
                "remark": "locust-recharge",
            },
        )

    @task(1)
    def txn_cross_transfer(self):
        body = {
            "fromCardNo": "6222020000000002",
            "pin": PIN,
            "toCardNo": "6222020000000003",
            "amount": round(random.uniform(10, 150), 2),
            "remark": "locust-cross",
            "workloadProfile": "TXN_CROSS",
        }
        self._post("transaction", "/transfer", body)

    @task(1)
    def txn_degraded_transfer(self):
        body = {
            "fromCardNo": "6222020000000001",
            "pin": PIN,
            "toCardNo": "6222020000000002",
            "amount": round(random.uniform(1, 20), 2),
            "remark": "locust-degraded",
            "workloadProfile": "TXN_DEGRADED",
        }
        self._post("transaction", "/transfer", body)

    # --- loan-service ---
    @task(4)
    def loan_credit_limit(self):
        self._post("loan", "/creditLimit", self._card_body())

    @task(2)
    def loan_repayment_plan(self):
        self._post("loan", "/repaymentPlan", self._card_body())

    @task(1)
    def loan_borrow(self):
        self._post(
            "loan",
            "/borrow",
            {
                "cardNo": "6222020000000001",
                "pin": PIN,
                "amount": round(random.uniform(500, 3000), 2),
                "purpose": "locust-borrow",
                "months": 12,
            },
        )

    # --- merchant-service ---
    @task(3)
    def merchant_list(self):
        self._post("merchant", "/merchantList", {})

    @task(2)
    def merchant_rate_table(self):
        self._post("merchant", "/rateTable", {"merchantId": str(random.choice(MERCHANT_IDS))})

    @task(2)
    def merchant_settlement(self):
        self._post(
            "merchant",
            "/settlement",
            {
                "merchantId": str(random.choice(MERCHANT_IDS)),
                "amount": round(random.uniform(20, 200), 2),
            },
        )

    @task(1)
    def merchant_settlement_overview(self):
        self._post("merchant", "/settlementOverview", {"merchantId": str(random.choice(MERCHANT_IDS))})

    # --- risk-service ---
    @task(3)
    def risk_intercept(self):
        self._post(
            "risk",
            "/intercept",
            {
                "cardNo": "6222020000000001",
                "pin": PIN,
                "scene": random.choice(["TRANSFER", "PAY", "WITHDRAW"]),
                "amount": round(random.uniform(10, 8000), 2),
            },
        )

    @task(1)
    def risk_rule_list(self):
        self._post("risk", "/ruleList", {"operatorPhone": ADMIN_PHONE})

    # --- report-service ---
    @task(1)
    def report_operation(self):
        self._post("report", "/operationReport", {})

    @task(1)
    def report_eod(self):
        self._post("report", "/eodReconcile", {"date": date.today().isoformat()})

    @task(1)
    def report_regulatory(self):
        self._post("report", "/regulatoryReport", {})


class RandomWorkloadUser(HttpUser):
    """
    每次请求随机 workloadProfile（推荐压测 RT 分层 / P95 实验用）。

    启动：locust -f locustfile.py --host=http://localhost:8080 RandomWorkloadUser
    """

    wait_time = between(0.05, 0.35)

    def _post(self, service: str, path: str, body: dict):
        self.client.post(
            "/api/request",
            params={"service": service, "path": path, "method": "POST"},
            json=body,
        )

    @task(5)
    def query_balance(self):
        card = random.choice(["6222020000000001", "6222020000000002", "6222020000000003"])
        body = {"cardNo": card, "pin": "123456"}
        # 可选：偶尔覆盖查余额档位（默认已是档1，一般不必传）
        if random.random() < 0.1:
            body["workloadProfile"] = "ACCT_INQUIRY"
        self._post("account", "/queryBalance", body)

    @task(4)
    def random_transfer(self):
        profile = _weighted_choice(TRANSFER_PROFILE_WEIGHTS)
        body = {
            "fromCardNo": "6222020000000001",
            "pin": "123456",
            "toCardNo": "6222020000000003",
            "amount": round(random.uniform(1, 50), 2),
            "remark": "locust-rand-txn",
        }
        if profile is not None:
            body["workloadProfile"] = profile
        self._post("transaction", "/transfer", body)

    @task(2)
    def random_pay(self):
        profile = _weighted_choice(PAY_PROFILE_WEIGHTS)
        body = {
            "cardNo": "6222020000000001",
            "pin": "123456",
            "merchantId": random.choice([1000, 1001]),
            "amount": round(random.uniform(5, 80), 2),
            "remark": "locust-rand-pay",
        }
        if profile is not None:
            body["workloadProfile"] = profile
        self._post("transaction", "/pay", body)
