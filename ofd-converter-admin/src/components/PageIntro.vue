<template>
  <section class="glass-card p-6 sm:p-8">
    <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
      <div>
        <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-600">{{ eyebrow }}</p>
        <h2 class="mt-3 text-3xl font-bold tracking-tight text-slate-900">{{ title }}</h2>
        <p class="mt-3 max-w-3xl text-base leading-8 text-slate-600">{{ description }}</p>
      </div>
      <slot name="extra"></slot>
    </div>
  </section>
</template>

<script setup>
defineProps({
  eyebrow: { type: String, default: 'Module' },
  title: { type: String, required: true },
  description: { type: String, default: '' },
})
</script>
