<template>
  <PageCard
    eyebrow="交易服务"
    title="支付"
    subtitle=""
    result-title="支付结果"
    :result-rows="resultRows"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <CardAuthFields v-model:cardNo="form.cardNo" v-model:pin="form.pin" />
      <el-form-item label="商户编号">
        <el-input v-model="form.merchantId" size="large" placeholder="例如：1000" />
      </el-form-item>
      <el-form-item label="金额">
        <el-input-number v-model="form.amount" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" size="large" />
      </el-form-item>
      <el-form-item>
        <el-space wrap>
          <el-button type="danger" size="large" :loading="loading" @click="submit">提交支付</el-button>
        </el-space>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const router = useRouter();
import PageCard from "@/components/PageCard.vue";
import CardAuthFields from "@/components/CardAuthFields.vue";

const form = ref({
  cardNo: "",
  pin: "",
  merchantId: "1000",
  amount: 60,
  remark: ""
});
const resultRows = ref([]);
const loading = ref(false);

const goSettlement = () => {
  const raw = String(form.value.merchantId ?? "").trim();
  if (!raw) {
    ElMessage.warning("请先填写有效的商户编号");
    return;
  }
  const n = Number(raw);
  if (/^\d+$/.test(raw) && Number.isFinite(n) && n > 0) {
    router.push({ path: "/merchant/settlement", query: { merchantId: String(n) } });
  } else {
    router.push({ path: "/merchant/settlement", query: { merchantId: raw } });
  }
};

const submit = async () => {
  resultRows.value = [];
  loading.value = true;
  try {
    const merchantId = Number(form.value.merchantId);
    if (!Number.isFinite(merchantId) || merchantId <= 0) {
      ElMessage.error("请输入正确的商户编号");
      return;
    }
    const data = await gatewayPost("transaction", "/pay", {
      cardNo: form.value.cardNo,
      pin: form.value.pin,
      merchantId,
      amount: form.value.amount,
      remark: form.value.remark
    });
    resultRows.value = [
      { label: "处理说明", value: data.message || "—" },
      { label: "商户编号", value: String(merchantId) },
      { label: "交易单号", value: data.transactionId != null ? String(data.transactionId) : "—" }
    ];
    ElMessage.success("提交成功");
  } catch {
    ElMessage.error("支付失败，请检查输入或服务状态");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.compact-form {
  max-width: 440px;
}
</style>
