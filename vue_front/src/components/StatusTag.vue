<template>
  <el-tag class="status-tag" :class="`is-${meta.type}`" effect="plain" round>
    {{ meta.label }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { statusMeta } from '@/utils/status'

const props = defineProps({
  kind: {
    type: String,
    required: true
  },
  value: {
    type: [String, Number],
    default: ''
  }
})

const meta = computed(() => statusMeta(props.kind, props.value))
</script>

<style scoped>
.status-tag {
  --el-tag-border-color: var(--app-neutral);
  --el-tag-bg-color: var(--app-neutral-soft);
  --el-tag-text-color: var(--app-muted);
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.status-tag.is-success {
  --el-tag-border-color: var(--app-success);
  --el-tag-bg-color: var(--app-success-soft);
  --el-tag-text-color: #547a4f;
}

.status-tag.is-warning {
  --el-tag-border-color: var(--app-warning);
  --el-tag-bg-color: var(--app-warning-soft);
  --el-tag-text-color: #8a6a24;
}

.status-tag.is-danger {
  --el-tag-border-color: var(--app-danger);
  --el-tag-bg-color: var(--app-danger-soft);
  --el-tag-text-color: #9d4e4e;
}

.status-tag.is-info,
.status-tag.is-primary {
  --el-tag-border-color: var(--app-info);
  --el-tag-bg-color: var(--app-info-soft);
  --el-tag-text-color: #4d7890;
}
</style>
