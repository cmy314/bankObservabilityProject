<template>
  <PageCard
    eyebrow="交易服务"
    title="转账"
    subtitle=""
    result-title="转账结果"
    :result-rows="resultRows"
  >
    <el-form :model="form" label-width="96px" class="compact-form">
      <CardAuthFields v-model:cardNo="form.fromCardNo" v-model:pin="form.pin" card-label="付款卡号" />
      <el-form-item label="收款卡号">
        <el-input v-model="form.toCardNo" size="large" placeholder="输入收款卡号（仅数字）" />
      </el-form-item>
      <el-form-item label="金额">
        <el-input-number v-model="form.amount" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">提交转账</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";
import CardAuthFields from "@/components/CardAuthFields.vue";

const form = ref({
  fromCardNo: "",
  pin: "",
  toCardNo: "6217000012340002",
  amount: 100,
  remark: "demo-transfer"
});
const resultRows = ref([]);
const loading = ref(false);

const submit = async () => {
  resultRows.value = [];
  loading.value = true;
  try {
    const data = await gatewayPost("transaction", "/transfer", form.value);
    resultRows.value = [
      { label: "处理说明", value: data.message || "—" },
      { label: "交易单号", value: data.transactionId != null ? String(data.transactionId) : "—" }
    ];
    ElMessage.success("提交成功");
  } catch {
    ElMessage.error("转账失败，请检查输入或服务状态");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.compact-form {
  max-width: 480px;
}
</style>
