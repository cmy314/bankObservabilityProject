import { createRouter, createWebHistory } from "vue-router";
import AuthPage from "@/views/AuthPage.vue";
import AppLayout from "@/layout/AppLayout.vue";
import HomePage from "@/views/HomePage.vue";
import BalancePage from "@/views/account/BalancePage.vue";
import HistoryPage from "@/views/account/HistoryPage.vue";
import ProfilePage from "@/views/account/ProfilePage.vue";
import TransferPage from "@/views/transaction/TransferPage.vue";
import PayPage from "@/views/transaction/PayPage.vue";
import RefundPage from "@/views/transaction/RefundPage.vue";
import CreditLimitPage from "@/views/loan/CreditLimitPage.vue";
import BorrowPage from "@/views/loan/BorrowPage.vue";
import RepaymentPlanPage from "@/views/loan/RepaymentPlanPage.vue";
import RulesPage from "@/views/risk/RulesPage.vue";
import InterceptPage from "@/views/risk/InterceptPage.vue";
import BlacklistPage from "@/views/risk/BlacklistPage.vue";
import EodPage from "@/views/report/EodPage.vue";
import RegulatoryPage from "@/views/report/RegulatoryPage.vue";
import OperationPage from "@/views/report/OperationPage.vue";
import OnboardPage from "@/views/merchant/OnboardPage.vue";
import RatePage from "@/views/merchant/RatePage.vue";
import SettlementPage from "@/views/merchant/SettlementPage.vue";

const routes = [
  { path: "/login", component: AuthPage, meta: { public: true, title: "登录" } },
  {
    path: "/",
    component: AppLayout,
    children: [
      { path: "", redirect: "/home" },
      { path: "home", component: HomePage, meta: { title: "首页 · 系统概览" } },
      { path: "account/balance", component: BalancePage, meta: { title: "账户服务 · 查询余额" } },
      { path: "account/history", component: HistoryPage, meta: { title: "账户服务 · 查询流水" } },
      { path: "account/profile", component: ProfilePage, meta: { title: "账户服务 · 更新资料" } },
      { path: "transaction/transfer", component: TransferPage, meta: { title: "交易服务 · 转账" } },
      { path: "transaction/pay", component: PayPage, meta: { title: "交易服务 · 支付" } },
      { path: "transaction/refund", component: RefundPage, meta: { title: "交易服务 · 退款" } },
      { path: "loan/credit-limit", component: CreditLimitPage, meta: { title: "贷款服务 · 授信额度" } },
      { path: "loan/borrow", component: BorrowPage, meta: { title: "贷款服务 · 借款申请" } },
      { path: "loan/repayment-plan", component: RepaymentPlanPage, meta: { title: "贷款服务 · 还款计划" } },
      { path: "risk/rules", component: RulesPage, meta: { title: "风控服务 · 风控规则" } },
      { path: "risk/intercept", component: InterceptPage, meta: { title: "风控服务 · 交易拦截" } },
      { path: "risk/blacklist", component: BlacklistPage, meta: { title: "风控服务 · 黑名单" } },
      { path: "report/eod", component: EodPage, meta: { title: "报表服务 · 日终对账" } },
      { path: "report/regulatory", component: RegulatoryPage, meta: { title: "报表服务 · 监管报表" } },
      { path: "report/operation", component: OperationPage, meta: { title: "报表服务 · 经营报表" } },
      { path: "merchant/onboard", component: OnboardPage, meta: { title: "商户服务 · 商户接入" } },
      { path: "merchant/rate", component: RatePage, meta: { title: "商户服务 · 费率管理" } },
      { path: "merchant/settlement", component: SettlementPage, meta: { title: "商户服务 · 清结算" } }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, _from, next) => {
  const isPublic = to.meta?.public === true || to.path === "/login";
  const loggedIn = localStorage.getItem("bank_logged_in") === "1";

  if (!isPublic && !loggedIn) {
    next({ path: "/login", query: { redirect: to.fullPath } });
    return;
  }
  if (to.path === "/login" && loggedIn) {
    const r = to.query.redirect;
    next(typeof r === "string" && r.startsWith("/") ? r : "/home");
    return;
  }
  next();
});

export default router;
