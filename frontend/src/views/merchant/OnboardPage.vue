<template>
  <div class="svc-page">
    <header class="svc-hero">
      <p class="svc-eyebrow">商户服务</p>
      <h1 class="svc-title">商户接入</h1>
    </header>

    <div class="svc-panel">
      <el-form :model="form" label-width="100px" class="form-max">
        <el-form-item label="商户名称">
          <el-input v-model="form.merchantName" placeholder="例如：星河便利店" size="large" />
        </el-form-item>
        <el-form-item label="经营类目">
          <el-select v-model="form.category" size="large" style="width: 100%">
            <el-option label="零售百货" value="零售百货" />
            <el-option label="餐饮美食" value="餐饮美食" />
            <el-option label="生活服务" value="生活服务" />
            <el-option label="企业 SaaS" value="企业 SaaS" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" size="large" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="submit">提交接入</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="resp" class="svc-panel">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="内部主键">{{ resp.merchantId }}</el-descriptions-item>
        <el-descriptions-item label="业务商户号">{{ resp.merchantCode }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="success">{{ resp.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="名称">{{ resp.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="类目">{{ resp.category }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ resp.contact || "—" }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ resp.phone || "—" }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const form = ref({
  merchantName: "星河便利店",
  category: "零售百货",
  contact: "李雷",
  phone: "13800000000"
});
const resp = ref(null);
const loading = ref(false);

const submit = async () => {
  if (!form.value.merchantName) {
    ElMessage.warning("请填写商户名称");
    return;
  }
  loading.value = true;
  try {
    resp.value = await gatewayPost("merchant", "/onboard", form.value);
    ElMessage.success("接入成功");
  } catch {
    ElMessage.error("提交失败");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.form-max {
  max-width: 520px;
}
</style>
