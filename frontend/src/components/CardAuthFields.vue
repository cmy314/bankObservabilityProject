<template>
  <div class="card-auth-fields">
    <p v-if="hint" class="hint">{{ hint }}</p>
    <el-form-item :label="cardLabel">
      <el-select
        v-model="cardNo"
        class="w-full"
        size="large"
        filterable
        clearable
        placeholder=""
        :disabled="disabled"
        :loading="queryLoading"
        @visible-change="onSelectVisible"
      >
        <el-option v-for="o in options" :key="o.value" :label="o.label" :value="o.value" />
      </el-select>
    </el-form-item>
    <el-form-item :label="pinLabel">
      <el-input
        v-model="pin"
        size="large"
        type="password"
        show-password
        :autocomplete="autocomplete"
        :name="pinInputName"
        data-lpignore="true"
        placeholder="请输入卡密码"
        :disabled="disabled"
      />
    </el-form-item>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost, getBizUserId } from "@/api";

const props = defineProps({
  cardLabel: { type: String, default: "卡号" },
  pinLabel: { type: String, default: "卡密码" },
  /** 为 true 时不请求、不选卡 */
  disabled: { type: Boolean, default: false }
});

const cardNo = defineModel("cardNo", { required: true });
const pin = defineModel("pin", { required: true });

const options = ref([]);
const queryLoading = ref(false);
const pinInputName = `card-pin-${Math.random().toString(36).slice(2, 10)}`;
const autocomplete = "off";

const hint = computed(() => {
  if (props.disabled) {
    return "";
  }
  const id = getBizUserId();
  if (id == null) {
    return "请先登录系统后再使用（需要有效的 10 位客户号 bank_user_id）";
  }
  return "";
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

/**
 * 将某卡号补进下拉并选中（如黑名单行内「移除」等场景）
 * @param {string} c
 */
function setCard(c) {
  if (!c || !String(c).trim()) {
    return;
  }
  const v = String(c).trim();
  if (!options.value.some((o) => o.value === v)) {
    options.value = [...options.value, { value: v, label: maskCard(v) }];
  }
  cardNo.value = v;
}

async function loadCards() {
  if (props.disabled) {
    return;
  }
  const bizUserId = getBizUserId();
  if (bizUserId == null) {
    options.value = [];
    cardNo.value = "";
    ElMessage.warning("请先登录");
    return;
  }
  queryLoading.value = true;
  try {
    const data = await gatewayPost("account", "/cardsByUserId", { bizUserId });
    const list = data.cards || [];
    options.value = list.map((c) => ({ value: c.cardNo, label: maskCard(c.cardNo) }));
    if (!options.value.length) {
      ElMessage.info("当前用户尚未绑定卡号，请先在「注册/资料」中完成绑卡");
      cardNo.value = "";
    } else {
      const has = options.value.some((o) => o.value === cardNo.value);
      if (!has) {
        cardNo.value = options.value[0].value;
      }
    }
  } catch (e) {
    ElMessage.error(e?.message || "加载卡号失败，请检查账户服务与登录状态");
    options.value = [];
  } finally {
    queryLoading.value = false;
  }
}

/**
 * 下拉框展开时自动刷新
 * @param {boolean} open
 */
function onSelectVisible(open) {
  if (open) {
    loadCards();
  }
}

onMounted(() => {
  pin.value = "";
});

defineExpose({ loadCards, setCard });
</script>

<style scoped>
.w-full {
  width: 100%;
}
.hint {
  margin: 0 0 8px;
  font-size: 12px;
  color: #64748b;
}
</style>
