<template>
  <div class="svc-page svc-page--wide">
    <header class="svc-hero">
      <p class="svc-eyebrow">风控服务</p>
      <h1 class="svc-title">风控规则</h1>
      <p class="svc-lead">
        管理员可启停规则，并调整 <strong>R1 单笔拦截上限</strong>、<strong>R3 大额关注阈值</strong>（元）；其它规则为演示说明项。
      </p>
    </header>

    <div class="svc-panel">
      <el-button type="primary" :loading="loading" @click="loadRules">刷新规则</el-button>
    </div>

    <div class="svc-panel">
      <el-table :data="rules" stripe border style="width: 100%">
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="name" label="规则名称" min-width="160" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="threshold" label="阈值 / 说明" min-width="220" />
        <el-table-column label="启用" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.enabled" @change="(v) => toggle(row, v)" />
          </template>
        </el-table-column>
        <el-table-column v-if="hasUpdatableAmount" label="调整金额(元)" width="200">
          <template #default="{ row }">
            <template v-if="row.id === 'R1' || row.id === 'R3'">
              <el-input v-model="amountDraft[row.id]" size="small" placeholder="数字" />
              <el-button type="primary" link size="small" class="mtb" @click="saveAmount(row.id)">保存</el-button>
            </template>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { ElMessage } from "element-plus";
import { riskAdminPost } from "@/api/riskApi";

const rules = ref([]);
const loading = ref(false);
const amountDraft = ref({ R1: "", R3: "" });

const hasUpdatableAmount = computed(() => rules.value.some((r) => r.id === "R1" || r.id === "R3"));

function parseAmountFromThreshold(th) {
  const m = String(th).match(/[\d.]+/);
  return m ? m[0] : "";
}

function syncDrafts() {
  for (const r of rules.value) {
    if (r.id === "R1" || r.id === "R3") {
      amountDraft.value[r.id] = parseAmountFromThreshold(r.threshold);
    }
  }
}

const loadRules = async () => {
  loading.value = true;
  try {
    const data = await riskAdminPost("/ruleList", {});
    rules.value = data.rules || [];
    syncDrafts();
    ElMessage.success("已刷新");
  } catch {
    ElMessage.error("加载失败，请确认已使用管理员账号登录且 risk-service 已配置 bank.admin-phones");
  } finally {
    loading.value = false;
  }
};

const toggle = async (row, enabled) => {
  try {
    const data = await riskAdminPost("/toggleRule", { ruleId: row.id, enabled });
    rules.value = data.rules || [];
    syncDrafts();
    ElMessage.success(data.message || "已更新");
  } catch {
    ElMessage.error("更新失败");
    await loadRules();
  }
};

const saveAmount = async (ruleId) => {
  const amount = String(amountDraft.value[ruleId] ?? "").trim();
  if (!amount) {
    ElMessage.warning("请输入金额");
    return;
  }
  try {
    const data = await riskAdminPost("/updateRuleThreshold", { ruleId, amount });
    rules.value = data.rules || [];
    syncDrafts();
    ElMessage.success(data.message || "已保存");
  } catch (e) {
    ElMessage.error(e?.message || "保存失败");
  }
};

onMounted(() => loadRules());
</script>

<style scoped>
.svc-lead {
  margin: 8px 0 0;
  font-size: 14px;
  color: var(--text-muted, #64748b);
  max-width: 720px;
  line-height: 1.55;
}
.mtb {
  margin-top: 6px;
  display: block;
}
.muted {
  color: var(--text-muted);
}
</style>
