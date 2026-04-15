<template>
  <section class="glass-card p-6">
    <div class="mb-5 flex items-start justify-between gap-4">
      <div>
        <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">{{ eyebrow }}</p>
        <h3 class="mt-2 text-xl font-bold text-slate-900">{{ title }}</h3>
        <p v-if="description" class="mt-2 text-sm leading-7 text-slate-500">{{ description }}</p>
      </div>
      <slot name="extra" />
    </div>

    <div v-if="loading" class="flex h-[320px] items-center justify-center rounded-[28px] bg-slate-50 text-sm text-slate-500">
      数据加载中...
    </div>
    <div v-else-if="empty" class="flex h-[320px] items-center justify-center rounded-[28px] border-2 border-dashed border-slate-200 bg-slate-50/80 text-sm text-slate-500">
      暂无统计数据
    </div>
    <div v-else ref="chartRef" class="h-[320px] w-full" />
  </section>
</template>

<script setup>
import * as echarts from 'echarts'
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  eyebrow: { type: String, default: 'Chart' },
  description: { type: String, default: '' },
  option: { type: Object, required: true },
  loading: { type: Boolean, default: false },
  empty: { type: Boolean, default: false },
})

const chartRef = ref(null)
let chartInstance = null

function renderChart() {
  if (!chartRef.value || props.loading || props.empty) {
    return
  }

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  chartInstance.setOption(props.option, true)
  chartInstance.resize()
}

function handleResize() {
  chartInstance?.resize()
}

onMounted(async () => {
  await nextTick()
  renderChart()
  window.addEventListener('resize', handleResize)
})

watch(
  () => [props.option, props.loading, props.empty],
  async () => {
    await nextTick()
    renderChart()
  },
  { deep: true },
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>
