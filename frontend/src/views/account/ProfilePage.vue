<template>
  <PageCard
    eyebrow="账户服务"
    title="更新资料"
    subtitle="POST /updateProfile，演示写类账户操作。"
    :result-text="result"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <el-form-item label="用户 ID">
        <el-input-number v-model="form.userId" :min="1" size="large" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.fullName" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="warning" size="large" @click="submit">更新</el-button>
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
  fullName: "Alice Zhang"
});
const result = ref("");

const submit = async () => {
  const data = await gatewayPost("account", "/updateProfile", form.value);
  result.value = JSON.stringify(data, null, 2);
};
</script>

<style scoped>
.compact-form {
  max-width: 460px;
}
</style>
