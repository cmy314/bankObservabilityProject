<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">风控服务</p>
      <h1 class="svc-title">风控规则</h1>
      <p class="svc-lead">POST /ruleList 拉取规则；切换开关调用 /toggleRule，状态保存在 risk-service 内存中。</p>
    </header>

    <div class="svc-panel">
      <el-button type="primary" :loading="loading" @click="loadRules">刷新规则</el-button>
    </div>

    <div class="svc-panel">
      <el-table :data="rules" stripe border style="width: 100%">
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="name" label="规则名称" min-width="160" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="threshold" label="阈值 / 说明" min-width="180" />
        <el-table-column label="启用" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.enabled" @change="(v) => toggle(row, v)" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const rules = ref([]);
const loading = ref(false);

const loadRules = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("risk", "/ruleList", {});
    rules.value = data.rules || [];
    ElMessage.success("已刷新");
  } catch {
    ElMessage.error("加载失败");
  } finally {
    loading.value = false;
  }
};

const toggle = async (row, enabled) => {
  try {
    const data = await gatewayPost("risk", "/toggleRule", { ruleId: row.id, enabled });
    rules.value = data.rules || [];
    ElMessage.success(data.message || "已更新");
  } catch {
    ElMessage.error("更新失败");
    await loadRules();
  }
};

onMounted(() => loadRules());
</script>
