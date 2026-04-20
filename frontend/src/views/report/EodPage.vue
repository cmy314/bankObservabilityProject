<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">{{ L.eyebrow }}</p>
      <h1 class="svc-title">{{ L.title }}</h1>
      <p class="svc-lead">{{ L.lead }}</p>
    </header>

    <div class="svc-panel">
      <el-form :inline="true">
        <el-form-item :label="L.dateLabel">
          <el-date-picker v-model="dateVal" type="date" value-format="YYYY-MM-DD" :placeholder="L.datePh" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="loadReport">{{ L.pull }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="report" class="svc-panel">
      <el-row :gutter="12" class="stats">
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s1 }}</span>
            <span class="s-value">{{ report.summary?.totalTransactions?.toLocaleString?.() }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s2 }}</span>
            <span class="s-value">? {{ fmt(report.summary?.totalAmount) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s3 }}</span>
            <span class="s-value">{{ report.summary?.exceptionCount }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">{{ L.s4 }}</span>
            <span class="s-value">{{ report.summary?.status }}</span>
          </div>
        </el-col>
      </el-row>

      <el-table :data="report.records" stripe border class="mt" style="width: 100%">
        <el-table-column prop="channel" :label="L.c1" width="120" />
        <el-table-column prop="totalCount" :label="L.c2" width="100" />
        <el-table-column prop="totalAmount" :label="L.c3" min-width="140">
          <template #default="{ row }">? {{ fmt(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="successCount" :label="L.c4" width="90" />
        <el-table-column prop="failCount" :label="L.c5" width="90" />
        <el-table-column prop="status" :label="L.c6" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
          </template>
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
  title: "\u65e5\u7ec8\u5bf9\u8d26",
  lead: "POST /eodReconcile\uFF0c\u8fd4\u56de\u6c47\u603b\u6307\u6807\u4e0e\u5404\u6e20\u9053\u5bf9\u8d26\u884c\u3002",
  dateLabel: "\u5bf9\u8d26\u65e5\u671f",
  datePh: "\u9009\u62e9\u65e5\u671f",
  pull: "\u62c9\u53d6\u62a5\u8868",
  s1: "\u4ea4\u6613\u603b\u7b14\u6570",
  s2: "\u4ea4\u6613\u603b\u91d1\u989d",
  s3: "\u5f02\u5e38\u7b14\u6570",
  s4: "\u72b6\u6001",
  c1: "\u6e20\u9053",
  c2: "\u7b14\u6570",
  c3: "\u91d1\u989d",
  c4: "\u6210\u529f",
  c5: "\u5931\u8d25",
  c6: "\u5bf9\u8d26",
  ok: "\u5df2\u52a0\u8f7d",
  fail: "\u52a0\u8f7d\u5931\u8d25"
};

const pad = (n) => String(n).padStart(2, "0");
const today = () => {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
};

const dateVal = ref(today());
const report = ref(null);
const loading = ref(false);

const fmt = (n) => (n == null ? "-" : Number(n).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }));

const loadReport = async () => {
  loading.value = true;
  try {
    report.value = await gatewayPost("report", "/eodReconcile", { date: dateVal.value || today() });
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
