<template>
  <PageCard
    eyebrow="交易服务"
    title="转账"
    subtitle="POST /transfer，演示资金在账户之间的划转。"
    :result-text="result"
  >
    <el-form :model="form" label-width="96px" class="compact-form">
      <el-form-item label="付款用户">
        <el-input-number v-model="form.fromUserId" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="收款用户">
        <el-input-number v-model="form.toUserId" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="金额">
        <el-input-number v-model="form.amount" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" @click="submit">提交转账</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({
  fromUserId: Number(localStorage.getItem("bank_user_id") || 1),
  toUserId: 2,
  amount: 100,
  remark: "demo-transfer"
});
const result = ref("");

const submit = async () => {
  const data = await gatewayPost("transaction", "/transfer", form.value);
  result.value = JSON.stringify(data, null, 2);
};
</script>

<style scoped>
.compact-form {
  max-width: 480px;
}
</style>
