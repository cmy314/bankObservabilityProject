<template>
  <div class="svc-page">
    <header class="svc-hero">
      <p class="svc-eyebrow">{{ L.eyebrow }}</p>
      <h1 class="svc-title">{{ L.title }}</h1>
      <p class="svc-lead">{{ L.lead }}</p>
    </header>

    <div class="svc-panel">
      <el-form :model="form" label-width="100px" class="form-max">
        <CardAuthFields
          v-model:cardNo="form.cardNo"
          v-model:pin="form.pin"
          :card-label="L.cardNo"
          :pin-label="L.pin"
        />
        <el-form-item :label="L.amount">
          <el-input-number v-model="form.amount" :min="1000" :step="1000" size="large" />
        </el-form-item>
        <el-form-item :label="L.months">
          <el-select v-model="form.months" size="large" style="width: 200px">
            <el-option :label="L.opt3" :value="3" />
            <el-option :label="L.opt6" :value="6" />
            <el-option :label="L.opt12" :value="12" />
            <el-option :label="L.opt24" :value="24" />
          </el-select>
        </el-form-item>
        <el-form-item :label="L.purpose">
          <el-input v-model="form.purpose" :placeholder="L.purposePh" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="submit">{{ L.submit }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="resp" class="svc-panel">
      <el-alert :type="resp.status === 'APPROVED' ? 'success' : 'info'" :title="resp.message" show-icon />
      <el-descriptions v-if="resp.loanId" :column="2" border class="mt">
        <el-descriptions-item :label="L.loanId">{{ resp.loanId }}</el-descriptions-item>
        <el-descriptions-item :label="L.status">
          <el-tag type="success">{{ resp.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="L.approved">¥ {{ Number(resp.approvedAmount).toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item :label="L.rate">{{ resp.interestRate }}%{{ L.rateHint }}</el-descriptions-item>
        <el-descriptions-item :label="L.remaining" :span="2">
          ¥ {{ Number(resp.remainingLimit).toLocaleString() }}
        </el-descriptions-item>
      </el-descriptions>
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
  title: "\u501f\u6b3e\u7533\u8bf7",
  lead: "",
  cardNo: "\u5361\u53f7",
  cardNoPh: "\u8f93\u5165\u94f6\u884c\u5361\u53f7\uFF08\u4ec5\u6570\u5b57\uFF09",
  pin: "\u5361\u5bc6\u7801",
  pinPh: "\u6f14\u793a\u9ed8\u8ba4\uFF1a123456",
  amount: "\u501f\u6b3e\u91d1\u989d",
  months: "\u671f\u6570\uFF08\u6708\uFF09",
  opt3: "3 \u4e2a\u6708",
  opt6: "6 \u4e2a\u6708",
  opt12: "12 \u4e2a\u6708",
  opt24: "24 \u4e2a\u6708",
  purpose: "\u8d44\u91d1\u7528\u9014",
  purposePh: "\u4f8b\u5982\uFF1a\u4e2a\u4eba\u6d88\u8d39 / \u7ecf\u8425\u5468\u8f6c",
  submit: "\u63d0\u4ea4\u7533\u8bf7",
  loanId: "\u501f\u636e\u53f7",
  status: "\u72b6\u6001",
  approved: "\u6279\u590d\u91d1\u989d",
  rate: "\u6267\u884c\u6708\u5229\u7387",
  rateHint: "\uFF08\u6f14\u793a\u503c\uFF09",
  remaining: "\u5269\u4f59\u53ef\u7528\u6388\u4fe1",
  msgOk: "\u5df2\u63d0\u4ea4",
  msgFail: "\u7533\u8bf7\u5931\u8d25"
};

const form = ref({
  cardNo: "",
  pin: "",
  amount: 10000,
  months: 12,
  purpose: "\u4e2a\u4eba\u6d88\u8d39"
});
const resp = ref(null);
const loading = ref(false);

const submit = async () => {
  loading.value = true;
  try {
    resp.value = await gatewayPost("loan", "/borrow", form.value);
    ElMessage.success(resp.value.message || L.msgOk);
  } catch {
    ElMessage.error(L.msgFail);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.form-max {
  max-width: 520px;
}
.mt {
  margin-top: 16px;
}
</style>
