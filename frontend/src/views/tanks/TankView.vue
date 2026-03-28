<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">储罐管理</h1>
      <p class="page-note">维护储罐液位、温度与状态更新时间。</p>
    </div>
  </div>

  <section class="tank-strip glass-card">
    <div class="strip-item">
      <label>设备总数</label>
      <strong>{{ rows.length }}</strong>
      <span>已建档储罐数量</span>
    </div>
    <div class="strip-item">
      <label>平均液位</label>
      <strong>{{ avgLevel }}</strong>
      <span>当前液位均值</span>
    </div>
    <div class="strip-item">
      <label>预警储罐</label>
      <strong>{{ warningCount }}</strong>
      <span>状态为预警或接近满罐</span>
    </div>
    <div class="strip-item">
      <label>高温储罐</label>
      <strong>{{ highTempCount }}</strong>
      <span>温度高于 35℃</span>
    </div>
  </section>

  <PageBlock title="储罐状态列表" note="现场台账更新后将即时展示">
    <div class="table-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openCreate">新增储罐</el-button>
        <el-button @click="loadRows" :loading="loading">刷新</el-button>
      </div>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="tankName" label="储罐名称" min-width="140" />
      <el-table-column label="液位" min-width="180">
        <template #default="{ row }">
          <el-progress :percentage="Number(row.currentLevel)" />
        </template>
      </el-table-column>
      <el-table-column label="温度" min-width="100">
        <template #default="{ row }">{{ row.temperature }} ℃</template>
      </el-table-column>
      <el-table-column label="状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="stateTagType(row.status)">{{ tankStateLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" min-width="160">
        <template #default="{ row }">{{ fmtTime(row.lastUpdated) }}</template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="170">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="askRemove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </PageBlock>

  <el-dialog v-model="dialogOpen" :title="editingId ? '编辑储罐' : '新增储罐'" width="760px">
    <el-form label-position="top" :model="form" class="dialog-form">
      <el-form-item label="储罐名称">
        <el-input v-model="form.tankName" placeholder="请输入储罐名称" />
      </el-form-item>
      <el-form-item label="当前液位（%）">
        <el-input-number v-model="form.currentLevel" :min="0" :max="100" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="温度（℃）">
        <el-input-number v-model="form.temperature" :precision="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status" placeholder="请选择状态">
          <el-option label="正常" value="NORMAL" />
          <el-option label="预警" value="WARNING" />
          <el-option label="接近满罐" value="FULL" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <DeleteConfirmDialog
    v-model="removeOpen"
    :title="`确认删除储罐 ${removeRow?.tankName || ''} 吗？`"
    text="删除后该储罐在台账中不再展示，请确认当前确实无需保留。"
    @confirm="doRemove"
  />
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { tankApi } from "../../api";
import PageBlock from "../../components/common/PageBlock.vue";
import DeleteConfirmDialog from "../../components/dialogs/DeleteConfirmDialog.vue";
import { fmtTime, stateTagType, tankStateLabel } from "../../utils/format";
import { checkSchema, z } from "../../utils/schema";

const loading = ref(false);
const saving = ref(false);
const dialogOpen = ref(false);
const removeOpen = ref(false);
const editingId = ref(null);
const removeRow = ref(null);
const rows = ref([]);
const form = reactive({
  tankName: "",
  currentLevel: 50,
  temperature: 25,
  status: "NORMAL"
});

const avgLevel = computed(() => {
  if (!rows.value.length) return "0%";
  const total = rows.value.reduce((sum, item) => sum + Number(item.currentLevel || 0), 0);
  return `${(total / rows.value.length).toFixed(1)}%`;
});
const warningCount = computed(
  () => rows.value.filter((item) => item.status === "WARNING" || item.status === "FULL").length
);
const highTempCount = computed(() => rows.value.filter((item) => Number(item.temperature) > 35).length);

const schema = z.object({
  tankName: z.string().min(1, "请输入储罐名称"),
  currentLevel: z.coerce.number().min(0, "液位不能小于0").max(100, "液位不能大于100"),
  temperature: z.coerce.number(),
  status: z.string().min(1, "请选择状态")
});

function resetForm() {
  editingId.value = null;
  Object.assign(form, {
    tankName: "",
    currentLevel: 50,
    temperature: 25,
    status: "NORMAL"
  });
}

function openCreate() {
  resetForm();
  dialogOpen.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, {
    tankName: row.tankName,
    currentLevel: Number(row.currentLevel),
    temperature: Number(row.temperature),
    status: row.status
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
    const { data } = await tankApi.list();
    rows.value = data.data || [];
  } finally {
    loading.value = false;
  }
}

async function submitForm() {
  if (!checkSchema(schema, form)) return;
  saving.value = true;
  try {
    if (editingId.value) {
      await tankApi.update(editingId.value, form);
      ElMessage.success("储罐状态已更新");
    } else {
      await tankApi.create(form);
      ElMessage.success("储罐信息已创建");
    }
    dialogOpen.value = false;
    await loadRows();
  } finally {
    saving.value = false;
  }
}

async function doRemove() {
  if (!removeRow.value) return;
  await tankApi.remove(removeRow.value.id);
  ElMessage.success("储罐信息已删除");
  removeOpen.value = false;
  await loadRows();
}

onMounted(loadRows);
</script>

<style scoped lang="scss">
.tank-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  padding: 14px;
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid rgba(89, 106, 84, 0.3);
  background: linear-gradient(165deg, rgba(231, 240, 225, 0.78), rgba(220, 231, 211, 0.74));
}

.strip-item {
  border-radius: 12px;
  padding: 12px;
  background: rgba(245, 250, 239, 0.78);
  border: 1px solid rgba(90, 109, 84, 0.26);
}

.strip-item:nth-child(3),
.strip-item:nth-child(4) {
  background: linear-gradient(165deg, rgba(249, 243, 233, 0.8), rgba(238, 228, 212, 0.72));
  border-color: rgba(140, 113, 78, 0.3);
}

.strip-item label {
  display: block;
  font-size: 12px;
  color: #596956;
}

.strip-item strong {
  display: block;
  margin-top: 3px;
  font-size: 24px;
  color: #29411c;
}

.strip-item span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #5e6d5a;
}

@media (max-width: 1200px) {
  .tank-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .tank-strip {
    grid-template-columns: 1fr;
  }
}
</style>
