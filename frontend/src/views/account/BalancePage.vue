<template>
  <PageCard
    eyebrow="账户服务"
    title="查询余额"
    result-title="查询结果"
    :result-rows="resultRows"
  >
    <el-form :model="form" label-width="88px" class="compact-form">
      <CardAuthFields v-model:cardNo="form.cardNo" v-model:pin="form.pin" />
      <el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">查询</el-button>
      </el-form-item>
    </el-form>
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
const resultRows = ref([]);
const loading = ref(false);

const fmtMoney = (n) => {
  const x = Number(n);
  if (Number.isNaN(x)) return "—";
  return x.toLocaleString("zh-CN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
};

const submit = async () => {
  resultRows.value = [];
  loading.value = true;
  try {
    const data = await gatewayPost("account", "/queryBalance", form.value);
    resultRows.value = [
      { label: "卡号", value: data.cardNo },
      { label: "客户号", value: data.bizUserId != null ? String(data.bizUserId) : "—" },
      { label: "当前余额", value: `¥ ${fmtMoney(data.balance)}` }
    ];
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
</style>
