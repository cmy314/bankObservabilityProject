<template>
  <div class="svc-page">
    <header class="svc-hero">
      <p class="svc-eyebrow">贷款服务</p>
      <h1 class="svc-title">授信额度</h1>
    </header>

    <div class="svc-panel">
      <el-form label-width="100px" class="form-block" @submit.prevent>
        <CardAuthFields v-model:cardNo="form.cardNo" v-model:pin="form.pin" />
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="query">查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="result" class="svc-panel">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户 ID">{{ result.userId }}</el-descriptions-item>
        <el-descriptions-item label="信用等级">
          <el-tag :type="tagType(result.creditLevel)">{{ result.creditLevel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="授信额度">
          <span class="money">¥ {{ fmt(result.creditLimit) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已用额度">
          <span>¥ {{ fmt(result.usedAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="可用额度">
          <span class="money">¥ {{ fmt(result.availableAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="参考年化">
          {{ (Number(result.annualRate) * 100).toFixed(2) }}%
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

const form = ref({ cardNo: "", pin: "" });
const result = ref(null);
const loading = ref(false);

const fmt = (n) => Number(n).toLocaleString();

const tagType = (level) => {
  if (level === "AA" || level === "AAA") return "success";
  if (level === "A") return "warning";
  return "info";
};

const query = async () => {
  loading.value = true;
  try {
    result.value = await gatewayPost("loan", "/creditLimit", form.value);
    ElMessage.success("查询成功");
  } catch {
    ElMessage.error("查询失败，请检查 loan-service 与 Gateway");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.money {
  color: #059669;
  font-weight: 600;
}
.form-block {
  max-width: 520px;
}
</style>
