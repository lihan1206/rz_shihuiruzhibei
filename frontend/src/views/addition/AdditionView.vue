<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">投加管理</h1>
      <p class="page-note">维护投加任务与执行记录，确保投加量和浓度闭环。</p>
    </div>
  </div>

  <section class="addition-strip glass-card">
    <div class="strip-item">
      <label>待执行</label>
      <strong>{{ pendingTaskCount }}</strong>
      <span>等待到点投加</span>
    </div>
    <div class="strip-item">
      <label>执行中</label>
      <strong>{{ runningTaskCount }}</strong>
      <span>投加泵运行中</span>
    </div>
    <div class="strip-item">
      <label>已完成</label>
      <strong>{{ doneTaskCount }}</strong>
      <span>已完成闭环任务</span>
    </div>
    <div class="strip-item">
      <label>闭环率</label>
      <strong>{{ closeRate }}</strong>
      <span>按任务状态统计</span>
    </div>
  </section>

  <PageBlock title="投加任务与记录" note="支持按任务计划和执行台账双向查看">
    <el-tabs v-model="tabName">
      <el-tab-pane label="投加任务" name="task">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-button type="primary" @click="openTaskCreate">新增任务</el-button>
            <el-button @click="loadAll" :loading="loading">刷新</el-button>
          </div>
        </div>
        <el-table :data="tasks" v-loading="loading" stripe>
          <el-table-column prop="targetPoint" label="投加点" min-width="140" />
          <el-table-column prop="targetConcentration" label="目标浓度" min-width="110" />
          <el-table-column prop="targetDose" label="目标投加量" min-width="110" />
          <el-table-column label="预计时间" min-width="160">
            <template #default="{ row }">{{ fmtTime(row.expectedTime) }}</template>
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

      <el-tab-pane label="投加记录" name="log">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-button type="primary" @click="openLogCreate">新增记录</el-button>
            <el-button @click="loadAll" :loading="loading">刷新</el-button>
          </div>
        </div>
        <el-table :data="logs" v-loading="loading" stripe>
          <el-table-column prop="taskName" label="投加点" min-width="140" />
          <el-table-column prop="actualDose" label="实际投加量" min-width="110" />
          <el-table-column prop="actualConcentration" label="实际浓度" min-width="110" />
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

  <el-dialog v-model="taskDialog" :title="taskId ? '编辑投加任务' : '新增投加任务'" width="780px">
    <el-form label-position="top" :model="taskForm" class="dialog-form">
      <el-form-item label="投加点">
        <el-input v-model="taskForm.targetPoint" placeholder="例如 废水池A" />
      </el-form-item>
      <el-form-item label="目标浓度">
        <el-input-number v-model="taskForm.targetConcentration" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="目标投加量（L）">
        <el-input-number v-model="taskForm.targetDose" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="taskForm.status">
          <el-option label="待执行" value="PENDING" />
          <el-option label="执行中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
      </el-form-item>
      <el-form-item class="full-span" label="预计投加时间">
        <el-date-picker v-model="taskForm.expectedTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="taskDialog = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitTask">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="logDialog" :title="logId ? '编辑投加记录' : '新增投加记录'" width="820px">
    <el-form label-position="top" :model="logForm" class="dialog-form">
      <el-form-item label="投加任务">
        <el-select v-model="logForm.taskId" placeholder="请选择投加任务">
          <el-option v-for="item in tasks" :key="item.id" :label="item.targetPoint" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="实际投加量（L）">
        <el-input-number v-model="logForm.actualDose" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="实际浓度">
        <el-input-number v-model="logForm.actualConcentration" :min="0.01" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker v-model="logForm.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker v-model="logForm.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item class="full-span" label="备注">
        <el-input v-model="logForm.notes" type="textarea" :rows="3" placeholder="请输入投加说明" />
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
    text="删除后会影响投加过程留痕，请确认当前台账不再需要保留。"
    @confirm="doRemove"
  />
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { addApi } from "../../api";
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
  targetPoint: "",
  targetConcentration: 88,
  targetDose: 500,
  expectedTime: "",
  status: "PENDING"
});

const logForm = reactive({
  taskId: null,
  actualDose: 500,
  actualConcentration: 88,
  startTime: "",
  endTime: "",
  notes: ""
});

