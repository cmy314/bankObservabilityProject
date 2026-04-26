<template>
  <div class="auth-page">
    <div class="mask" />
    <el-card class="auth-card">
      <template #header>
        <div class="head">
          <div>
            <h2>Bank Digital Console</h2>
            <p>请使用手机号 + 密码登录；新用户请先完成注册并绑定银行卡。</p>
          </div>
          <el-tag type="primary" effect="dark" round>Gateway :8080</el-tag>
        </div>
      </template>

      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-width="100px" @submit.prevent>
            <el-form-item label="手机号">
              <el-input v-model="loginForm.phone" inputmode="numeric" autocomplete="username" />
            </el-form-item>
            <el-form-item label="登录密码">
              <el-input v-model="loginForm.password" type="password" show-password autocomplete="current-password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="full" :loading="loading" @click="login">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-scrollbar max-height="420px">
            <el-form :model="registerForm" label-width="100px" class="reg-form" @submit.prevent>
              <el-form-item label="用户ID">
                <el-input v-model="registerForm.bizUserId" placeholder="业务用户编号，唯一" />
              </el-form-item>
              <el-form-item label="姓名">
                <el-input v-model="registerForm.fullName" />
              </el-form-item>
              <el-form-item label="证件类型">
                <el-select v-model="registerForm.idType" class="wide">
                  <el-option label="居民身份证" value="身份证" />
                  <el-option label="护照" value="护照" />
                  <el-option label="港澳通行证" value="港澳通行证" />
                </el-select>
              </el-form-item>
              <el-form-item label="证件号">
                <el-input v-model="registerForm.idNumber" />
              </el-form-item>
              <el-form-item label="电话">
                <el-input v-model="registerForm.phone" inputmode="numeric" />
              </el-form-item>
              <el-form-item label="地址">
                <el-input v-model="registerForm.address" type="textarea" :rows="2" />
              </el-form-item>
              <el-form-item label="国籍">
                <el-input v-model="registerForm.nationality" />
              </el-form-item>
              <el-form-item label="性别">
                <el-select v-model="registerForm.gender" class="wide" placeholder="请选择">
                  <el-option label="男" value="男" />
                  <el-option label="女" value="女" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
              <el-form-item label="证件有效期">
                <el-date-picker
                  v-model="registerForm.idExpiry"
                  type="date"
                  value-format="YYYY-MM-DD"
                  class="wide"
                />
              </el-form-item>
              <el-form-item label="职业">
                <el-input v-model="registerForm.occupation" />
              </el-form-item>
              <el-form-item label="登录密码">
                <el-input v-model="registerForm.password" type="password" show-password autocomplete="new-password" />
              </el-form-item>
              <el-form-item label="绑定卡号">
                <el-input v-model="registerForm.cardNo" inputmode="numeric" />
              </el-form-item>
              <el-form-item label="卡密">
                <el-input
                  v-model="registerForm.cardPin"
                  type="password"
                  show-password
                  autocomplete="off"
                  :name="`reg-cardpin-${regPinName}`"
                  data-lpignore="true"
                  placeholder="不自动填充，请手输"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="success" class="full" :loading="loading" @click="register">注册</el-button>
              </el-form-item>
            </el-form>
          </el-scrollbar>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { gatewayPost } from "@/api";

const route = useRoute();
const router = useRouter();
const tab = ref("login");
const loading = ref(false);

const loginForm = ref({ phone: "13800000001", password: "123456" });
const regPinName = Math.random().toString(36).slice(2, 10);

const registerForm = ref({
  bizUserId: "",
  fullName: "",
  idType: "身份证",
  idNumber: "",
  phone: "",
  address: "",
  nationality: "中国",
  gender: "男",
  idExpiry: "",
  occupation: "",
  password: "",
  cardNo: "",
  cardPin: ""
});

const afterLogin = (data) => {
  localStorage.setItem("bank_logged_in", "1");
  localStorage.setItem("bank_username", data?.username || loginForm.value.phone);
  localStorage.setItem("bank_user_id", String(data?.userId || 1));
  const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "";
  router.replace(redirect && redirect.startsWith("/") ? redirect : "/home");
};

const login = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("auth", "/login", {
      phone: loginForm.value.phone,
      password: loginForm.value.password
    });
    ElMessage.success(data?.message || "登录成功");
    afterLogin(data);
  } catch (e) {
    ElMessage.error(e?.message || "登录失败，请检查 Gateway 与 auth-service");
  } finally {
    loading.value = false;
  }
};

const register = async () => {
  if (!registerForm.value.idExpiry) {
    ElMessage.warning("请选择证件有效期");
    return;
  }
  loading.value = true;
  try {
    const data = await gatewayPost("auth", "/register", { ...registerForm.value });
    ElMessage.success(data?.message || "注册成功，请登录");
    tab.value = "login";
    loginForm.value.phone = registerForm.value.phone;
  } catch (e) {
    ElMessage.error(e?.message || "注册失败，请检查 Gateway 与 auth-service");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: linear-gradient(130deg, #0f172a 0%, #2563eb 45%, #22c55e 100%);
}
.mask {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.2), transparent 30%);
}
.auth-card {
  width: 500px;
  max-width: calc(100vw - 32px);
  border-radius: 16px;
  z-index: 1;
}
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}
.head h2 {
  margin: 0;
  font-size: 20px;
}
.head p {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 13px;
}
.full {
  width: 100%;
}
.reg-form {
  padding-right: 8px;
}
.wide {
  width: 100%;
}
</style>
