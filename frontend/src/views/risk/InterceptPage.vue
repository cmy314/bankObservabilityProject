<template>
  <div class="svc-page">
    <header class="svc-hero">
      <p class="svc-eyebrow">风控服务</p>
      <h1 class="svc-title">交易拦截</h1>
      <p class="svc-lead">POST /intercept，根据黑名单与金额阈值返回是否放行及风险评分。</p>
    </header>

    <div class="svc-panel">
      <el-form :model="form" label-width="100px" class="form-max">
        <el-form-item label="用户 ID">
          <el-input-number v-model="form.userId" :min="1" size="large" />
        </el-form-item>
        <el-form-item label="交易金额">
          <el-input-number v-model="form.amount" :min="0" :precision="2" size="large" />
        </el-form-item>
        <el-form-item label="场景编码">
          <el-select v-model="form.scene" size="large" style="width: 100%">
            <el-option label="转账 TRANSFER" value="TRANSFER" />
            <el-option label="支付 PAYMENT" value="PAYMENT" />
            <el-option label="提现 WITHDRAW" value="WITHDRAW" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="check">执行风控</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="result" class="svc-panel">
      <div class="row">
        <span class="label">风险等级</span>
        <el-tag :type="levelType(result.riskLevel)" size="large">{{ labelLevel(result.riskLevel) }}</el-tag>
        <span class="score">评分 {{ result.riskScore }}</span>
      </div>
      <div class="row mt">
        <span class="label">决策</span>
        <el-tag :type="result.allowed ? 'success' : 'danger'" size="large">
          {{ result.allowed ? "放行" : "拦截" }}
        </el-tag>
      </div>
      <el-alert class="mt" :title="result.reason" type="info" :closable="false" />
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const form = ref({
  userId: Number(localStorage.getItem("bank_user_id") || 1),
  amount: 1000,
  scene: "TRANSFER"
});
const result = ref(null);
const loading = ref(false);

const labelLevel = (lv) => {
  if (lv === "LOW") return "低风险";
  if (lv === "MEDIUM") return "中风险";
  if (lv === "HIGH") return "高风险";
  return lv || "-";
};

const levelType = (lv) => {
  if (lv === "LOW") return "success";
  if (lv === "MEDIUM") return "warning";
  if (lv === "HIGH") return "danger";
  return "info";
};

const check = async () => {
  loading.value = true;
  try {
    result.value = await gatewayPost("risk", "/intercept", {
      userId: form.value.userId,
      scene: form.value.scene,
      amount: form.value.amount
    });
    ElMessage[result.value.allowed ? "success" : "warning"](result.value.allowed ? "风控通过" : "已拦截");
  } catch {
    ElMessage.error("调用失败");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.form-max {
  max-width: 480px;
}
.row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.label {
  font-size: 13px;
  color: var(--text-muted);
  min-width: 72px;
}
.score {
  margin-left: auto;
  font-weight: 700;
}
.mt {
  margin-top: 14px;
}
</style>
