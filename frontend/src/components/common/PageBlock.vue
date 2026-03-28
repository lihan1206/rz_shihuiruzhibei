<template>
  <section class="glass-card page-block">
    <div v-if="title || extra" class="block-head">
      <div>
        <h3>{{ title }}</h3>
        <p v-if="note">{{ note }}</p>
      </div>
      <div>
        <slot name="extra">{{ extra }}</slot>
      </div>
    </div>
    <slot />
  </section>
</template>

<script setup>
defineProps({
  title: String,
  note: String,
  extra: String
});
</script>

<style scoped lang="scss">
.page-block {
  border-radius: 18px;
  padding: 18px;
  border: 1px solid rgba(98, 110, 94, 0.3);
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px dashed rgba(88, 102, 84, 0.26);
}

h3 {
  margin: 0;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

h3::before {
  content: "";
  width: 4px;
  height: 16px;
  border-radius: 999px;
  background: linear-gradient(180deg, #577f32, #33511f);
}

p {
  margin: 7px 0 0;
  color: var(--rz-sub);
  font-size: 13px;
}

@media (max-width: 860px) {
  .block-head {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
