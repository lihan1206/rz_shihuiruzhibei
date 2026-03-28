<template>
  <el-dialog
    :model-value="modelValue"
    width="420px"
    :show-close="false"
    align-center
    @close="$emit('update:modelValue', false)"
  >
    <div class="confirm-box">
      <div class="warn-mark">!</div>
      <h3>{{ title }}</h3>
      <p>{{ text }}</p>
      <div class="btn-row">
        <el-button @click="$emit('update:modelValue', false)">先取消</el-button>
        <el-button type="danger" @click="$emit('confirm')">确认删除</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
defineProps({
  modelValue: Boolean,
  title: {
    type: String,
    default: "确认删除这条记录吗？"
  },
  text: {
    type: String,
    default: "删除后无法恢复，请再次确认当前操作。"
  }
});

defineEmits(["update:modelValue", "confirm"]);
</script>

<style scoped lang="scss">
.confirm-box {
  text-align: center;
  padding: 8px 10px 12px;
}

.warn-mark {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  color: #fff;
  font-size: 30px;
  font-weight: 700;
  background: linear-gradient(145deg, #ca6a42, #9f3f2e);
  box-shadow: 0 12px 24px rgba(156, 63, 45, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.34);
}

h3 {
  margin: 0 0 10px;
  font-size: 21px;
  color: #3b1f19;
}

p {
  margin: 0;
  color: #6b5a53;
  line-height: 1.7;
}

.btn-row {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 22px;
}
</style>
