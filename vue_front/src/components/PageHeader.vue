<template>
  <div class="page-header surface">
    <div>
      <div class="page-header__title">{{ title }}</div>
      <div v-if="description" class="page-header__description">{{ description }}</div>
    </div>
    <div v-if="$slots.actions" class="page-header__actions">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    default: ''
  }
})
</script>

<style scoped>
.page-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  overflow: hidden;
  padding: 20px 24px;
  background:
    radial-gradient(circle at 88% 18%, rgb(255 244 184 / 0.78), transparent 24%),
    var(--app-secondary-soft);
}

.page-header::before {
  position: absolute;
  right: 22px;
  bottom: -28px;
  width: 96px;
  height: 96px;
  border-radius: 999px;
  background: rgb(255 236 142 / 0.38);
  content: "";
  pointer-events: none;
}

.page-header__title {
  position: relative;
  color: var(--app-text);
  font-size: 24px;
  font-weight: 700;
  line-height: 1.35;
}

.page-header__description {
  position: relative;
  margin-top: 6px;
  color: var(--app-text-secondary);
  font-size: 14px;
  line-height: 1.65;
}

.page-header__actions {
  position: relative;
  display: flex;
  flex-shrink: 0;
  gap: 10px;
}

@media (max-width: 720px) {
  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
