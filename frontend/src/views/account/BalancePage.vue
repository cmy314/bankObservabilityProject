<template>
  <PageCard
    eyebrow="账户服务"
    title="查询余额"
    subtitle="POST /queryBalance，经 Gateway 转发至 account-service。"
    :result-text="result"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <el-form-item label="用户 ID">
        <el-input-number v-model="form.userId" :min="1" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" @click="submit">查询</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({ userId: Number(localStorage.getItem("bank_user_id") || 1) });
const result = ref("");

const submit = async () => {
  const data = await gatewayPost("account", "/queryBalance", form.value);
  result.value = JSON.stringify(data, null, 2);
};
</script>

<style scoped>
.compact-form {
  max-width: 420px;
}
</style>
