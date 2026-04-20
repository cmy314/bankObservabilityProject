<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">{{ L.eyebrow }}</p>
      <h1 class="svc-title">{{ L.title }}</h1>
      <p class="svc-lead">{{ L.lead }}</p>
    </header>

    <div class="svc-panel">
      <el-button type="primary" :loading="loading" @click="loadReport">{{ L.refresh }}</el-button>
    </div>

    <div v-if="summary" class="svc-panel">
      <el-row :gutter="12" class="stats">
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s1 }}</span>
            <span class="s-value">{{ summary.activeUsers?.toLocaleString?.() }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s2 }}</span>
            <span class="s-value">? {{ fmt(summary.transactionAmount) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s3 }}</span>
            <span class="s-value">{{ fmt(summary.growthRate) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s4 }}</span>
            <span class="s-value">? {{ fmt(summary.revenue) }}</span>
          </div>
        </el-col>
      </el-row>

      <el-table :data="details" stripe border class="mt" style="width: 100%">
        <el-table-column prop="date" :label="L.c1" width="120" />
        <el-table-column prop="newUsers" :label="L.c2" width="110" />
        <el-table-column prop="transactions" :label="L.c3" width="110" />
        <el-table-column prop="amount" :label="L.c4" min-width="130">
          <template #default="{ row }">? {{ fmt(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="revenue" :label="L.c5" min-width="120">
          <template #default="{ row }">? {{ fmt(row.revenue) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const L = {
  eyebrow: "\u62a5\u8868\u670d\u52a1",
  title: "\u7ecf\u8425\u62a5\u8868",
  lead: "POST /operationReport\uFF0c\u8fd4\u56de\u6838\u5fc3\u7ecf\u8425\u6307\u6807\u4e0e\u6309\u65e5\u660e\u7ec6\u3002",
  refresh: "\u5237\u65b0",
  s1: "\u6d3b\u8dc3\u7528\u6237",
  s2: "\u4ea4\u6613\u91d1\u989d",
  s3: "\u73af\u6bd4\u589e\u957f %",
  s4: "\u6536\u5165",
  c1: "\u65e5\u671f",
  c2: "\u65b0\u589e\u7528\u6237",
  c3: "\u4ea4\u6613\u7b14\u6570",
  c4: "\u4ea4\u6613\u91d1\u989d",
  c5: "\u6536\u5165",
  ok: "\u5df2\u52a0\u8f7d",
  fail: "\u52a0\u8f7d\u5931\u8d25"
};

const summary = ref(null);
const details = ref([]);
const loading = ref(false);

const fmt = (n) => (n == null ? "-" : Number(n).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }));

const loadReport = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("report", "/operationReport", {});
    summary.value = data.summary || null;
    details.value = data.details || [];
    ElMessage.success(L.ok);
  } catch {
    ElMessage.error(L.fail);
  } finally {
    loading.value = false;
  }
};

onMounted(() => loadReport());
</script>

<style scoped>
.stats {
  margin-bottom: 8px;
}
.stat {
  background: #f8fafc;
  border-radius: 12px;
  padding: 14px 12px;
  border: 1px solid var(--border);
  text-align: center;
}
.s-label {
  display: block;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 6px;
}
.s-value {
  font-size: 17px;
  font-weight: 700;
}
.mt {
  margin-top: 16px;
}
</style>
