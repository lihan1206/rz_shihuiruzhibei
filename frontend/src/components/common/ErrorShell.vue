<template>
  <div v-if="broken" class="error-wrap">
    <div class="glass-card err-box">
      <h2>页面出现异常</h2>
      <p>系统已阻止白屏，建议刷新页面后继续操作。</p>
      <el-button type="primary" @click="reloadPage">重新加载</el-button>
    </div>
  </div>
  <slot v-else />
</template>

<script setup>
import { ref, onErrorCaptured } from "vue";

const broken = ref(false);

onErrorCaptured(() => {
  broken.value = true;
  return false;
});

function reloadPage() {
  window.location.reload();
}
</script>

<style scoped lang="scss">
.error-wrap {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
}

.err-box {
  width: min(460px, 100%);
  padding: 36px;
  border-radius: 28px;
  text-align: center;
}

h2 {
  margin: 0 0 12px;
}

p {
  margin: 0 0 24px;
  color: var(--rz-sub);
}
</style>

