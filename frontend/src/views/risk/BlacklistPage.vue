<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">风控服务</p>
      <h1 class="svc-title">黑名单</h1>
      <p class="svc-lead">POST /blacklist，action 为 LIST / ADD / REMOVE；演示数据保存在 risk-service 内存。</p>
    </header>

    <el-row :gutter="16">
      <el-col :xs="24" :md="10">
        <div class="svc-panel">
          <h3 class="block-title">维护名单</h3>
          <el-form label-position="top">
            <el-form-item label="用户 ID（数字）">
              <el-input-number v-model="uid" :min="1" size="large" style="width: 100%" />
            </el-form-item>
            <el-space wrap>
              <el-button type="danger" @click="add">加入黑名单</el-button>
              <el-button @click="remove">移出黑名单</el-button>
              <el-button type="primary" plain @click="refresh">刷新列表</el-button>
            </el-space>
          </el-form>
        </div>
      </el-col>
      <el-col :xs="24" :md="14">
        <div class="svc-panel">
          <h3 class="block-title">当前用户 ID</h3>
          <el-table :data="rows" stripe border>
            <el-table-column prop="userId" label="用户 ID" width="120" />
            <el-table-column label="说明">
              <template #default>命中后交易拦截接口将直接拒绝</template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button text type="primary" @click="uid = row.userId; remove()">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!rows.length" class="empty">暂无黑名单用户，可通过左侧添加。</p>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const uid = ref(9999);
const ids = ref([]);

const rows = computed(() => ids.value.map((userId) => ({ userId })));

const refresh = async () => {
  try {
    const data = await gatewayPost("risk", "/blacklist", { action: "LIST" });
    ids.value = data.userIds || [];
    ElMessage.success(data.message || "已刷新");
  } catch {
    ElMessage.error("加载失败");
  }
};

const add = async () => {
  try {
    const data = await gatewayPost("risk", "/blacklist", { action: "ADD", userId: uid.value });
    ids.value = data.userIds || [];
    ElMessage.success(data.message || "已加入");
  } catch {
    ElMessage.error("操作失败");
  }
};

const remove = async () => {
  try {
    const data = await gatewayPost("risk", "/blacklist", { action: "REMOVE", userId: uid.value });
    ids.value = data.userIds || [];
    ElMessage.success(data.message || "已移除");
  } catch {
    ElMessage.error("操作失败");
  }
};

onMounted(() => refresh());
</script>

<style scoped>
.block-title {
  margin: 0 0 14px;
  font-size: 15px;
  font-weight: 700;
}
.empty {
  margin: 12px 0 0;
  font-size: 13px;
  color: var(--text-muted);
}
</style>
