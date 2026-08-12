<template>
  <div class="db-page">
    <el-card v-if="!authed" class="login-card">
      <h2>库表管理</h2>
      <p class="muted">需使用在服务端配置的专用账号登录（与网银登录独立）</p>
      <el-form label-width="80px" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="loginForm.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loginLoading" @click="doLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <template v-else>
      <el-page-header @back="goBack" class="ph">
        <template #content>
          <span class="ph-title">库表数据（分页）</span>
        </template>
        <template #extra>
          <el-button @click="logout">退出数据管理</el-button>
        </template>
      </el-page-header>

      <el-card class="mt">
        <el-form inline @submit.prevent>
          <el-form-item label="表">
            <el-select v-model="table" style="min-width: 200px" @change="onTableChange">
              <el-option v-for="t in tables" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="每页条数">
            <el-input-number v-model="pageSize" :min="5" :max="200" @change="sizeChange" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="refreshFirst">刷新</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card v-if="table" class="mt">
        <el-table :data="rows" border stripe v-loading="loading" style="width: 100%" max-height="480">
          <el-table-column
            v-for="c in displayColumnNames"
            :key="c"
            :prop="c"
            :label="c"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column fixed="right" label="操作" width="200">
            <template #default="{ row }">
              <el-button type="primary" text size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" text size="small" @click="confirmDelete(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #append>
            <div class="append-add">
              <el-button v-if="!insertOpen" type="success" plain @click="startInsert">
                <span class="plus">+</span>
                新增一行
              </el-button>
            </div>
          </template>
        </el-table>
        <div class="pager">
          <el-pagination
            background
            layout="total, prev, pager, next, sizes, jumper"
            :total="total"
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100, 200]"
            @current-change="loadData"
            @size-change="sizeChange"
          />
        </div>
      </el-card>

      <el-card v-if="table && insertOpen" class="mt">
        <div class="h4-row">
          <h4 class="h4">新增行</h4>
          <el-button text type="info" @click="cancelInsert">取消</el-button>
        </div>
        <el-form label-width="120px" class="row-form">
          <el-form-item v-for="col in insertFields" :key="col.name" :label="col.name">
            <el-date-picker
              v-if="isDateCol(col)"
              v-model="insertForm[col.name]"
              :type="datePickerType(col)"
              :value-format="dateValueFormat(col)"
              style="width: 100%"
            />
            <el-input-number
              v-else-if="isNumericCol(col)"
              v-model="insertForm[col.name]"
              :controls="false"
              style="width: 100%"
            />
            <el-input
              v-else-if="isPasswordCol(col.name)"
              v-model="insertForm[col.name]"
              type="password"
              show-password
              autocomplete="off"
            />
            <el-input v-else v-model="insertForm[col.name]" autocomplete="off" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="doInsertFromForm">保存</el-button>
            <el-button @click="cancelInsert">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </template>

    <el-dialog v-model="editOpen" title="编辑行" width="640px" destroy-on-close @closed="editForm = {}">
      <el-form v-if="editOpen" label-width="120px" class="row-form">
        <el-form-item v-for="col in tableColumns" :key="col.name" :label="col.name">
          <template v-if="col.primaryKey && col.autoIncrement">
            <el-input v-model="editForm[col.name]" disabled />
          </template>
          <el-date-picker
            v-else-if="isDateCol(col)"
            v-model="editForm[col.name]"
            :type="datePickerType(col)"
            :value-format="dateValueFormat(col)"
            style="width: 100%"
          />
          <el-input-number
            v-else-if="isNumericCol(col)"
            v-model="editForm[col.name]"
            :controls="false"
            style="width: 100%"
          />
          <el-input
            v-else-if="isPasswordCol(col.name)"
            v-model="editForm[col.name]"
            type="password"
            show-password
            autocomplete="off"
          />
          <el-input v-else v-model="editForm[col.name]" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editOpen = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="doUpdateFromForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { dbAdminCall, getDbAdminToken, setDbAdminToken } from "@/api/dbAdmin.js";

const router = useRouter();

const authed = ref(!!getDbAdminToken());
const loginForm = ref({ username: "data_admin", password: "DataAdmin!2026" });
const loginLoading = ref(false);

