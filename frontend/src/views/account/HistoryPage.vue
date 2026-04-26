<template>
  <PageCard
    eyebrow="账户服务"
    title="查询流水"
    subtitle=""
    result-title="查询结果"
    :result-rows="summaryRows"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <CardAuthFields v-model:cardNo="form.cardNo" v-model:pin="form.pin" />
      <el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">查询</el-button>
      </el-form-item>
    </el-form>

    <template #result>
      <p class="subsection-title">交易明细</p>
      <el-empty v-if="!records.length" description="暂无流水记录" :image-size="72" />
      <el-table v-else :data="records" border stripe size="default" class="history-table">
        <el-table-column prop="createdAt" label="时间" min-width="160" :formatter="fmtTime" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="amount" label="金额" width="120" :formatter="fmtAmount" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="fromUserId" label="转出客户" width="100" />
        <el-table-column prop="toUserId" label="转入客户" width="100" />
        <el-table-column prop="fromAccountId" label="转出账户" width="100" />
        <el-table-column prop="toAccountId" label="转入账户" width="100" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>
    </template>
  </PageCard>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";
import CardAuthFields from "@/components/CardAuthFields.vue";

const form = ref({
  cardNo: "",
  pin: ""
});
const summaryRows = ref([]);
const records = ref([]);
const loading = ref(false);

const fmtAmount = (_row, _col, cellValue) => {
  const x = Number(cellValue);
  if (Number.isNaN(x)) return "—";
  return `¥ ${x.toLocaleString("zh-CN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
};

const fmtTime = (_row, _col, cellValue) => {
  if (!cellValue) return "—";
  const d = new Date(cellValue);
  if (Number.isNaN(d.getTime())) return String(cellValue);
  return d.toLocaleString("zh-CN", { hour12: false });
};

const submit = async () => {
  summaryRows.value = [];
  records.value = [];
  loading.value = true;
  try {
    const data = await gatewayPost("account", "/queryHistory", form.value);
    const list = data.records || [];
    summaryRows.value = [
      { label: "卡号", value: data.cardNo },
      { label: "客户编号", value: data.userId != null ? String(data.userId) : "—" },
      { label: "流水笔数", value: `${list.length} 笔` }
    ];
    records.value = list;
    ElMessage.success("查询成功");
  } catch {
    ElMessage.error("查询失败，请检查网关与账户服务");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.compact-form {
  max-width: 420px;
}
.subsection-title {
  margin: 0 0 12px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}
.history-table {
  width: 100%;
}
</style>
