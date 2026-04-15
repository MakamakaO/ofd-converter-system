<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Statistics"
      title="统计分析"
      description="基于真实后端统计接口展示个人转换总量、成功率、文件体量和最近趋势，适合毕业设计答辩中的系统数据展示。"
    />

    <section class="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
      <StatMetricCard label="转换总次数" :value="formatCount(overview.totalCount)" hint="个人累计转换次数" />
      <StatMetricCard label="转换成功率" :value="formatPercent(overview.successRate)" hint="个人任务成功率" />
      <StatMetricCard label="原文件体量" :value="formatFileSize(overview.totalSourceFileSize)" hint="累计源文件大小" />
      <StatMetricCard label="结果文件体量" :value="formatFileSize(overview.totalResultFileSize)" hint="累计结果文件大小" />
    </section>

    <section class="grid gap-6 xl:grid-cols-[1.3fr_0.7fr]">
      <EChartPanel
        eyebrow="Trend"
        title="个人转换趋势"
        description="展示最近 7 天或 30 天个人转换总数、成功数与失败数。"
        :option="trendLineOption"
        :loading="trendLoading"
        :empty="isTrendEmpty"
      >
        <template #extra>
          <div class="flex gap-2">
            <button
              v-for="day in [7, 30]"
              :key="day"
              type="button"
              class="rounded-xl border px-3 py-2 text-xs font-semibold transition"
              :class="selectedDays === day ? 'border-blue-600 bg-blue-600 text-white' : 'border-slate-200 bg-white text-slate-600 hover:border-blue-300 hover:text-blue-600'"
              @click="changeDays(day)"
            >
              最近 {{ day }} 天
            </button>
          </div>
        </template>
      </EChartPanel>

      <EChartPanel
        eyebrow="Overview"
        title="个人转换结构"
        description="以柱状图展示个人任务总量、成功量和失败量，便于快速对比。"
        :option="overviewBarOption"
        :loading="overviewLoading"
        :empty="overview.totalCount === 0"
      />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import PageIntro from '../components/PageIntro.vue'
import EChartPanel from '../components/charts/EChartPanel.vue'
import StatMetricCard from '../components/charts/StatMetricCard.vue'
import { fetchUserOverview, fetchUserTrend } from '../api/stats'

const selectedDays = ref(7)
const overviewLoading = ref(false)
const trendLoading = ref(false)

const overview = reactive({
  totalCount: 0,
  successCount: 0,
  failedCount: 0,
  successRate: 0,
  totalSourceFileSize: 0,
  totalResultFileSize: 0,
})

const trend = reactive({
  dates: [],
  totalCounts: [],
  successCounts: [],
  failedCounts: [],
})

const isTrendEmpty = computed(() => trend.totalCounts.every((item) => item === 0))

const trendLineOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { bottom: 0, textStyle: { color: '#475569' } },
  grid: { left: 32, right: 18, top: 30, bottom: 48, containLabel: true },
  xAxis: {
    type: 'category',
    data: trend.dates,
    axisLine: { lineStyle: { color: '#cbd5e1' } },
    axisLabel: { color: '#64748b' },
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    splitLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { color: '#64748b' },
  },
  series: [
    {
      name: '总任务数',
      type: 'line',
      smooth: true,
      data: trend.totalCounts,
      lineStyle: { color: '#2563eb', width: 3 },
      itemStyle: { color: '#2563eb' },
      areaStyle: { color: 'rgba(37, 99, 235, 0.12)' },
    },
    {
      name: '成功数',
      type: 'line',
      smooth: true,
      data: trend.successCounts,
      lineStyle: { color: '#16a34a', width: 3 },
      itemStyle: { color: '#16a34a' },
    },
    {
      name: '失败数',
      type: 'line',
      smooth: true,
      data: trend.failedCounts,
      lineStyle: { color: '#ef4444', width: 3 },
      itemStyle: { color: '#ef4444' },
    },
  ],
}))

const overviewBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 24, right: 12, top: 24, bottom: 24, containLabel: true },
  xAxis: {
    type: 'category',
    data: ['总任务', '成功任务', '失败任务'],
    axisLine: { lineStyle: { color: '#cbd5e1' } },
    axisLabel: { color: '#64748b' },
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { color: '#64748b' },
  },
  series: [
    {
      type: 'bar',
      barWidth: 40,
      data: [
        { value: overview.totalCount, itemStyle: { color: '#2563eb', borderRadius: [10, 10, 0, 0] } },
        { value: overview.successCount, itemStyle: { color: '#16a34a', borderRadius: [10, 10, 0, 0] } },
        { value: overview.failedCount, itemStyle: { color: '#ef4444', borderRadius: [10, 10, 0, 0] } },
      ],
    },
  ],
}))

onMounted(async () => {
  await Promise.all([loadOverview(), loadTrend()])
})

async function loadOverview() {
  overviewLoading.value = true
  try {
    const response = await fetchUserOverview()
    if (response.code === 200 && response.data) {
      Object.assign(overview, response.data)
    }
  } finally {
    overviewLoading.value = false
  }
}

async function loadTrend() {
  trendLoading.value = true
  try {
    const response = await fetchUserTrend({ days: selectedDays.value })
    if (response.code === 200 && response.data) {
      trend.dates = response.data.dates || []
      trend.totalCounts = response.data.totalCounts || []
      trend.successCounts = response.data.successCounts || []
      trend.failedCounts = response.data.failedCounts || []
    }
  } finally {
    trendLoading.value = false
  }
}

async function changeDays(days) {
  if (selectedDays.value === days) {
    return
  }
  selectedDays.value = days
  await loadTrend()
}

function formatCount(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

function formatPercent(value) {
  return `${Number(value || 0).toFixed(2)}%`
}

function formatFileSize(size) {
  const value = Number(size || 0)
  if (value < 1024) {
    return `${value} B`
  }
  if (value < 1024 * 1024) {
    return `${(value / 1024).toFixed(1)} KB`
  }
  if (value < 1024 * 1024 * 1024) {
    return `${(value / (1024 * 1024)).toFixed(1)} MB`
  }
  return `${(value / (1024 * 1024 * 1024)).toFixed(2)} GB`
}
</script>
