<template>
  <article class="glass-card p-6">
    <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-blue-600">
      <slot name="icon"></slot>
    </div>
    <h3 class="mt-5 text-xl font-semibold text-slate-900">{{ title }}</h3>
    <p class="mt-3 text-sm leading-7 text-slate-600">{{ description }}</p>
  </article>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
})
</script>
