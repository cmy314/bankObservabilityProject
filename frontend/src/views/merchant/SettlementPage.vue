<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">商户服务</p>
      <h1 class="svc-title">清结算</h1>
    </header>

    <div class="svc-panel">
      <el-form :inline="true">
        <el-form-item label="商户">
          <el-input v-model="merchantId" size="large" placeholder="内部 ID（如 1001）或业务号（如 M00001001）" style="min-width: 280px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="ovLoading" @click="loadOverview">刷新总览</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="overview" class="svc-panel">
      <el-row :gutter="12" class="stats">
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">待结算</span>
            <span class="s-value">¥ {{ fmt(overview.pendingAmount) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">已结算</span>
            <span class="s-value">¥ {{ fmt(overview.settledAmount) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">冻结</span>
            <span class="s-value">¥ {{ fmt(overview.frozenAmount) }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat">
            <span class="s-label">结算笔数</span>
            <span class="s-value">{{ overview.settlementCount }}</span>
          </div>
        </el-col>
      </el-row>

      <el-table :data="overview.records" stripe border class="mt" style="width: 100%">
        <el-table-column prop="id" label="单号" min-width="140" />
        <el-table-column prop="merchantId" label="商户" width="90" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">¥ {{ fmt(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="fee" label="手续费" width="110">
          <template #default="{ row }">¥ {{ fmt(row.fee) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已结算' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" min-width="140" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>
    </div>

    <div class="svc-panel">
      <h3 class="block-title">结算试算</h3>
      <el-form :inline="true">
        <el-form-item label="结算金额">
          <el-input-number v-model="trial.amount" :min="1" :precision="2" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="success" :loading="trialLoading" @click="runTrial">计算</el-button>
        </el-form-item>
      </el-form>
      <el-descriptions v-if="trialResult" :column="2" border class="mt">
        <el-descriptions-item label="应付商户">{{ fmt(trialResult.settleAmount) }}</el-descriptions-item>
        <el-descriptions-item label="手续费">{{ fmt(trialResult.feeDeducted) }}</el-descriptions-item>
        <el-descriptions-item label="周期">{{ trialResult.cycle }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ trialResult.status }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const route = useRoute();

const merchantId = ref("1000");
const overview = ref(null);
const ovLoading = ref(false);

const trial = ref({ amount: 50000 });
const trialResult = ref(null);
const trialLoading = ref(false);

const fmt = (n) => (n == null ? "-" : Number(n).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }));

const loadOverview = async () => {
  ovLoading.value = true;
  try {
    const key = String(merchantId.value ?? "").trim();
    if (!key) {
      ElMessage.warning("请输入商户内部 ID 或业务商户号");
      overview.value = null;
      return;
    }
    overview.value = await gatewayPost("merchant", "/settlementOverview", { merchantId: key });
    ElMessage.success("已刷新");
  } catch (e) {
    ElMessage.error(e?.message || "总览加载失败（商户需已存在）");
    overview.value = null;
  } finally {
    ovLoading.value = false;
  }
};

const runTrial = async () => {
  trialLoading.value = true;
  try {
    const key = String(merchantId.value ?? "").trim();
    if (!key) {
      ElMessage.warning("请输入商户内部 ID 或业务商户号");
      return;
    }
    trialResult.value = await gatewayPost("merchant", "/settlement", {
      merchantId: key,
      amount: trial.value.amount
    });
    ElMessage.success("试算完成");
  } catch (e) {
    ElMessage.error(e?.message || "试算失败");
  } finally {
    trialLoading.value = false;
  }
};

onMounted(() => {
  const q = route.query.merchantId;
  if (q != null && q !== "") {
    const raw = Array.isArray(q) ? q[0] : q;
    const s = String(raw).trim();
    if (s) merchantId.value = s;
  }
  loadOverview();
});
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
  font-size: 16px;
  font-weight: 700;
}
.mt {
  margin-top: 14px;
}
.block-title {
  margin: 0 0 12px;
  font-size: 15px;
  font-weight: 700;
}
</style>
