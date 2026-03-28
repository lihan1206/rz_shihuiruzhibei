<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">原料管理</h1>
      <p class="page-note">维护生石灰批次、数量、库位和入库台账。</p>
    </div>
  </div>

  <section class="material-strip glass-card">
    <div class="strip-item">
      <label>在库批次</label>
      <strong>{{ rows.length }}</strong>
      <span>可追溯入库记录</span>
    </div>
    <div class="strip-item">
      <label>库存总量</label>
      <strong>{{ totalQuantity }}</strong>
      <span>按台账累计（{{ majorUnit }}）</span>
    </div>
    <div class="strip-item">
      <label>占用库位</label>
      <strong>{{ usedLocationCount }}</strong>
      <span>当前已登记库位数</span>
    </div>
  </section>

  <PageBlock title="原料入库台账" note="所有数据均直接写入数据库">
    <div class="table-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openCreate">新增入库</el-button>
        <el-button @click="loadRows" :loading="loading">刷新</el-button>
      </div>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="batchNo" label="批次号" min-width="150" />
      <el-table-column prop="materialName" label="原料名称" min-width="110" />
      <el-table-column label="数量" min-width="120">
        <template #default="{ row }">{{ row.quantity }} {{ row.unit }}</template>
      </el-table-column>
      <el-table-column prop="storageLocation" label="存放位置" min-width="130" />
      <el-table-column prop="operatorName" label="操作人" min-width="110" />
      <el-table-column label="入库时间" min-width="160">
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

  <el-dialog v-model="dialogOpen" :title="editingId ? '编辑原料' : '新增原料'" width="760px">
    <el-form label-position="top" :model="form" class="dialog-form">
      <el-form-item label="批次号">
        <el-input v-model="form.batchNo" placeholder="例如 SZ-202604-01" />
      </el-form-item>
      <el-form-item label="原料名称">
        <el-input v-model="form.materialName" placeholder="请输入原料名称" />
      </el-form-item>
      <el-form-item label="入库量">
        <el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="单位">
        <el-input v-model="form.unit" placeholder="请输入单位" />
      </el-form-item>
      <el-form-item class="full-span" label="存放位置">
        <el-input v-model="form.storageLocation" placeholder="请输入存放位置" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <DeleteConfirmDialog
    v-model="removeOpen"
    :title="`确认删除批次 ${removeRow?.batchNo || ''} 吗？`"
    text="删除后该条入库台账会从系统中移除，请确认当前批次不再需要保留。"
    @confirm="doRemove"
  />
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { materialApi } from "../../api";
import PageBlock from "../../components/common/PageBlock.vue";
import DeleteConfirmDialog from "../../components/dialogs/DeleteConfirmDialog.vue";
import { fmtTime } from "../../utils/format";
import { checkSchema, z } from "../../utils/schema";

const loading = ref(false);
const saving = ref(false);
const dialogOpen = ref(false);
const removeOpen = ref(false);
const editingId = ref(null);
const removeRow = ref(null);
const rows = ref([]);
const form = reactive({
  batchNo: "",
  materialName: "生石灰",
  quantity: 100,
  unit: "kg",
  storageLocation: ""
});

const majorUnit = computed(() => rows.value.find((item) => item.unit)?.unit || "kg");
const totalQuantity = computed(() =>
  rows.value.reduce((sum, item) => sum + Number(item.quantity || 0), 0).toFixed(2)
);
const usedLocationCount = computed(
  () => new Set(rows.value.map((item) => item.storageLocation).filter(Boolean)).size
);

const schema = z.object({
  batchNo: z.string().min(1, "请输入批次号"),
  materialName: z.string().min(1, "请输入原料名称"),
  quantity: z.coerce.number().positive("入库量必须大于0"),
  unit: z.string().min(1, "请输入单位"),
  storageLocation: z.string().min(1, "请输入存放位置")
});

function resetForm() {
  editingId.value = null;
  Object.assign(form, {
    batchNo: "",
    materialName: "生石灰",
    quantity: 100,
    unit: "kg",
    storageLocation: ""
  });
}

function openCreate() {
  resetForm();
  dialogOpen.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, {
    batchNo: row.batchNo,
    materialName: row.materialName,
    quantity: Number(row.quantity),
    unit: row.unit,
    storageLocation: row.storageLocation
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
    const { data } = await materialApi.list();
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
      await materialApi.update(editingId.value, form);
      ElMessage.success("原料信息已更新");
    } else {
      await materialApi.create(form);
      ElMessage.success("原料入库成功");
    }
    dialogOpen.value = false;
    await loadRows();
  } finally {
    saving.value = false;
  }
}

async function doRemove() {
  if (!removeRow.value) return;
  await materialApi.remove(removeRow.value.id);
  ElMessage.success("原料记录已删除");
  removeOpen.value = false;
  await loadRows();
}

onMounted(loadRows);
</script>

<style scoped lang="scss">
.material-strip {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  padding: 14px;
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid rgba(93, 109, 82, 0.3);
  background: linear-gradient(150deg, rgba(237, 244, 226, 0.8), rgba(227, 236, 214, 0.76));
}

.strip-item {
  border-radius: 12px;
  padding: 12px 14px;
  background: rgba(247, 251, 241, 0.78);
  border: 1px solid rgba(100, 118, 90, 0.22);
  position: relative;
}

.strip-item::before {
  content: "";
  position: absolute;
  left: 0;
  top: 12px;
  bottom: 12px;
  width: 3px;
  border-radius: 999px;
  background: linear-gradient(180deg, rgba(90, 121, 54, 0.96), rgba(67, 87, 42, 0.8));
}

.strip-item label {
  display: block;
  padding-left: 10px;
  font-size: 12px;
  color: #5a6955;
}

.strip-item strong {
  display: block;
  margin-top: 4px;
  padding-left: 10px;
  font-size: 24px;
  color: #294319;
}

.strip-item span {
  display: block;
  margin-top: 2px;
  padding-left: 10px;
  font-size: 12px;
  color: #5f6f58;
}

@media (max-width: 1080px) {
  .material-strip {
    grid-template-columns: 1fr;
  }
}
</style>
