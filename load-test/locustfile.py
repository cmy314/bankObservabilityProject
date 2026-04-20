from locust import HttpUser, task, between
import random


class BankUser(HttpUser):
    wait_time = between(1, 3)

    @task(2)
    def login(self):
        self.client.post(
            "/api/request",
            params={"service": "auth", "path": "/login", "method": "POST"},
            json={"username": "alice", "password": "123456"},
        )

    @task(3)
    def query_balance(self):
        uid = random.choice([1, 2])
        self.client.post(
            "/api/request",
            params={"service": "account", "path": "/queryBalance", "method": "POST"},
            json={"userId": uid},
        )

    @task(2)
    def transfer(self):
        amount = round(random.uniform(1, 50), 2)
        self.client.post(
            "/api/request",
            params={"service": "transaction", "path": "/transfer", "method": "POST"},
            json={"fromUserId": 1, "toUserId": 2, "amount": amount, "remark": "locust"},
        )
