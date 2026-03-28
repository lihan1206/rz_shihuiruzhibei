<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">制备管理</h1>
      <p class="page-note">维护制备任务与制备过程记录，确保浓度和体积可追溯。</p>
    </div>
  </div>

  <section class="prepare-strip glass-card">
    <div class="strip-item">
      <label>待执行任务</label>
      <strong>{{ pendingTaskCount }}</strong>
      <span>进入本班次排程</span>
    </div>
    <div class="strip-item">
      <label>执行中任务</label>
      <strong>{{ runningTaskCount }}</strong>
      <span>正在现场制备</span>
    </div>
    <div class="strip-item">
      <label>已完成任务</label>
      <strong>{{ doneTaskCount }}</strong>
      <span>已闭环进入台账</span>
    </div>
    <div class="strip-item">
      <label>记录覆盖任务</label>
      <strong>{{ coveredTaskCount }}</strong>
      <span>存在制备记录的任务数</span>
    </div>
  </section>

  <PageBlock title="制备任务与记录" note="任务和记录分开展示，便于生产追踪">
    <el-tabs v-model="tabName">
      <el-tab-pane label="制备任务" name="task">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-button type="primary" @click="openTaskCreate">新增任务</el-button>
            <el-button @click="loadAll" :loading="loading">刷新</el-button>
          </div>
        </div>
        <el-table :data="tasks" v-loading="loading" stripe>
          <el-table-column prop="taskName" label="任务名称" min-width="170" />
          <el-table-column prop="targetConcentration" label="目标浓度" min-width="110" />
          <el-table-column prop="targetVolume" label="目标体积" min-width="110" />
          <el-table-column label="计划区间" min-width="220">
            <template #default="{ row }">{{ fmtTime(row.expectedStartTime) }} 至 {{ fmtTime(row.expectedEndTime) }}</template>
          </el-table-column>
          <el-table-column label="状态" min-width="120">
            <template #default="{ row }">
              <el-tag :type="stateTagType(row.status)">{{ taskStateLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="creatorName" label="创建人" min-width="100" />
          <el-table-column fixed="right" label="操作" width="170">
            <template #default="{ row }">
              <el-button link type="primary" @click="openTaskEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="askRemove('task', row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="制备记录" name="log">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-button type="primary" @click="openLogCreate">新增记录</el-button>
            <el-button @click="loadAll" :loading="loading">刷新</el-button>
          </div>
        </div>
        <el-table :data="logs" v-loading="loading" stripe>
          <el-table-column prop="taskName" label="任务名称" min-width="170" />
          <el-table-column prop="actualConcentration" label="实际浓度" min-width="110" />
          <el-table-column prop="actualVolume" label="实际体积" min-width="110" />
          <el-table-column prop="waterAdded" label="加水量" min-width="110" />
          <el-table-column prop="mixingTime" label="搅拌时长" min-width="100" />
          <el-table-column prop="operatorName" label="操作人" min-width="100" />
          <el-table-column label="记录时间" min-width="160">
            <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="170">
            <template #default="{ row }">
              <el-button link type="primary" @click="openLogEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="askRemove('log', row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </PageBlock>

  <el-dialog v-model="taskDialog" :title="taskId ? '编辑制备任务' : '新增制备任务'" width="780px">
    <el-form label-position="top" :model="taskForm" class="dialog-form">
      <el-form-item label="任务名称">
        <el-input v-model="taskForm.taskName" placeholder="请输入任务名称" />
      </el-form-item>
      <el-form-item label="目标浓度（g/L）">
        <el-input-number v-model="taskForm.targetConcentration" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="目标体积（L）">
        <el-input-number v-model="taskForm.targetVolume" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="taskForm.status">
          <el-option label="待执行" value="PENDING" />
          <el-option label="执行中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
      </el-form-item>
      <el-form-item label="预计开始时间">
        <el-date-picker v-model="taskForm.expectedStartTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="预计结束时间">
        <el-date-picker v-model="taskForm.expectedEndTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="taskDialog = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitTask">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="logDialog" :title="logId ? '编辑制备记录' : '新增制备记录'" width="820px">
    <el-form label-position="top" :model="logForm" class="dialog-form">
      <el-form-item label="制备任务">
        <el-select v-model="logForm.taskId" placeholder="请选择制备任务">
          <el-option v-for="item in tasks" :key="item.id" :label="item.taskName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="实际浓度（g/L）">
        <el-input-number v-model="logForm.actualConcentration" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="实际体积（L）">
        <el-input-number v-model="logForm.actualVolume" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="加水量（L）">
        <el-input-number v-model="logForm.waterAdded" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="搅拌时长（分钟）">
        <el-input-number v-model="logForm.mixingTime" :min="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker v-model="logForm.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker v-model="logForm.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item class="full-span" label="备注">
        <el-input v-model="logForm.notes" type="textarea" :rows="3" placeholder="请输入制备说明" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="logDialog = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitLog">保存</el-button>
    </template>
  </el-dialog>

  <DeleteConfirmDialog
    v-model="removeOpen"
    :title="removeTitle"
    text="删除操作会直接影响现场业务台账，请确认当前记录无需继续留存。"
    @confirm="doRemove"
  />
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { prepApi } from "../../api";
import PageBlock from "../../components/common/PageBlock.vue";
import DeleteConfirmDialog from "../../components/dialogs/DeleteConfirmDialog.vue";
import { fmtTime, stateTagType, taskStateLabel } from "../../utils/format";
import { checkSchema, z } from "../../utils/schema";

const tabName = ref("task");
const loading = ref(false);
const saving = ref(false);
const tasks = ref([]);
const logs = ref([]);
const taskDialog = ref(false);
const logDialog = ref(false);
const removeOpen = ref(false);
const removeType = ref("task");
const removeRow = ref(null);
const taskId = ref(null);
const logId = ref(null);
const removeTitle = ref("确认删除当前记录吗？");

const taskForm = reactive({
  taskName: "",
  targetConcentration: 90,
  targetVolume: 1000,
  expectedStartTime: "",
  expectedEndTime: "",
  status: "PENDING"
});

const logForm = reactive({
  taskId: null,
  actualConcentration: 90,
  actualVolume: 1000,
  waterAdded: 600,
  mixingTime: 20,
  startTime: "",
  endTime: "",
  notes: ""
});

const taskSchema = z.object({
  taskName: z.string().min(1, "请输入任务名称"),
  targetConcentration: z.coerce.number().positive("目标浓度必须大于0"),
  targetVolume: z.coerce.number().positive("目标体积必须大于0"),
  expectedStartTime: z.string().min(1, "请选择预计开始时间"),
  expectedEndTime: z.string().min(1, "请选择预计结束时间"),
  status: z.string().min(1, "请选择状态")
});

const logSchema = z.object({
  taskId: z.coerce.number().positive("请选择制备任务"),
  actualConcentration: z.coerce.number().positive("请输入实际浓度"),
  actualVolume: z.coerce.number().positive("请输入实际体积"),
  waterAdded: z.coerce.number().positive("请输入加水量"),
  mixingTime: z.coerce.number().positive("请输入搅拌时长"),
  startTime: z.string().min(1, "请选择开始时间"),
  endTime: z.string().min(1, "请选择结束时间")
});

const pendingTaskCount = computed(() => tasks.value.filter((item) => item.status === "PENDING").length);
const runningTaskCount = computed(() => tasks.value.filter((item) => item.status === "IN_PROGRESS").length);
const doneTaskCount = computed(() => tasks.value.filter((item) => item.status === "COMPLETED").length);
const coveredTaskCount = computed(() => new Set(logs.value.map((item) => item.taskId).filter(Boolean)).size);

function resetTask() {
  taskId.value = null;
  Object.assign(taskForm, {
    taskName: "",
    targetConcentration: 90,
    targetVolume: 1000,
    expectedStartTime: "",
    expectedEndTime: "",
    status: "PENDING"
  });
}

function resetLog() {
  logId.value = null;
  Object.assign(logForm, {
    taskId: tasks.value[0]?.id || null,
    actualConcentration: 90,
    actualVolume: 1000,
    waterAdded: 600,
    mixingTime: 20,
    startTime: "",
    endTime: "",
    notes: ""
  });
}

function openTaskCreate() {
  resetTask();
  taskDialog.value = true;
}

function openTaskEdit(row) {
  taskId.value = row.id;
  Object.assign(taskForm, {
    taskName: row.taskName,
    targetConcentration: Number(row.targetConcentration),
    targetVolume: Number(row.targetVolume),
    expectedStartTime: row.expectedStartTime,
    expectedEndTime: row.expectedEndTime,
    status: row.status
  });
  taskDialog.value = true;
}

function openLogCreate() {
  resetLog();
  logDialog.value = true;
}

function openLogEdit(row) {
  logId.value = row.id;
  Object.assign(logForm, {
    taskId: row.taskId,
    actualConcentration: Number(row.actualConcentration),
    actualVolume: Number(row.actualVolume),
    waterAdded: Number(row.waterAdded),
    mixingTime: Number(row.mixingTime),
    startTime: row.startTime,
    endTime: row.endTime,
    notes: row.notes || ""
  });
  logDialog.value = true;
}

function askRemove(type, row) {
  removeType.value = type;
  removeRow.value = row;
  removeTitle.value = type === "task" ? `确认删除任务 ${row.taskName} 吗？` : `确认删除记录 ${row.taskName} 吗？`;
  removeOpen.value = true;
}

async function loadAll() {
  loading.value = true;
  try {
    const [taskResp, logResp] = await Promise.all([prepApi.taskList(), prepApi.logList()]);
    tasks.value = taskResp.data.data || [];
    logs.value = logResp.data.data || [];
  } finally {
    loading.value = false;
  }
}

async function submitTask() {
  if (!checkSchema(taskSchema, taskForm)) return;
  saving.value = true;
  try {
    if (taskId.value) {
      await prepApi.updateTask(taskId.value, taskForm);
      ElMessage.success("制备任务已更新");
    } else {
      await prepApi.createTask(taskForm);
      ElMessage.success("制备任务已创建");
    }
    taskDialog.value = false;
    await loadAll();
  } finally {
    saving.value = false;
  }
}

async function submitLog() {
  if (!checkSchema(logSchema, logForm)) return;
  saving.value = true;
  try {
    if (logId.value) {
      await prepApi.updateLog(logId.value, logForm);
      ElMessage.success("制备记录已更新");
    } else {
      await prepApi.createLog(logForm);
      ElMessage.success("制备记录已保存");
    }
    logDialog.value = false;
    await loadAll();
  } finally {
    saving.value = false;
  }
}

async function doRemove() {
  if (!removeRow.value) return;
  if (removeType.value === "task") {
    await prepApi.removeTask(removeRow.value.id);
    ElMessage.success("制备任务已删除");
  } else {
    await prepApi.removeLog(removeRow.value.id);
    ElMessage.success("制备记录已删除");
  }
  removeOpen.value = false;
  await loadAll();
}

onMounted(loadAll);
</script>

<style scoped lang="scss">
.prepare-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  padding: 14px;
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid rgba(83, 104, 81, 0.3);
  background: linear-gradient(165deg, rgba(233, 242, 226, 0.78), rgba(223, 234, 214, 0.74));
}

.strip-item {
  padding: 12px;
  border-radius: 12px;
  background: rgba(245, 250, 238, 0.78);
  border: 1px solid rgba(94, 111, 88, 0.25);
}

.strip-item:nth-child(2) {
  background: linear-gradient(160deg, rgba(233, 247, 226, 0.9), rgba(214, 237, 205, 0.76));
  border-color: rgba(74, 121, 62, 0.35);
}

.strip-item:nth-child(3) {
  background: linear-gradient(160deg, rgba(237, 244, 228, 0.86), rgba(224, 236, 212, 0.75));
}

.strip-item label {
  display: block;
  font-size: 12px;
  color: #5a6b55;
}

.strip-item strong {
  display: block;
  margin-top: 3px;
  font-size: 24px;
  color: #274117;
}

.strip-item span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #5e6f59;
}

@media (max-width: 1200px) {
  .prepare-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .prepare-strip {
    grid-template-columns: 1fr;
  }
}
</style>
