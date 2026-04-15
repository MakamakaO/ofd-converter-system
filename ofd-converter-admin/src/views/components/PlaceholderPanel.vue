<template>
  <section class="glass-card p-6 sm:p-8">
    <div class="rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 p-8 text-center">
      <p class="text-lg font-semibold text-slate-900">{{ title }}</p>
      <p class="mt-3 text-sm leading-7 text-slate-500">
        <slot />
      </p>
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
})
</script>
