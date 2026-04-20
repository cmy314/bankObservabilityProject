<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">报表服务</p>
      <h1 class="svc-title">监管报表</h1>
      <p class="svc-lead">POST /regulatoryReport，返回报送任务清单（演示数据）。</p>
    </header>

    <div class="svc-panel">
      <el-button type="primary" :loading="loading" @click="loadReports">刷新</el-button>
    </div>

    <div class="svc-panel">
      <el-table :data="reports" stripe border style="width: 100%">
        <el-table-column prop="id" label="报表编号" min-width="160" />
        <el-table-column prop="type" label="类型" width="160">
          <template #default="{ row }">
            <el-tag size="small">{{ typeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="period" label="周期" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已报送' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="报送时间" min-width="140" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const reports = ref([]);
const loading = ref(false);

const typeLabel = (t) => {
  const m = {
    AML: "反洗钱",
    LARGE_TRANSACTION: "大额交易",
    SUSPICIOUS_TRANSACTION: "可疑交易"
  };
  return m[t] || t;
};

const loadReports = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("report", "/regulatoryReport", {});
    reports.value = data.reports || [];
    ElMessage.success("已加载");
  } catch {
    ElMessage.error("加载失败");
  } finally {
    loading.value = false;
  }
};

onMounted(() => loadReports());
</script>
