<template>
  <div class="auth-page">
    <div class="mask" />
    <el-card class="auth-card">
      <template #header>
        <div class="head">
          <div>
            <h2>Bank Digital Console</h2>
            <p>请登录后使用控制台；新用户可先注册。</p>
          </div>
          <el-tag type="primary" effect="dark" round>Gateway :8080</el-tag>
        </div>
      </template>

      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-width="72px" @submit.prevent>
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" autocomplete="username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" show-password autocomplete="current-password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="full" :loading="loading" @click="login">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-width="72px">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" autocomplete="username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" type="password" show-password autocomplete="new-password" />
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="registerForm.fullName" />
            </el-form-item>
            <el-form-item>
              <el-button type="success" class="full" :loading="loading" @click="register">注册</el-button>
            </el-form-item>
          </el-form>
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

const loginForm = ref({ username: "alice", password: "123456" });
const registerForm = ref({ username: "tom", password: "123456", fullName: "Tom" });

const afterLogin = (data) => {
  localStorage.setItem("bank_logged_in", "1");
  localStorage.setItem("bank_username", data?.username || loginForm.value.username);
  localStorage.setItem("bank_user_id", String(data?.userId || 1));
  const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "";
  router.replace(redirect && redirect.startsWith("/") ? redirect : "/home");
};

const login = async () => {
  loading.value = true;
  try {
    const data = await gatewayPost("auth", "/login", loginForm.value);
    ElMessage.success("登录成功");
    afterLogin(data);
  } catch {
    ElMessage.error("登录失败，请确认 Gateway 与 auth-service 已启动");
  } finally {
    loading.value = false;
  }
};

const register = async () => {
  loading.value = true;
  try {
    await gatewayPost("auth", "/register", registerForm.value);
    ElMessage.success("注册成功，请登录");
    tab.value = "login";
  } catch {
    ElMessage.error("注册失败");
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
  width: 460px;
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
</style>
