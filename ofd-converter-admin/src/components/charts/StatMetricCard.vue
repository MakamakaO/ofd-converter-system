<template>
  <div class="glass-card p-6">
    <p class="text-sm text-slate-500">{{ label }}</p>
    <p class="mt-3 text-3xl font-bold text-slate-900">{{ value }}</p>
    <p v-if="hint" class="mt-2 text-sm text-slate-400">{{ hint }}</p>
  </div>
</template>

<script setup>
defineProps({
  label: { type: String, required: true },
  value: { type: String, required: true },
  hint: { type: String, default: '' },
})
</script>
