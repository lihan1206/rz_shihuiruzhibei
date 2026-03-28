<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">用户权限</h1>
      <p class="page-note">由管理员维护账号状态和角色范围。</p>
    </div>
  </div>

  <PageBlock title="系统账号列表" note="支持管理员和操作员两种角色">
    <div class="table-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openCreate">新增用户</el-button>
        <el-button @click="loadRows" :loading="loading">刷新</el-button>
      </div>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="username" label="账号" min-width="120" />
      <el-table-column prop="displayName" label="姓名" min-width="120" />
      <el-table-column label="角色" min-width="100">
        <template #default="{ row }">
          <el-tag :type="stateTagType(row.role)">{{ roleLabel(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? "启用" : "停用" }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="170">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="askRemove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </PageBlock>

  <el-dialog v-model="dialogOpen" :title="editingId ? '编辑用户' : '新增用户'" width="760px">
    <el-form label-position="top" :model="form" class="dialog-form">
      <el-form-item label="账号">
        <el-input v-model="form.username" placeholder="请输入登录账号" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.displayName" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password placeholder="编辑时留空表示不修改" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.role" placeholder="请选择角色">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="操作员" value="OPERATOR" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.enabled" inline-prompt active-text="启用" inactive-text="停用" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <DeleteConfirmDialog
    v-model="removeOpen"
    :title="`确认删除账号 ${removeRow?.username || ''} 吗？`"
    text="删除账号后将无法继续登录，请确认该人员已不再需要系统权限。"
    @confirm="doRemove"
  />
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { userApi } from "../../api";
import PageBlock from "../../components/common/PageBlock.vue";
import DeleteConfirmDialog from "../../components/dialogs/DeleteConfirmDialog.vue";
import { fmtTime, roleLabel, stateTagType } from "../../utils/format";
import { checkSchema, z } from "../../utils/schema";

const loading = ref(false);
const saving = ref(false);
const dialogOpen = ref(false);
const removeOpen = ref(false);
const editingId = ref(null);
const removeRow = ref(null);
const rows = ref([]);
const form = reactive({
  username: "",
  displayName: "",
  password: "",
  role: "OPERATOR",
  enabled: true
});

function resetForm() {
  editingId.value = null;
  Object.assign(form, {
    username: "",
    displayName: "",
    password: "",
    role: "OPERATOR",
    enabled: true
  });
}

function openCreate() {
  resetForm();
  dialogOpen.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, {
    username: row.username,
    displayName: row.displayName,
    password: "",
    role: row.role,
    enabled: row.enabled
  });
  dialogOpen.value = true;
}

function askRemove(row) {
  removeRow.value = row;
  removeOpen.value = true;
}

async function loadRows() {
  loading.value = true;
  try {
    const { data } = await userApi.list();
    rows.value = data.data || [];
  } finally {
    loading.value = false;
  }
}

async function submitForm() {
  const baseSchema = z.object({
    username: z.string().min(1, "请输入账号"),
    displayName: z.string().min(1, "请输入姓名"),
    role: z.string().min(1, "请选择角色"),
    enabled: z.boolean()
  });
  const ok = editingId.value
    ? checkSchema(baseSchema, form)
    : checkSchema(baseSchema.extend({ password: z.string().min(6, "密码至少6位") }), form);
  if (!ok) return;
  saving.value = true;
  try {
    if (editingId.value) {
      await userApi.update(editingId.value, form);
      ElMessage.success("用户信息已更新");
    } else {
      await userApi.create(form);
      ElMessage.success("用户已创建");
    }
    dialogOpen.value = false;
    await loadRows();
  } finally {
    saving.value = false;
  }
}

async function doRemove() {
  if (!removeRow.value) return;
  await userApi.remove(removeRow.value.id);
  ElMessage.success("用户已删除");
  removeOpen.value = false;
  await loadRows();
}

onMounted(loadRows);
</script>
