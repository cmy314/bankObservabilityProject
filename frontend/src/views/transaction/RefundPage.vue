<template>
  <PageCard
    eyebrow="交易服务"
    title="退款"
    subtitle="POST /refund，模拟原路退回。"
    :result-text="result"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <el-form-item label="用户 ID">
        <el-input-number v-model="form.userId" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="金额">
        <el-input-number v-model="form.amount" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="success" size="large" @click="submit">提交退款</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({
  userId: Number(localStorage.getItem("bank_user_id") || 1),
  amount: 20,
  remark: "demo-refund"
});
const result = ref("");

const submit = async () => {
  const data = await gatewayPost("transaction", "/refund", form.value);
  result.value = JSON.stringify(data, null, 2);
};
</script>

<style scoped>
.compact-form {
  max-width: 440px;
}
</style>
