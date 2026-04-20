<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">{{ L.eyebrow }}</p>
      <h1 class="svc-title">{{ L.title }}</h1>
      <p class="svc-lead">{{ L.lead }}</p>
    </header>

    <el-row :gutter="16">
      <el-col :xs="24" :md="10">
        <div class="svc-panel">
          <h3 class="block-title">{{ L.blockCfg }}</h3>
          <p class="hint">{{ L.hint }}</p>
          <el-form label-position="top">
            <el-form-item :label="L.merchantId">
              <el-input-number v-model="cfg.merchantId" :min="1" size="large" style="width: 100%" />
            </el-form-item>
            <el-form-item :label="L.newRate">
              <el-input-number v-model="cfg.feeRate" :min="0" :max="0.05" :step="0.0001" :precision="4" size="large" style="width: 100%" />
            </el-form-item>
            <el-button type="primary" :loading="saving" @click="saveRate">{{ L.save }}</el-button>
          </el-form>
        </div>
      </el-col>
      <el-col :xs="24" :md="14">
        <div class="svc-panel">
          <div class="head-row">
            <h3 class="block-title">{{ L.blockTable }}</h3>
            <el-button type="primary" plain :loading="loading" @click="load">{{ L.refresh }}</el-button>
          </div>
          <el-table :data="rates" stripe border style="width: 100%">
            <el-table-column prop="transactionType" :label="L.colScene" min-width="140" />
            <el-table-column prop="rateType" :label="L.colType" width="120" />
            <el-table-column prop="rateValue" :label="L.colPct" width="120">
              <template #default="{ row }">{{ row.rateValue }}%</template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const L = {
  eyebrow: "\u5546\u6237\u670d\u52a1",
  title: "\u8d39\u7387\u7ba1\u7406",
  lead: "\u67e5\u8be2\u8d39\u7387\u8868\uFF08/rateTable\uFF09\u4e0e\u66f4\u65b0\u57fa\u7840\u8d39\u7387\uFF08/rateConfig\uFF09\u3002",
  blockCfg: "\u66f4\u65b0\u57fa\u7840\u8d39\u7387",
  hint: "\u8d39\u7387\u4e3a\u5c0f\u6570\uFF0c\u4f8b\u5982 0.006 \u8868\u793a 0.6%\u3002",
  merchantId: "\u5546\u6237 ID",
  newRate: "\u65b0\u8d39\u7387",
  save: "\u4fdd\u5b58",
  blockTable: "\u8d39\u7387\u8868",
  refresh: "\u5237\u65b0",
  colScene: "\u573a\u666f",
  colType: "\u7c7b\u578b",
  colPct: "\u6570\u503c %",
  loadOk: "\u5df2\u52a0\u8f7d\u8d39\u7387\u8868",
  loadFail: "\u52a0\u8f7d\u5931\u8d25\uFF08\u8bf7\u786e\u8ba4\u5546\u6237 ID \u5df2\u5b58\u5728\uFF09",
  saveOk: "\u8d39\u7387\u5df2\u66f4\u65b0",
  saveFail: "\u4fdd\u5b58\u5931\u8d25"
};

const cfg = ref({ merchantId: 1000, feeRate: 0.006 });
const rates = ref([]);
const loading = ref(false);
const saving = ref(false);

const load = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("merchant", "/rateTable", { merchantId: cfg.value.merchantId });
    rates.value = data.rates || [];
    ElMessage.success(L.loadOk);
  } catch {
    ElMessage.error(L.loadFail);
    rates.value = [];
  } finally {
    loading.value = false;
  }
};

const saveRate = async () => {
  saving.value = true;
  try {
    await gatewayPost("merchant", "/rateConfig", {
      merchantId: cfg.value.merchantId,
      feeRate: cfg.value.feeRate
    });
    ElMessage.success(L.saveOk);
    await load();
  } catch {
    ElMessage.error(L.saveFail);
  } finally {
    saving.value = false;
  }
};

onMounted(() => load());
</script>

<style scoped>
.block-title {
  margin: 0 0 8px;
  font-size: 15px;
  font-weight: 700;
}
.hint {
  margin: 0 0 12px;
  font-size: 12px;
  color: var(--text-muted);
}
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.head-row .block-title {
  margin: 0;
}
</style>