const tables = ref([]);
const table = ref("");
const rows = ref([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(20);
const loading = ref(false);
const saving = ref(false);
const editOpen = ref(false);
const editId = ref(null);
const editForm = ref({});

const tableColumns = ref([]);
const insertOpen = ref(false);
const insertForm = ref({});

const displayColumnNames = computed(() => {
  if (tableColumns.value.length) {
    return tableColumns.value.map((c) => c.name);
  }
  if (!rows.value.length) {
    return [];
  }
  return Object.keys(rows.value[0]);
});

const insertFields = computed(() =>
  tableColumns.value.filter((c) => !(c.autoIncrement && c.primaryKey))
);

function isDateCol(col) {
  const t = (col.dataType || "").toLowerCase();
  return t.includes("date") || t === "time" || t === "timestamp" || t === "datetime";
}

function datePickerType(col) {
  const t = (col.dataType || "").toLowerCase();
  return t === "date" ? "date" : "datetime";
}

function dateValueFormat(col) {
  const t = (col.dataType || "").toLowerCase();
  return t === "date" ? "YYYY-MM-DD" : "YYYY-MM-DD HH:mm:ss";
}

function isNumericCol(col) {
  const t = (col.dataType || "").toLowerCase();
  return (
    t.includes("int") ||
    t === "decimal" ||
    t === "numeric" ||
    t === "float" ||
    t === "double" ||
    t === "bigint"
  );
}

function isPasswordCol(name) {
  return name === "password" || name === "card_pin";
}

async function doLogin() {
  loginLoading.value = true;
  try {
    const d = await dbAdminCall("/db/login", {
      username: loginForm.value.username,
      password: loginForm.value.password
    });
    if (!d || !d.token) {
      ElMessage.error(d?.message || "登录失败");
      return;
    }
    setDbAdminToken(d.token);
    authed.value = true;
    ElMessage.success(d.message || "已登录");
    await loadTables();
  } catch (e) {
    ElMessage.error(e?.message || "登录失败");
  } finally {
    loginLoading.value = false;
  }
}

function logout() {
  dbAdminCall("/db/logout", {}).catch(() => {});
  setDbAdminToken(null);
  authed.value = false;
  tables.value = [];
  table.value = "";
  rows.value = [];
  tableColumns.value = [];
  insertOpen.value = false;
}

function goBack() {
  router.push("/home");
}

async function loadColumns() {
  if (!table.value) {
    tableColumns.value = [];
    return;
  }
  try {
    const d = await dbAdminCall("/db/columns", { table: table.value });
    tableColumns.value = d.columns || [];
  } catch (e) {
    ElMessage.error(e?.message || "加载列信息失败");
    tableColumns.value = [];
  }
}

async function loadTables() {
  try {
    const d = await dbAdminCall("/db/tables", {});
    tables.value = d.tables || [];
    if (tables.value.length && !table.value) {
      table.value = tables.value[0];
    }
    if (table.value) {
      currentPage.value = 1;
      await loadColumns();
      await loadData();
    }
  } catch (e) {
    ElMessage.error(e?.message || "加载表列表失败");
  }
}

async function onTableChange() {
  insertOpen.value = false;
  insertForm.value = {};
  currentPage.value = 1;
  await loadColumns();
  await loadData();
}

function refreshFirst() {
  currentPage.value = 1;
  loadData();
}

function sizeChange() {
  currentPage.value = 1;
  loadData();
}

/** 后端 page 为 0-based */
async function loadData() {
  if (!table.value) {
    return;
  }
  const p0 = currentPage.value - 1;
  if (p0 < 0) {
    return;
  }
  loading.value = true;
  try {
    const d = await dbAdminCall("/db/page", {
      table: table.value,
      page: p0,
      size: pageSize.value
    });
    rows.value = d.content || [];
    total.value = d.totalElements != null ? Number(d.totalElements) : 0;
  } catch (e) {
    ElMessage.error(e?.message || "查询失败");
  } finally {
    loading.value = false;
  }
}

function openEdit(row) {
  const id = row.id;
  if (id == null) {
    ElMessage.warning("行缺少主键 id，无法编辑");
    return;
  }
  editId.value = Number(id);
  const next = {};
  const colByName = Object.fromEntries((tableColumns.value || []).map((c) => [c.name, c]));
  for (const k of Object.keys(row)) {
    const col = colByName[k];
    const raw = row[k];
    if (raw == null) {
      next[k] = col && isNumericCol(col) ? null : "";
      continue;
    }
    if (col && isNumericCol(col)) {
      next[k] = Number(raw);
    } else {
      next[k] = String(raw);
    }
  }
  editForm.value = next;
  editOpen.value = true;
}

function coerceValue(col, raw) {
  if (raw === "" || raw === undefined || raw === null) {
    return null;
  }
  if (isNumericCol(col)) {
    const n = Number(raw);
    return Number.isFinite(n) ? n : raw;
  }
  return raw;
}

function buildPayloadFromForm(form, cols, { forInsert }) {
  const row = {};
  for (const col of cols) {
    if (forInsert && col.autoIncrement && col.primaryKey) {
      continue;
    }
    const key = col.name;
    let v = form[key];
    if (v === "" || v === undefined) {
      continue;
    }
    row[key] = coerceValue(col, v);
  }
  return row;
}

async function doUpdateFromForm() {
  const cols = tableColumns.value.length ? tableColumns.value : [];
  if (!cols.length) {
    ElMessage.warning("无列定义，请刷新表");
    return;
  }
  const row = buildPayloadFromForm(editForm.value, cols, { forInsert: false });
  delete row.id;
  saving.value = true;
  try {
    const d = await dbAdminCall("/db/update", {
      table: table.value,
      id: editId.value,
      row
    });
    ElMessage.success(d.message || "已保存");
    editOpen.value = false;
    await loadData();
  } catch (e) {
    ElMessage.error(e?.message || "更新失败");
  } finally {
    saving.value = false;
  }
}

function confirmDelete(row) {
  const id = row.id;
  if (id == null) {
    ElMessage.warning("无法删除：缺少主键 id");
    return;
  }
  ElMessageBox.confirm("确定按主键 id 删除该行？", "危险操作", { type: "warning" })
    .then(async () => {
      try {
        const d = await dbAdminCall("/db/delete", { table: table.value, id: Number(id) });
        ElMessage.success(d.message || "已删除");
        await loadData();
      } catch (e) {
        ElMessage.error(e?.message || "删除失败");
      }
    })
    .catch(() => {});
}

function startInsert() {
  const f = {};
  for (const col of insertFields.value) {
    f[col.name] = "";
  }
  insertForm.value = f;
  insertOpen.value = true;
}

function cancelInsert() {
  insertOpen.value = false;
  insertForm.value = {};
}

async function doInsertFromForm() {
  const cols = tableColumns.value;
  if (!cols.length) {
    ElMessage.warning("无列定义");
    return;
  }
  const row = buildPayloadFromForm(insertForm.value, cols, { forInsert: true });
  if (!Object.keys(row).length) {
    ElMessage.warning("请至少填写一列");
    return;
  }
  saving.value = true;
  try {
    const d = await dbAdminCall("/db/insert", { table: table.value, row });
    ElMessage.success((d && d.message) || "已插入");
    insertOpen.value = false;
    insertForm.value = {};
    currentPage.value = 1;
    await loadData();
  } catch (e) {
    ElMessage.error(e?.message || "插入失败");
  } finally {
    saving.value = false;
  }
}

onMounted(() => {
  if (getDbAdminToken()) {
    authed.value = true;
    loadTables();
  }
});
</script>

<style scoped>
.db-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}
.login-card {
  max-width: 420px;
  margin: 64px auto;
}
.muted {
  color: #64748b;
  font-size: 13px;
  margin-bottom: 20px;
}
.ph {
  margin-bottom: 8px;
}
.ph-title {
  font-weight: 600;
}
.mt {
  margin-top: 16px;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
.h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
}
.h4-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.row-form {
  max-height: 52vh;
  overflow: auto;
  padding-right: 8px;
}
.append-add {
  padding: 12px;
  text-align: center;
  background: var(--el-fill-color-lighter);
}
.plus {
  font-size: 18px;
  margin-right: 4px;
}
</style>
