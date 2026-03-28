<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">总览看板</h1>
      <p class="page-note">查看原料库存、制备执行、投加运行与储罐状态。</p>
    </div>
    <el-button @click="loadData" :loading="loading">刷新数据</el-button>
  </div>

  <section class="flow-strip glass-card">
    <div class="flow-step">
      <label>原料入库</label>
      <strong>{{ board.materialCount || 0 }}</strong>
      <span>批次在库</span>
    </div>
    <div class="flow-link"></div>
    <div class="flow-step">
      <label>制备执行</label>
      <strong>{{ board.prepTaskCount || 0 }}</strong>
      <span>任务总数</span>
    </div>
    <div class="flow-link"></div>
    <div class="flow-step">
      <label>投加闭环</label>
      <strong>{{ board.additionTaskCount || 0 }}</strong>
      <span>任务总数</span>
    </div>
  </section>

  <div v-if="loading" class="grid-four">
    <el-skeleton v-for="item in 4" :key="item" animated class="glass-card sk-box">
      <template #template>
        <el-skeleton-item variant="text" style="width: 60%" />
        <el-skeleton-item variant="h3" style="width: 40%; margin-top: 18px" />
        <el-skeleton-item variant="text" style="width: 70%; margin-top: 12px" />
      </template>
    </el-skeleton>
  </div>

  <div v-else class="grid-four">
    <StatCard title="原料批次" :value="board.materialCount" note="当前库内可追溯批次数" tag="库存" />
    <StatCard title="库存总量" :value="`${board.stockWeight || 0} kg`" note="按入库记录累计统计" tag="原料" tone="warning" />
    <StatCard title="制备记录" :value="board.prepLogCount" note="已形成台账的制备记录数" tag="制备" />
    <StatCard title="投加记录" :value="board.additionLogCount" note="已形成台账的投加执行数" tag="投加" tone="danger" />
  </div>

  <div class="grid-two">
    <PageBlock title="最近制备记录" note="优先显示最新的五条执行记录">
      <el-table :data="recentPreparation" stripe>
        <el-table-column prop="taskName" label="任务名称" min-width="160" />
        <el-table-column prop="actualConcentration" label="实际浓度" min-width="100" />
        <el-table-column prop="actualVolume" label="实际体积" min-width="100" />
        <el-table-column prop="operatorName" label="操作人" min-width="100" />
        <el-table-column label="时间" min-width="150">
          <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </PageBlock>

    <PageBlock title="最近投加记录" note="同步关注投加点执行情况">
      <el-table :data="recentAddition" stripe>
        <el-table-column prop="taskName" label="投加点" min-width="120" />
        <el-table-column prop="actualDose" label="实际投加量" min-width="120" />
        <el-table-column prop="actualConcentration" label="实际浓度" min-width="100" />
        <el-table-column prop="operatorName" label="操作人" min-width="100" />
        <el-table-column label="时间" min-width="150">
          <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </PageBlock>
  </div>

  <PageBlock title="储罐状态" note="液位与温度均来自系统台账">
    <div class="tank-grid">
      <div v-for="tank in tankSnapshot" :key="tank.id" class="tank-item">
        <div class="tank-top">
          <div>
            <strong>{{ tank.tankName }}</strong>
            <span>{{ tankStateLabel(tank.status) }}</span>
          </div>
          <el-tag :type="stateTagType(tank.status)">{{ tankStateLabel(tank.status) }}</el-tag>
        </div>
        <el-progress :percentage="Number(tank.currentLevel)" :stroke-width="12" :show-text="false" />
        <div class="tank-meta">
          <span>液位 {{ tank.currentLevel }}%</span>
          <span>温度 {{ tank.temperature }}℃</span>
          <span>{{ fmtTime(tank.lastUpdated) }}</span>
        </div>
      </div>
    </div>
  </PageBlock>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { dashboardApi } from "../../api";
import StatCard from "../../components/common/StatCard.vue";
import PageBlock from "../../components/common/PageBlock.vue";
import { fmtTime, stateTagType, tankStateLabel } from "../../utils/format";

const loading = ref(true);
const board = ref({});
const recentPreparation = ref([]);
const recentAddition = ref([]);
const tankSnapshot = ref([]);

async function loadData() {
  loading.value = true;
  try {
    const { data } = await dashboardApi.overview();
    board.value = data.data.board || {};
    recentPreparation.value = data.data.recentPreparation || [];
    recentAddition.value = data.data.recentAddition || [];
    tankSnapshot.value = data.data.tankSnapshot || [];
  } finally {
    loading.value = false;
  }
}

onMounted(loadData);
</script>

<style scoped lang="scss">
.sk-box {
  padding: 18px;
  border-radius: 16px;
  border: 1px solid rgba(97, 110, 93, 0.25);
}

.flow-strip {
  display: grid;
  grid-template-columns: 1fr 40px 1fr 40px 1fr;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 16px;
  margin-bottom: 16px;
}

.flow-step {
  border-radius: 12px;
  padding: 10px 12px;
  background: rgba(235, 242, 226, 0.72);
  border: 1px solid rgba(90, 103, 84, 0.24);
}

.flow-step label {
  display: block;
  font-size: 12px;
  color: #5f7056;
}

.flow-step strong {
  display: block;
  margin-top: 4px;
  font-size: 22px;
  color: #2a451a;
}

.flow-step span {
  display: block;
  margin-top: 3px;
  font-size: 12px;
  color: #5c6d55;
}

.flow-link {
  height: 2px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(106, 124, 92, 0.2), rgba(86, 109, 68, 0.72), rgba(106, 124, 92, 0.2));
}

.tank-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.tank-item {
  padding: 16px;
  border-radius: 16px;
  background: linear-gradient(165deg, rgba(238, 244, 229, 0.78), rgba(228, 235, 217, 0.7));
  border: 1px solid rgba(92, 105, 88, 0.24);
}

.tank-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

strong {
  display: block;
  font-size: 16px;
}

span {
  color: var(--rz-sub);
  font-size: 13px;
}

.tank-meta {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

@media (max-width: 1080px) {
  .flow-strip {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .flow-link {
    display: none;
  }

  .tank-grid {
    grid-template-columns: 1fr;
  }
}
</style>
