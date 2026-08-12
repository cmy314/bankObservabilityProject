<template>
  <PageCard
    eyebrow="交易服务"
    title="充值"
    subtitle="预付卡可填他行卡号（不必在本行开户）。收款卡必须从下拉选择「本人已开户」的卡，勿与预付卡混淆。"
    result-title="充值结果"
    :result-rows="resultRows"
  >
    <p v-if="userHint" class="hint">{{ userHint }}</p>
    <el-form :model="form" label-width="104px" class="compact-form">
      <el-form-item label="预付卡号">
        <el-input
          v-model="form.prepaidCardNo"
          size="large"
          placeholder="可为他行卡，仅做记录，不要求在本行开户"
          inputmode="numeric"
        />
      </el-form-item>
      <el-form-item label="收款账户">
        <el-select
          v-model="form.toCardNo"
          class="w-full"
          size="large"
          filterable
          clearable
          placeholder="请选择本人名下银行卡"
          :loading="cardsLoading"
          @visible-change="onCardsVisible"
        >
          <el-option v-for="o in cardOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="金额">
        <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="10" size="large" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">提交充值</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost, getBizUserId } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({
  prepaidCardNo: "",
  toCardNo: "",
  amount: 100,
  remark: "充值"
});
const resultRows = ref([]);
const loading = ref(false);
const cardsLoading = ref(false);
const cardOptions = ref([]);

const userHint = computed(() => {
  return getBizUserId() == null ? "请先登录系统（需要有效的 10 位客户号）" : "";
});

function maskCard(no) {
  if (!no || no.length < 4) {
    return no || "—";
  }
  if (no.length <= 8) {
    return `****${no.slice(-4)}`;
  }
  return `**** **** **** ${no.slice(-4)}`;
}

async function loadCards() {
  const bizUserId = getBizUserId();
  if (bizUserId == null) {
    cardOptions.value = [];
    form.value.toCardNo = "";
    ElMessage.warning("请先登录");
    return;
  }
  cardsLoading.value = true;
  try {
    const data = await gatewayPost("account", "/cardsByUserId", { bizUserId });
    const list = data.cards || [];
    cardOptions.value = list.map((c) => ({
      value: String(c.cardNo ?? ""),
      label: maskCard(String(c.cardNo ?? ""))
    }));
    if (!cardOptions.value.length) {
      ElMessage.info("当前用户暂无银行卡，请先在「开户」办理");
      form.value.toCardNo = "";
    } else {
      const has = cardOptions.value.some((o) => o.value === form.value.toCardNo);
      if (!has) {
        form.value.toCardNo = cardOptions.value[0].value;
      }
    }
  } catch (e) {
    ElMessage.error(e?.message || "加载卡列表失败");
    cardOptions.value = [];
  } finally {
    cardsLoading.value = false;
  }
}

function onCardsVisible(open) {
  if (open) {
    loadCards();
  }
}

onMounted(() => {
  loadCards();
});

const submit = async () => {
  const bizUserId = getBizUserId();
  if (bizUserId == null) {
    ElMessage.error("请先登录");
    return;
  }
  const rawTo = form.value.toCardNo;
  const toCardNo =
    rawTo != null && rawTo !== ""
      ? String(rawTo).replace(/\D/g, "")
      : "";
  if (!toCardNo) {
    ElMessage.warning("请选择收款银行卡");
    return;
  }
  const prepaidCardNo = String(form.value.prepaidCardNo ?? "").replace(/\D/g, "");
  if (!prepaidCardNo) {
    ElMessage.warning("请填写预付卡号");
    return;
  }
  resultRows.value = [];
  loading.value = true;
  try {
    const data = await gatewayPost("transaction", "/recharge", {
      prepaidCardNo,
      bizUserId,
      toCardNo,
      amount: form.value.amount,
      remark: form.value.remark
    });
    resultRows.value = [
      { label: "处理说明", value: data.message || "—" },
      { label: "交易单号", value: data.transactionId != null ? String(data.transactionId) : "—" }
    ];
    ElMessage.success("提交成功");
  } catch (e) {
    ElMessage.error(e?.message || "充值失败，请检查输入或服务状态");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.compact-form {
  max-width: 480px;
}
.w-full {
  width: 100%;
}
.hint {
  margin: 0 0 12px;
  font-size: 12px;
  color: #64748b;
}
</style>
