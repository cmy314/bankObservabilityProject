<template>
  <div class="home">
    <section class="hero">
      <div class="hero-copy">
        <p class="eyebrow">模拟银行性能异常检测与容量趋势预测平台</p>
        <h1>控制台</h1>
        <p class="lead">
          针对系统的性能波动难以及时的识别和进行容量规划的问题，提出的性能异常检测与容量趋势预测方法，搭建一个模拟银行交易的系统，实现瓶颈检测、识别异常指标的场景，并结合历史数据去预测容量趋势。
        </p>
        <div class="hero-tags">
          <el-tag type="primary" effect="dark" round>Vue 3</el-tag>
          <el-tag type="success" effect="plain" round>Spring Boot</el-tag>
          <el-tag effect="plain" round>Prometheus</el-tag>
        </div>
      </div>
      <div class="hero-metrics">
        <div class="metric">
          <span class="metric-label">业务微服务</span>
          <span class="metric-value">账户、 交易、贷款、 风控、报表、 商户</span>
        </div>
        <div class="metric">
          <span class="metric-label">监控</span>
          <span class="metric-value">Prometheus+Grafana</span>
        </div>
        <div class="metric">
          <span class="metric-label">异常检测</span>
          <span class="metric-value">Isolation Forest</span>
        </div>
        <div class="metric">
          <span class="metric-label">容量预测</span>
          <span class="metric-value">Prophet时间序列</span>
        </div>
      </div>
    </section>

    <div class="panel">
      <div class="panel-head">
        <h2>服务速览</h2>
        <span class="panel-hint"></span>
      </div>
      <div class="tiles">
        <div v-for="t in visibleTiles" :key="t.title" class="tile">
          <div class="tile-title">{{ t.title }}</div>
          <ul>
            <li v-for="f in t.items" :key="f">{{ f }}</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";

const allTiles = [
  { title: "账户服务", items: ["查询余额", "开户", "更新资料"] },
  { title: "交易服务", items: ["转账", "支付（联动清结算）", "查询流水"] },
  { title: "贷款服务", items: ["授信额度", "借款申请", "还款计划"] },
  { title: "风控服务", items: ["风控规则", "交易拦截", "黑名单"] },
  { title: "商户服务", items: ["商户接入", "费率管理", "清结算"] }
];

const isRiskAdmin = computed(() => localStorage.getItem("bank_is_admin") === "1");

const visibleTiles = computed(() => {
  if (!isRiskAdmin.value) {
    return allTiles.filter((t) => t.title !== "风控服务");
  }
  return allTiles;
});
</script>

<style scoped>
.home {
  max-width: 1120px;
}

.hero {
  display: grid;
  grid-template-columns: 1.2fr 0.9fr;
  gap: 22px;
  padding: 26px 26px 24px;
  border-radius: 20px;
  background: linear-gradient(120deg, #0f172a 0%, #1d4ed8 48%, #0ea5e9 100%);
  color: #f8fafc;
  margin-bottom: 20px;
  box-shadow: 0 24px 60px rgba(37, 99, 235, 0.35);
}

@media (max-width: 960px) {
  .hero {
    grid-template-columns: 1fr;
  }
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  opacity: 0.85;
}

.hero h1 {
  margin: 0 0 10px;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.lead {
  margin: 0 0 16px;
  font-size: 14px;
  line-height: 1.6;
  color: rgba(248, 250, 252, 0.88);
  max-width: 52ch;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hero-metrics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  align-content: start;
}

.metric {
  background: rgba(15, 23, 42, 0.35);
  border: 1px solid rgba(248, 250, 252, 0.12);
  border-radius: 14px;
  padding: 14px 16px;
}

.metric-label {
  display: block;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  opacity: 0.75;
  margin-bottom: 6px;
}

.metric-value {
  font-size: 18px;
  font-weight: 700;
}

.panel {
  background: #fff;
  border-radius: 18px;
  padding: 20px 22px 22px;
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 14px;
}

.panel-head h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
}

.panel-hint {
  font-size: 12px;
  color: var(--text-muted);
}

.tiles {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

@media (max-width: 640px) {
  .tiles {
    grid-template-columns: 1fr;
  }
}

.tile {
  border-radius: 14px;
  border: 1px solid var(--border);
  padding: 12px 14px;
  background: #f8fafc;
}

.tile-title {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 8px;
}

.tile ul {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.5;
}
</style>
