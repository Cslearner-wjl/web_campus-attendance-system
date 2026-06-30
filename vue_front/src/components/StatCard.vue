<template>
  <div class="stat-card surface" :class="`is-${tone}`">
    <div class="stat-card__icon" :class="`is-${tone}`">
      <component :is="icon" />
    </div>
    <div class="stat-card__content">
      <div class="stat-card__label">{{ label }}</div>
      <div class="stat-card__value">{{ value }}</div>
      <div v-if="hint" class="stat-card__hint">{{ hint }}</div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  label: {
    type: String,
    required: true
  },
  value: {
    type: [String, Number],
    required: true
  },
  hint: {
    type: String,
    default: ''
  },
  icon: {
    type: Object,
    required: true
  },
  tone: {
    type: String,
    default: 'primary'
  }
})
</script>

<style scoped>
.stat-card {
  position: relative;
  display: flex;
  gap: 16px;
  min-height: 124px;
  overflow: hidden;
  padding: 20px;
  transition: all 160ms ease;
}

.stat-card::after {
  position: absolute;
  right: -30px;
  bottom: -42px;
  width: 112px;
  height: 112px;
  border-radius: 999px;
  background: rgb(255 244 184 / 0.46);
  content: "";
  pointer-events: none;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--app-shadow-medium);
}

.stat-card__icon {
  position: relative;
  z-index: 1;
  display: grid;
  flex: 0 0 44px;
  width: 44px;
  height: 44px;
  place-items: center;
  border: 1px solid transparent;
  border-radius: 14px;
  font-size: 22px;
}

.stat-card__icon.is-primary {
  border-color: var(--app-secondary);
  color: var(--app-secondary-dark);
  background: var(--app-secondary-soft);
}

.stat-card__icon.is-success {
  border-color: var(--app-success);
  color: #547a4f;
  background: var(--app-success-soft);
}

.stat-card__icon.is-warning {
  border-color: var(--app-warning);
  color: #8a6a24;
  background: var(--app-warning-soft);
}

.stat-card__icon.is-danger {
  border-color: var(--app-danger);
  color: #9d4e4e;
  background: var(--app-danger-soft);
}

.stat-card.is-primary::after {
  background: rgb(192 227 245 / 0.42);
}

.stat-card.is-success::after {
  background: rgb(168 196 162 / 0.24);
}

.stat-card.is-warning::after {
  background: rgb(255 236 142 / 0.42);
}

.stat-card.is-danger::after {
  background: rgb(215 161 161 / 0.22);
}

.stat-card__content {
  position: relative;
  z-index: 1;
  min-width: 0;
}

.stat-card__icon.is-primary svg,
.stat-card__icon.is-success svg,
.stat-card__icon.is-warning svg,
.stat-card__icon.is-danger svg {
  width: 22px;
  height: 22px;
}

.stat-card__label {
  color: var(--app-muted);
  font-size: 13px;
  line-height: 1.4;
}

.stat-card__value {
  margin-top: 8px;
  color: var(--app-text);
  font-size: 30px;
  font-weight: 700;
  line-height: 1.12;
}

.stat-card__hint {
  margin-top: 6px;
  color: var(--app-muted);
  font-size: 12px;
  line-height: 1.45;
}
</style>
