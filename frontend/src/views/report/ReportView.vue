<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">报表查询</h1>
      <p class="page-note">汇总历史记录，并支持导出原料、制备、投加报表。</p>
    </div>
    <div class="toolbar-right report-actions">
      <el-button @click="loadData" :loading="loading">刷新</el-button>
      <el-button type="primary" plain @click="downloadFile('material')">导出原料台账</el-button>
      <el-button type="primary" plain @click="downloadFile('prepare')">导出制备报表</el-button>
      <el-button type="primary" plain @click="downloadFile('addition')">导出投加报表</el-button>
    </div>
  </div>

  <div class="grid-four">
    <StatCard
      v-for="(val, key) in statEntries"
      :key="key"
      :title="key"
      :value="val"
      note="来自当前系统数据库统计"
      tag="汇总"
    />
  </div>

  <div class="grid-two">
    <PageBlock title="制备趋势" note="按记录时间展示实际体积变化">
      <div class="trend-list">
        <div v-for="item in summary.prepTrend || []" :key="`${item.time}-${item.name}`" class="trend-row">
          <div>
            <strong>{{ item.name }}</strong>
            <span>{{ item.time }}</span>
          </div>
          <el-tag type="success">{{ item.value }} L</el-tag>
        </div>
      </div>
    </PageBlock>
    <PageBlock title="投加趋势" note="按记录时间展示实际投加量变化">
      <div class="trend-list">
        <div v-for="item in summary.addTrend || []" :key="`${item.time}-${item.name}`" class="trend-row">
          <div>
            <strong>{{ item.name }}</strong>
            <span>{{ item.time }}</span>
          </div>
          <el-tag type="warning">{{ item.value }} L</el-tag>
        </div>
      </div>
    </PageBlock>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { reportApi } from "../../api";
import PageBlock from "../../components/common/PageBlock.vue";
import StatCard from "../../components/common/StatCard.vue";

const loading = ref(false);
const summary = reactive({
  stats: {},
  prepTrend: [],
  addTrend: []
});

const statEntries = computed(() => summary.stats || {});

async function loadData() {
  loading.value = true;
  try {
    const { data } = await reportApi.summary();
    Object.assign(summary, data.data || {});
  } finally {
    loading.value = false;
  }
}

async function downloadFile(type) {
  const resp = await reportApi.exportFile(type);
  const blob = new Blob([resp.data], { type: "text/csv;charset=utf-8" });
  const url = window.URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = `报表-${type}.csv`;
  anchor.click();
  window.URL.revokeObjectURL(url);
  ElMessage.success("报表已开始下载");
}

onMounted(loadData);
</script>

<style scoped lang="scss">
.report-actions :deep(.el-button--primary.is-plain) {
  color: #1a2f11;
  font-weight: 700;
  border-color: rgba(64, 103, 34, 0.56);
  background: linear-gradient(135deg, rgba(227, 241, 211, 0.98), rgba(210, 229, 189, 0.95));
}

.report-actions :deep(.el-button--primary.is-plain:hover),
.report-actions :deep(.el-button--primary.is-plain:focus-visible) {
  color: #14250d;
  border-color: rgba(55, 92, 29, 0.68);
  background: linear-gradient(135deg, rgba(237, 247, 224, 1), rgba(220, 237, 201, 0.98));
}

.trend-list {
  display: grid;
  gap: 12px;
}

.trend-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.62);
}

strong {
  display: block;
}

span {
  display: block;
  margin-top: 6px;
  color: var(--rz-sub);
  font-size: 13px;
}
</style>
