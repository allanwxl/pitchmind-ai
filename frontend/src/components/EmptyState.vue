<template>
  <div class="empty-state" :class="{ 'is-error': tone === 'error' }">
    <el-empty :description="description">
      <template v-if="title" #default>
        <h4>{{ title }}</h4>
        <p>{{ description }}</p>
      </template>
    </el-empty>
    <div v-if="actionLabel" class="empty-state__action">
      <el-button type="primary" @click="emit('action')">{{ actionLabel }}</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  title?: string
  description: string
  actionLabel?: string
  tone?: 'default' | 'error'
}>()
const emit = defineEmits<{ (event: 'action'): void }>()
</script>

<style scoped>
.empty-state {
  display: grid;
  place-items: center;
  padding: 16px 0;
}

.empty-state.is-error :deep(.el-empty__description) p {
  color: #b0413e;
}

.empty-state h4 {
  margin: 0 0 4px;
  color: var(--ink);
  font-size: 15px;
}

.empty-state p {
  margin: 0;
  color: var(--muted);
  font-size: 13px;
}

.empty-state__action {
  margin-top: 12px;
}
</style>
