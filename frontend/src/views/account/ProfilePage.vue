<template>
  <PageCard
    eyebrow="账户服务"
    title="更新资料"
    subtitle=""
    result-title="处理结果"
    :result-rows="resultRows"
  >
    <el-form :model="form" label-width="108px" class="compact-form">
      <el-divider content-position="left">注册信息（只读反显）</el-divider>
      <el-descriptions v-if="profileFetched" :column="1" border size="default" class="desc-block">
        <el-descriptions-item label="姓名">{{ display.fullName || "—" }}</el-descriptions-item>
        <el-descriptions-item label="证件类型">{{ display.idType || "—" }}</el-descriptions-item>
        <el-descriptions-item label="证件号">{{ display.idNumber || "—" }}</el-descriptions-item>
        <el-descriptions-item label="手机号（登录账号）">{{ display.phone || "—" }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ display.address || "—" }}</el-descriptions-item>
        <el-descriptions-item label="国籍">{{ display.nationality || "—" }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ display.gender || "—" }}</el-descriptions-item>
        <el-descriptions-item label="证件有效期">{{ display.idExpiry || "—" }}</el-descriptions-item>
        <el-descriptions-item label="职业">{{ display.occupation || "—" }}</el-descriptions-item>
        <el-descriptions-item label="绑定银行卡（账户）">
          <div v-if="(display.boundCards || []).length" class="card-hint">
            <div v-for="(c, i) in display.boundCards" :key="i" class="card-line">{{ maskCard(c.cardNo) }}</div>
          </div>
          <span v-else>—</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-empty
        v-else
        :description="emptyHint"
        :image-size="72"
      />

      <el-divider content-position="left">可在此修改</el-divider>
      <el-form-item label="电话">
        <el-input v-model="form.phone" size="large" inputmode="numeric" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" size="large" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="国籍">
        <el-input v-model="form.nationality" size="large" />
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender" class="w-full" size="large" placeholder="请选择">
          <el-option label="男" value="男" />
          <el-option label="女" value="女" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="证件有效期">
        <el-date-picker
          v-model="form.idExpiry"
          type="date"
          value-format="YYYY-MM-DD"
          size="large"
          class="w-full"
        />
      </el-form-item>
      <el-form-item label="职业">
        <el-input v-model="form.occupation" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="warning" size="large" :loading="saveLoading" @click="submit">保存修改</el-button>
      </el-form-item>
    </el-form>
  </PageCard>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";
import PageCard from "@/components/PageCard.vue";

const form = ref({
  phone: "",
  address: "",
  nationality: "",
  gender: "男",
  idExpiry: "",
  occupation: ""
});

const display = ref({
  fullName: "",
  idNumber: "",
  idType: "",
  phone: "",
  address: "",
  nationality: "",
  gender: "",
  idExpiry: "",
  occupation: "",
  boundCards: []
});

const profileFetched = ref(false);
const resultRows = ref([]);
const saveLoading = ref(false);

const emptyHint = computed(() => {
  if (getUserId() == null) {
    return "请先登录后再进入本页";
  }
  return "正在加载资料…";
});

function getUserId() {
  const s = localStorage.getItem("bank_user_id");
  if (s == null || s === "") {
    return null;
  }
  const n = Number(s);
  return Number.isFinite(n) && n > 0 ? n : null;
}

function maskCard(no) {
  if (!no || no.length < 4) {
    return no || "—";
  }
  if (no.length <= 8) {
    return `****${no.slice(-4)}`;
  }
  return `**** **** **** ${no.slice(-4)}`;
}

function normalizeIdExpiry(v) {
  if (v == null || v === "") {
    return "";
  }
  if (Array.isArray(v) && v.length >= 3) {
    const [y, m, d] = v;
    return `${y}-${String(m).padStart(2, "0")}-${String(d).padStart(2, "0")}`;
  }
  const s = String(v);
  if (s.length >= 10) {
    return s.slice(0, 10);
  }
  return s;
}

function mapProfileToFormAndDisplay(data) {
  if (!data) {
    return;
  }
  const idExp = normalizeIdExpiry(data.idExpiry);
  const cards = data.boundCards || data.cards || [];
  display.value = {
    fullName: data.fullName ?? "",
    idNumber: data.idNumber ?? "",
    idType: data.idType ?? "",
    phone: data.phone ?? "",
    address: data.address ?? "",
    nationality: data.nationality ?? "",
    gender: data.gender ?? "",
    idExpiry: idExp,
    occupation: data.occupation ?? "",
    boundCards: Array.isArray(cards) ? cards : []
  };
  form.value.phone = data.phone ?? "";
  form.value.address = data.address ?? "";
  form.value.nationality = data.nationality ?? "";
  form.value.gender = data.gender && data.gender !== "" ? data.gender : "男";
  form.value.idExpiry = idExp;
  form.value.occupation = data.occupation ?? "";
}

const loadProfile = async (opts = { silent: false }) => {
  const uid = getUserId();
  if (uid == null) {
    profileFetched.value = false;
    if (!opts.silent) {
      ElMessage.warning("请先登录");
    }
    return;
  }
  if (!opts.silent) {
    resultRows.value = [];
  }
  try {
    const data = await gatewayPost("account", "/profile", { userId: uid });
    mapProfileToFormAndDisplay(data);
    profileFetched.value = true;
    if (!opts.silent) {
      resultRows.value = [{ label: "提示", value: "已加载并反显资料" }];
    }
  } catch (e) {
    profileFetched.value = false;
    if (!opts.silent) {
      ElMessage.error(e?.message || "加载失败，请检查账户服务与登录状态");
    }
  }
};

const submit = async () => {
  const uid = getUserId();
  if (uid == null) {
    ElMessage.warning("请先登录");
    return;
  }
  if (!form.value.idExpiry) {
    ElMessage.warning("请填写证件有效期");
    return;
  }
  resultRows.value = [];
  saveLoading.value = true;
  try {
    const data = await gatewayPost("account", "/updateProfile", {
      userId: uid,
      phone: form.value.phone,
      address: form.value.address,
      nationality: form.value.nationality,
      gender: form.value.gender,
      idExpiry: form.value.idExpiry,
      occupation: form.value.occupation
    });
    resultRows.value = [{ label: "提示", value: data.message || "已提交" }];
    ElMessage.success(data.message || "已提交");
    await loadProfile({ silent: true });
  } catch (e) {
    ElMessage.error(e?.message || "更新失败，请检查网关与账户服务");
  } finally {
    saveLoading.value = false;
  }
};

onMounted(() => {
  loadProfile({ silent: true });
});
</script>

<style scoped>
.compact-form {
  max-width: 560px;
}
.w-full {
  width: 100%;
}
.desc-block {
  margin-bottom: 8px;
}
.card-hint {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.card-line {
  font-family: ui-monospace, Menlo, Consolas, monospace;
  font-size: 13px;
}
</style>
