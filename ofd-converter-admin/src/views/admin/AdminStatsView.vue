<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Admin"
      title="统计分析"
      description="管理员视角展示系统总体转换规模、成功率、格式分布和近期趋势，图表全部基于真实后端统计接口渲染。"
    />

    <section class="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
      <StatMetricCard label="系统总转换次数" :value="formatCount(overview.totalCount)" hint="全系统累计任务数量" />
      <StatMetricCard label="系统成功率" :value="formatPercent(overview.successRate)" hint="整体任务成功率" />
      <StatMetricCard label="源文件总大小" :value="formatFileSize(overview.totalSourceFileSize)" hint="全系统源文件体量" />
      <StatMetricCard label="结果文件总大小" :value="formatFileSize(overview.totalResultFileSize)" hint="全系统结果文件体量" />
    </section>

    <section class="grid gap-6 xl:grid-cols-[1.2fr_0.8fr]">
      <EChartPanel
        eyebrow="Trend"
        title="系统趋势统计"
        description="最近 7 天或 30 天的系统总任务、成功任务与失败任务趋势。"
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
        eyebrow="Distribution"
        title="格式分布统计"
        description="使用饼图展示不同格式转换组合的分布情况。"
        :option="formatPieOption"
        :loading="distributionLoading"
        :empty="isDistributionEmpty"
      />
    </section>

    <section class="grid gap-6 xl:grid-cols-[0.85fr_1.15fr]">
      <EChartPanel
        eyebrow="Compare"
        title="格式转换柱状图"
        description="以柱状图对比各格式转换组合的任务总量。"
        :option="distributionBarOption"
        :loading="distributionLoading"
        :empty="isDistributionEmpty"
      />

      <section class="glass-card p-6">
        <div class="mb-5">
          <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Details</p>
          <h3 class="mt-2 text-xl font-bold text-slate-900">格式分布明细</h3>
          <p class="mt-2 text-sm leading-7 text-slate-500">用于辅助答辩演示时解释系统转换热点和使用趋势。</p>
        </div>

        <div v-if="distributionLoading" class="flex h-[320px] items-center justify-center rounded-[28px] bg-slate-50 text-sm text-slate-500">
          数据加载中...
        </div>
        <div v-else-if="distribution.items.length === 0" class="flex h-[320px] items-center justify-center rounded-[28px] border-2 border-dashed border-slate-200 bg-slate-50/80 text-sm text-slate-500">
          暂无格式分布数据
        </div>
        <div v-else class="overflow-hidden rounded-[28px] border border-slate-200">
          <div class="grid grid-cols-[1.4fr_0.8fr_0.8fr_0.8fr] gap-3 bg-slate-50 px-4 py-4 text-xs font-semibold uppercase tracking-[0.16em] text-slate-500">
            <span>格式组合</span>
            <span>总量</span>
            <span>成功</span>
            <span>失败</span>
          </div>
          <div class="divide-y divide-slate-200 bg-white">
            <div
              v-for="item in distribution.items"
              :key="`${item.sourceFormat}-${item.targetFormat}`"
              class="grid grid-cols-[1.4fr_0.8fr_0.8fr_0.8fr] gap-3 px-4 py-4 text-sm text-slate-600"
            >
              <span class="font-semibold text-slate-900">{{ item.sourceFormat }} → {{ item.targetFormat }}</span>
              <span>{{ item.totalCount }}</span>
              <span class="text-emerald-600">{{ item.successCount }}</span>
              <span class="text-red-500">{{ item.failedCount }}</span>
            </div>
          </div>
        </div>
      </section>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import PageIntro from '../../components/PageIntro.vue'
import EChartPanel from '../../components/charts/EChartPanel.vue'
import StatMetricCard from '../../components/charts/StatMetricCard.vue'
import { fetchAdminFormatDistribution, fetchAdminOverview, fetchAdminTrend } from '../../api/stats'

const selectedDays = ref(7)
const overviewLoading = ref(false)
const trendLoading = ref(false)
const distributionLoading = ref(false)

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

const distribution = reactive({
  labels: [],
  totalCounts: [],
  successCounts: [],
  failedCounts: [],
  items: [],
})

const isTrendEmpty = computed(() => trend.totalCounts.every((item) => item === 0))
const isDistributionEmpty = computed(() => distribution.totalCounts.length === 0)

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

const formatPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, textStyle: { color: '#475569' } },
  series: [
    {
      name: '格式分布',
      type: 'pie',
      radius: ['48%', '72%'],
      center: ['50%', '44%'],
      itemStyle: { borderRadius: 12, borderColor: '#fff', borderWidth: 3 },
      label: { color: '#475569' },
      data: distribution.labels.map((label, index) => ({
        name: label,
        value: distribution.totalCounts[index],
      })),
    },
  ],
}))

const distributionBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 24, right: 16, top: 24, bottom: 60, containLabel: true },
  xAxis: {
    type: 'category',
    data: distribution.labels,
    axisLine: { lineStyle: { color: '#cbd5e1' } },
    axisLabel: { color: '#64748b', rotate: 24 },
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { color: '#64748b' },
  },
  series: [
    {
      name: '转换总量',
      type: 'bar',
      barWidth: 34,
      data: distribution.totalCounts.map((value) => ({
        value,
        itemStyle: { color: '#2563eb', borderRadius: [10, 10, 0, 0] },
      })),
    },
  ],
}))

onMounted(async () => {
  await Promise.all([loadOverview(), loadTrend(), loadDistribution()])
})

async function loadOverview() {
  overviewLoading.value = true
  try {
    const response = await fetchAdminOverview()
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
    const response = await fetchAdminTrend({ days: selectedDays.value })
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

async function loadDistribution() {
  distributionLoading.value = true
  try {
    const response = await fetchAdminFormatDistribution()
    if (response.code === 200 && response.data) {
      distribution.labels = response.data.labels || []
      distribution.totalCounts = response.data.totalCounts || []
      distribution.successCounts = response.data.successCounts || []
      distribution.failedCounts = response.data.failedCounts || []
      distribution.items = response.data.items || []
    }
  } finally {
    distributionLoading.value = false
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
