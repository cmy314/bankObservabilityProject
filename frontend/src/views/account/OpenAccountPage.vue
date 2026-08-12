<template>
  <PageCard
    eyebrow="账户服务"
    title="开户"
    subtitle="核对注册时预留的证件号与绑定手机号，校验登录密码后，系统将分配 16 位卡号（卡密与登录密码一致）。"
    result-title="办理结果"
    :result-rows="resultRows"
    :result-visible="!!openResult"
  >
    <el-form :model="form" label-width="100px" class="compact-form" @submit.prevent>
      <el-form-item label="证件号">
        <el-input v-model="form.idNumber" autocomplete="off" placeholder="与注册时一致" />
      </el-form-item>
      <el-form-item label="绑定手机号">
        <el-input v-model="form.phone" inputmode="numeric" autocomplete="username" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password autocomplete="new-password" />
      </el-form-item>
      <el-form-item label="确认密码">
        <el-input v-model="form.confirmPassword" type="password" show-password autocomplete="new-password" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">提交开户</el-button>
      </el-form-item>
    </el-form>
    <template v-if="openResult && openResult.status === 'SUCCESS'" #result>
      <p class="hint">
        请妥善保存卡号；办理转账、查询等交易时使用该卡号与当前登录密码作为卡密。
      </p>
    </template>
  </PageCard>
</template>

<script setup>
import { computed, ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({
  idNumber: "",
  phone: "",
  password: "",
  confirmPassword: ""
});

const openResult = ref(null);
const loading = ref(false);

const resultRows = computed(() => {
  if (!openResult.value) {
    return [];
  }
  const r = openResult.value;
  if (r.status === "SUCCESS") {
    return [
      { label: "状态", value: r.message },
      { label: "卡号（16 位）", value: r.cardNo }
    ];
  }
  return [
    { label: "状态", value: "失败" },
    { label: "说明", value: r.message }
  ];
});

const submit = async () => {
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning("两次输入的密码不一致");
    openResult.value = { cardNo: null, status: "FAILED", message: "两次输入的密码不一致" };
    return;
  }
  loading.value = true;
  openResult.value = null;
  try {
    const data = await gatewayPost("auth", "/openAccount", { ...form.value });
    openResult.value = data;
    if (data?.status === "SUCCESS") {
      ElMessage.success(data.message || "开户成功");
    } else {
      ElMessage.warning(data?.message || "开户失败");
    }
  } catch (e) {
    const msg = e?.message || "开户失败";
    openResult.value = { cardNo: null, status: "FAILED", message: msg };
    ElMessage.error(msg);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.compact-form {
  max-width: 440px;
}
.hint {
  margin: 0;
  font-size: 13px;
  color: var(--text-muted, #64748b);
  line-height: 1.5;
}
</style>
