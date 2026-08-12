<template>
  <el-container class="shell">
    <el-aside width="256px" class="aside">
      <div class="brand">
        <div class="brand-mark">B</div>
        <div class="brand-text">
          <div class="brand-title">SimuBank-Pulse</div>
          <div class="brand-sub">模拟银行性能异常检测与容量趋势预测平台</div>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activeMenu" class="side-menu" router unique-opened background-color="transparent">
          <el-sub-menu index="home">
            <template #title>
              <span class="mi mi--home" />
              首页
            </template>
            <el-menu-item index="/home">系统概览</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="account">
            <template #title>
              <span class="mi mi--wallet" />
              账户服务
            </template>
            <el-menu-item index="/account/balance">查询余额</el-menu-item>
            <el-menu-item index="/account/open-account">开户</el-menu-item>
            <el-menu-item index="/account/profile">更新资料</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="transaction">
            <template #title>
              <span class="mi mi--swap" />
              交易服务
            </template>
            <el-menu-item index="/transaction/transfer">转账</el-menu-item>
            <el-menu-item index="/transaction/recharge">充值</el-menu-item>
            <el-menu-item index="/transaction/pay">支付</el-menu-item>
            <el-menu-item index="/transaction/history">查询流水</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="loan">
            <template #title>
              <span class="mi mi--loan" />
              贷款服务
            </template>
            <el-menu-item index="/loan/credit-limit">授信额度</el-menu-item>
            <el-menu-item index="/loan/borrow">借款申请</el-menu-item>
            <el-menu-item index="/loan/repayment-plan">还款计划</el-menu-item>
          </el-sub-menu>

          <el-sub-menu v-if="isRiskAdmin" index="risk">
            <template #title>
              <span class="mi mi--shield" />
              风控服务
            </template>
            <el-menu-item index="/risk/rules">风控规则</el-menu-item>
            <el-menu-item index="/risk/intercept">交易拦截</el-menu-item>
            <el-menu-item index="/risk/blacklist">黑名单</el-menu-item>
          </el-sub-menu>

          <!-- 暂时隐藏侧栏「报表服务」；改为 true 即可恢复显示 -->
          <el-sub-menu v-if="showReportMenu" index="report">
            <template #title>
              <span class="mi mi--chart" />
              报表服务
            </template>
            <el-menu-item index="/report/eod">日终对账</el-menu-item>
            <el-menu-item index="/report/regulatory">监管报表</el-menu-item>
            <el-menu-item index="/report/operation">经营报表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="merchant">
            <template #title>
              <span class="mi mi--store" />
              商户服务
            </template>
            <el-menu-item index="/merchant/onboard">商户接入</el-menu-item>
            <el-menu-item index="/merchant/rate">费率管理</el-menu-item>
            <el-menu-item index="/merchant/settlement">清结算</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-scrollbar>

      <div class="aside-foot">

      </div>
    </el-aside>

    <el-container class="main-wrap">
      <el-header class="topbar">
        <div>
          <div class="crumb">{{ route.meta.title || "银行系统" }}</div>
        </div>
        <div class="topbar-actions">
          <el-tag v-if="sessionLabel" type="info" effect="plain" round>{{ sessionLabel }}</el-tag>
          <el-button text type="primary" @click="router.push('/home')">回到首页</el-button>
          <el-button type="danger" plain size="small" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
/** 侧栏是否显示「报表服务」（路由与页面保留，仅菜单隐藏） */
const showReportMenu = false;
const activeMenu = computed(() => route.path);
const isRiskAdmin = computed(() => localStorage.getItem("bank_is_admin") === "1");

const sessionLabel = computed(() => {
  const u = localStorage.getItem("bank_username");
  const id = localStorage.getItem("bank_user_id");
  if (!u && !id) return "";
  return `用户 ${u || "guest"} · 客户号 ${id || "—"}`;
});

const logout = () => {
  localStorage.removeItem("bank_logged_in");
  localStorage.removeItem("bank_username");
  localStorage.removeItem("bank_user_id");
  localStorage.removeItem("bank_is_admin");
  ElMessage.success("已退出登录");
  router.push("/login");
};
</script>

<style scoped>
.shell {
  min-height: 100vh;
  background: var(--bg-app, #f0f4f8);
}

.aside {
  background: linear-gradient(165deg, #0b1220 0%, #111827 42%, #0f172a 100%);
  color: #e5e7eb;
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(148, 163, 184, 0.12);
}

.brand {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 20px 18px 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.12);
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #38bdf8, #2563eb);
  display: grid;
  place-items: center;
  font-weight: 800;
  color: #fff;
  font-size: 18px;
}

.brand-title {
  font-weight: 700;
  font-size: 15px;
  letter-spacing: 0.02em;
}

.brand-sub {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.menu-scroll {
  flex: 1;
  padding: 10px 8px 16px;
}

.side-menu {
  border-right: none;
}

.side-menu :deep(.el-sub-menu__title),
.side-menu :deep(.el-menu-item) {
  color: #cbd5e1 !important;
  border-radius: 10px;
  margin: 2px 0;
}

.side-menu :deep(.el-menu-item:hover),
.side-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(148, 163, 184, 0.12) !important;
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #fff !important;
  background: linear-gradient(90deg, rgba(37, 99, 235, 0.35), rgba(56, 189, 248, 0.15)) !important;
}

.mi {
  display: inline-block;
  width: 18px;
  height: 18px;
  margin-right: 8px;
  vertical-align: -3px;
  opacity: 0.9;
  background: currentColor;
  mask: var(--m) center / contain no-repeat;
  -webkit-mask: var(--m) center / contain no-repeat;
}
.mi--home {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6'/%3E%3C/svg%3E");
}
.mi--wallet {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z'/%3E%3C/svg%3E");
}
.mi--swap {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M8 7h12M8 12h12m-12 5h12M4 7h.01M4 12h.01M4 17h.01'/%3E%3C/svg%3E");
}
.mi--loan {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z'/%3E%3C/svg%3E");
}
.mi--shield {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z'/%3E%3C/svg%3E");
}
.mi--chart {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z'/%3E%3C/svg%3E");
}
.mi--store {
  --m: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='white'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' stroke-width='2' d='M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z'/%3E%3C/svg%3E");
}

.aside-foot {
  padding: 14px 18px 18px;
  font-size: 12px;
  color: #94a3b8;
  border-top: 1px solid rgba(148, 163, 184, 0.12);
}

.foot-value {
  color: #e2e8f0;
  font-weight: 600;
  margin-top: 4px;
}

.main-wrap {
  min-width: 0;
}

.topbar {
  height: 64px !important;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px !important;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border, #e2e8f0);
}

.crumb {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.hint {
  font-size: 12px;
  color: var(--text-muted, #64748b);
  margin-top: 2px;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.content {
  padding: 22px 24px 32px !important;
}
</style>
