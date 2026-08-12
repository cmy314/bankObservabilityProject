<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">风控服务</p>
      <h1 class="svc-title">黑名单</h1>
      <p class="svc-lead">
        加入/移出黑名单时，需同时校验 <strong>卡号</strong> 与 <strong>证件号</strong> 为同一客户；列表仅管理员可见。
      </p>
    </header>

    <el-row :gutter="16">
      <el-col :xs="24" :md="10">
        <div class="svc-panel">
          <h3 class="block-title">维护名单</h3>
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="卡号">
              <el-input v-model="cardNo" inputmode="numeric" autocomplete="off" placeholder="客户银行卡号" />
            </el-form-item>
            <el-form-item label="证件号">
              <el-input v-model="idNumber" autocomplete="off" placeholder="与注册/开户时一致" />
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
          <h3 class="block-title">当前名单</h3>
          <el-table :data="rows" stripe border>
            <el-table-column prop="userId" label="用户 ID" width="120" />
            <el-table-column prop="idNumber" label="证件号" min-width="200" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button text type="primary" @click="prefillRemove(row)">填证件号</el-button>
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!rows.length" class="empty">暂无黑名单用户。</p>
          <p class="hint">「填证件号」仅预填证件号，移出时仍需填写正确卡号。</p>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { riskAdminPost } from "@/api/riskApi";

const cardNo = ref("");
const idNumber = ref("");
const rows = ref([]);

const refresh = async () => {
  try {
    const data = await riskAdminPost("/blacklist", { action: "LIST" });
    rows.value = data.users || [];
    ElMessage.success(data.message || "已刷新");
  } catch (e) {
    ElMessage.error(e?.message || "加载失败");
  }
};

const add = async () => {
  try {
    const data = await riskAdminPost("/blacklist", {
      action: "ADD",
      cardNo: cardNo.value,
      idNumber: idNumber.value
    });
    rows.value = data.users || [];
    ElMessage.success(data.message || "已加入");
  } catch (e) {
    ElMessage.error(e?.message || "操作失败");
  }
};

const remove = async () => {
  try {
    const data = await riskAdminPost("/blacklist", {
      action: "REMOVE",
      cardNo: cardNo.value,
      idNumber: idNumber.value
    });
    rows.value = data.users || [];
    ElMessage.success(data.message || "已移除");
  } catch (e) {
    ElMessage.error(e?.message || "操作失败");
  }
};

const prefillRemove = (row) => {
  idNumber.value = row.idNumber || "";
  ElMessage.info("已填入证件号，请补全卡号后点击「移出黑名单」");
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
.svc-lead {
  margin: 8px 0 0;
  font-size: 14px;
  color: var(--text-muted, #64748b);
  max-width: 720px;
  line-height: 1.55;
}
.hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--text-muted);
}
</style>
