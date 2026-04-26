<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">{{ L.eyebrow }}</p>
      <h1 class="svc-title">{{ L.title }}</h1>
      <p class="svc-lead">{{ L.lead }}</p>
    </header>

    <div class="svc-panel">
      <el-form label-width="100px" class="form-block" @submit.prevent>
        <CardAuthFields
          v-model:cardNo="form.cardNo"
          v-model:pin="form.pin"
          :card-label="L.cardNo"
          :pin-label="L.pin"
        />
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="query">{{ L.gen }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="plans.length" class="svc-panel">
      <el-table :data="plans" stripe border style="width: 100%">
        <el-table-column prop="loanId" :label="L.colLoan" width="100" />
        <el-table-column prop="period" :label="L.colPeriod" width="80" />
        <el-table-column prop="dueDate" :label="L.colDue" width="120" />
        <el-table-column prop="principal" :label="L.colPrincipal" width="120">
          <template #default="{ row }">¥ {{ fmt(row.principal) }}</template>
        </el-table-column>
        <el-table-column prop="interest" :label="L.colInterest" width="120">
          <template #default="{ row }">¥ {{ fmt(row.interest) }}</template>
        </el-table-column>
        <el-table-column prop="totalPayment" :label="L.colTotal" width="120">
          <template #default="{ row }">¥ {{ fmt(row.totalPayment) }}</template>
        </el-table-column>
        <el-table-column prop="status" :label="L.colStatus" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PAID' ? 'success' : 'warning'" size="small">
              {{ row.status === "PAID" ? L.paid : L.pending }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";
import CardAuthFields from "@/components/CardAuthFields.vue";

const L = {
  eyebrow: "\u8d37\u6b3e\u670d\u52a1",
  title: "\u8fd8\u6b3e\u8ba1\u5212",
  lead: "",
  cardNo: "\u5361\u53f7",
  cardNoPh: "\u8f93\u5165\u94f6\u884c\u5361\u53f7\uFF08\u4ec5\u6570\u5b57\uFF09",
  pin: "\u5361\u5bc6\u7801",
  pinPh: "\u6f14\u793a\u9ed8\u8ba4\uFF1a123456",
  gen: "\u751f\u6210\u8ba1\u5212",
  colLoan: "\u501f\u636e\u53f7",
  colPeriod: "\u671f\u6b21",
  colDue: "\u5e94\u8fd8\u65e5",
  colPrincipal: "\u672c\u91d1",
  colInterest: "\u5229\u606f",
  colTotal: "\u672c\u671f\u5408\u8ba1",
  colStatus: "\u72b6\u6001",
  paid: "\u5df2\u8fd8",
  pending: "\u5f85\u8fd8",
  ok: "\u5df2\u751f\u6210\u8fd8\u6b3e\u8ba1\u5212",
  fail: "\u67e5\u8be2\u5931\u8d25"
};

const form = ref({ cardNo: "", pin: "" });
const plans = ref([]);
const loading = ref(false);

const fmt = (n) => Number(n).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const query = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("loan", "/repaymentPlan", form.value);
    plans.value = data.plans || [];
    ElMessage.success(L.ok);
  } catch {
    ElMessage.error(L.fail);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.form-block {
  max-width: 520px;
}
</style>
