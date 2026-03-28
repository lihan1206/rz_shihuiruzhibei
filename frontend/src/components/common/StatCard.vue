<template>
  <div class="glass-card stat-card">
    <div class="stat-head">
      <span>{{ title }}</span>
      <el-tag effect="plain" :type="tone">{{ tag }}</el-tag>
    </div>
    <div class="stat-main">{{ value }}</div>
    <p>{{ note }}</p>
  </div>
</template>

<script setup>
defineProps({
  title: String,
  value: [String, Number],
  note: String,
  tag: String,
  tone: {
    type: String,
    default: "success"
  }
});
</script>

<style scoped lang="scss">
.stat-card {
  padding: 18px 18px 16px;
  border-radius: 16px;
  border: 1px solid rgba(95, 108, 92, 0.28);
}

.stat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  position: relative;
}

.stat-head::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -9px;
  border-bottom: 1px dashed rgba(88, 102, 84, 0.22);
}

.stat-main {
  margin-top: 20px;
  font-size: 32px;
  font-weight: 700;
  color: var(--rz-main-deep);
  letter-spacing: 0.5px;
}

p {
  margin: 8px 0 0;
  color: var(--rz-sub);
  font-size: 13px;
}
</style>