const taskSchema = z.object({
  targetPoint: z.string().min(1, "请输入投加点"),
  targetConcentration: z.coerce.number().positive("目标浓度必须大于0"),
  targetDose: z.coerce.number().positive("目标投加量必须大于0"),
  expectedTime: z.string().min(1, "请选择预计投加时间"),
  status: z.string().min(1, "请选择状态")
});

const logSchema = z.object({
  taskId: z.coerce.number().positive("请选择投加任务"),
  actualDose: z.coerce.number().positive("请输入实际投加量"),
  actualConcentration: z.coerce.number().positive("请输入实际浓度"),
  startTime: z.string().min(1, "请选择开始时间"),
  endTime: z.string().min(1, "请选择结束时间")
});

const pendingTaskCount = computed(() => tasks.value.filter((item) => item.status === "PENDING").length);
const runningTaskCount = computed(() => tasks.value.filter((item) => item.status === "IN_PROGRESS").length);
const doneTaskCount = computed(() => tasks.value.filter((item) => item.status === "COMPLETED").length);
const closeRate = computed(() => {
  if (!tasks.value.length) return "0%";
  return `${Math.round((doneTaskCount.value / tasks.value.length) * 100)}%`;
});

function resetTask() {
  taskId.value = null;
  Object.assign(taskForm, {
    targetPoint: "",
    targetConcentration: 88,
    targetDose: 500,
    expectedTime: "",
    status: "PENDING"
  });
}

function resetLog() {
  logId.value = null;
  Object.assign(logForm, {
    taskId: tasks.value[0]?.id || null,
    actualDose: 500,
    actualConcentration: 88,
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
    targetPoint: row.targetPoint,
    targetConcentration: Number(row.targetConcentration),
    targetDose: Number(row.targetDose),
    expectedTime: row.expectedTime,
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
    actualDose: Number(row.actualDose),
    actualConcentration: Number(row.actualConcentration),
    startTime: row.startTime,
    endTime: row.endTime,
    notes: row.notes || ""
  });
  logDialog.value = true;
}

function askRemove(type, row) {
  removeType.value = type;
  removeRow.value = row;
  removeTitle.value = type === "task" ? `确认删除任务 ${row.targetPoint} 吗？` : `确认删除记录 ${row.taskName} 吗？`;
  removeOpen.value = true;
}

async function loadAll() {
  loading.value = true;
  try {
    const [taskResp, logResp] = await Promise.all([addApi.taskList(), addApi.logList()]);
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
      await addApi.updateTask(taskId.value, taskForm);
      ElMessage.success("投加任务已更新");
    } else {
      await addApi.createTask(taskForm);
      ElMessage.success("投加任务已创建");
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
      await addApi.updateLog(logId.value, logForm);
      ElMessage.success("投加记录已更新");
    } else {
      await addApi.createLog(logForm);
      ElMessage.success("投加记录已保存");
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
    await addApi.removeTask(removeRow.value.id);
    ElMessage.success("投加任务已删除");
  } else {
    await addApi.removeLog(removeRow.value.id);
    ElMessage.success("投加记录已删除");
  }
  removeOpen.value = false;
  await loadAll();
}

onMounted(loadAll);
</script>

<style scoped lang="scss">
.addition-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  padding: 14px;
  margin-bottom: 16px;
  border-radius: 16px;
  border: 1px solid rgba(83, 104, 81, 0.3);
  background: linear-gradient(170deg, rgba(236, 244, 226, 0.8), rgba(224, 234, 211, 0.76));
}

.strip-item {
  position: relative;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(248, 252, 242, 0.78);
  border: 1px solid rgba(97, 115, 91, 0.24);
}

.strip-item::after {
  content: "";
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 8px;
  height: 2px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(114, 129, 90, 0), rgba(101, 129, 63, 0.72), rgba(114, 129, 90, 0));
}

.strip-item label {
  display: block;
  font-size: 12px;
  color: #5f6f5a;
}

.strip-item strong {
  display: block;
  margin-top: 3px;
  font-size: 24px;
  color: #2a4319;
}

.strip-item span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #5c6d57;
}

@media (max-width: 1200px) {
  .addition-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .addition-strip {
    grid-template-columns: 1fr;
  }
}
</style>
