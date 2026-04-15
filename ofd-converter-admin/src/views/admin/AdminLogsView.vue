<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="日志管理" description="支持按模块、操作类型、状态、用户名和时间范围筛选系统日志，并展示统计摘要。" />

    <section class="grid gap-6 xl:grid-cols-[1.1fr_0.9fr]">
      <section class="glass-card p-6 sm:p-8">
        <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">模块</span>
            <input v-model.trim="filters.module" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="如 TASK / FILE" />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">操作类型</span>
            <input v-model.trim="filters.operation" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="如 LOGIN" />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">状态</span>
            <select v-model="filters.status" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
              <option value="">全部状态</option>
              <option value="SUCCESS">SUCCESS</option>
              <option value="FAILED">FAILED</option>
            </select>
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">用户名</span>
            <input v-model.trim="filters.username" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="操作用户" />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">开始日期</span>
            <input v-model="filters.startTime" type="date" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">结束日期</span>
            <input v-model="filters.endTime" type="date" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" />
          </label>
        </div>
        <div class="mt-4 flex gap-3">
          <button type="button" class="rounded-2xl bg-slate-950 px-5 py-3 text-sm font-semibold text-white transition hover:bg-slate-800" @click="handleSearch">查询日志</button>
          <button type="button" class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" @click="resetFilters">重置筛选</button>
        </div>
      </section>

      <section class="glass-card p-6 sm:p-8">
        <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Log Stats</p>
        <h2 class="mt-2 text-2xl font-bold text-slate-900">日志统计摘要</h2>
        <div class="mt-6 grid gap-4 sm:grid-cols-3">
          <div class="rounded-2xl bg-slate-50 p-4"><p class="text-sm text-slate-500">日志总数</p><p class="mt-2 text-3xl font-bold text-slate-900">{{ stats.totalCount || 0 }}</p></div>
          <div class="rounded-2xl bg-slate-50 p-4"><p class="text-sm text-slate-500">成功日志</p><p class="mt-2 text-3xl font-bold text-emerald-600">{{ stats.successCount || 0 }}</p></div>
          <div class="rounded-2xl bg-slate-50 p-4"><p class="text-sm text-slate-500">失败日志</p><p class="mt-2 text-3xl font-bold text-red-500">{{ stats.failedCount || 0 }}</p></div>
        </div>
        <div class="mt-5 rounded-[24px] border border-slate-200 bg-white p-4">
          <p class="text-sm font-semibold text-slate-900">操作类型分布</p>
          <div class="mt-3 space-y-3">
            <div v-for="item in stats.items || []" :key="item.operation" class="flex items-center justify-between text-sm">
              <span class="font-medium text-slate-700">{{ item.operation }}</span>
              <span class="text-slate-500">{{ item.totalCount }} 次</span>
            </div>
            <p v-if="!stats.items?.length" class="text-sm text-slate-500">暂无统计数据</p>
          </div>
        </div>
      </section>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex items-center justify-between gap-4">
        <div><p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Log Table</p><h2 class="mt-2 text-2xl font-bold text-slate-900">日志列表</h2></div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">共 <span class="font-semibold text-slate-900">{{ total }}</span> 条日志</div>
      </div>
      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>
      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载日志...</div>
      <div v-else-if="logs.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无日志数据</div>
      <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
        <div class="hidden grid-cols-[0.9fr_1fr_0.8fr_0.8fr_0.8fr_1.4fr_1fr] gap-3 bg-slate-50 px-4 py-4 text-xs font-semibold uppercase tracking-[0.16em] text-slate-500 xl:grid">
          <span>模块</span><span>操作</span><span>用户</span><span>状态</span><span>耗时</span><span>消息</span><span>时间</span>
        </div>
        <div class="divide-y divide-slate-200 bg-white">
          <div v-for="log in logs" :key="log.id" class="grid gap-3 px-4 py-4 xl:grid-cols-[0.9fr_1fr_0.8fr_0.8fr_0.8fr_1.4fr_1fr] xl:items-center">
            <div class="text-sm font-semibold text-slate-900">{{ log.module || '-' }}</div>
            <div class="text-sm text-slate-600">{{ log.operation || '-' }}</div>
            <div class="text-sm text-slate-600">{{ log.username || '-' }}</div>
            <div><span class="rounded-full px-3 py-1 text-xs font-semibold" :class="log.status === 'SUCCESS' ? 'bg-emerald-50 text-emerald-600' : 'bg-red-50 text-red-500'">{{ log.status }}</span></div>
            <div class="text-sm text-slate-600">{{ log.durationMs }} ms</div>
            <div class="text-sm text-slate-600">{{ log.message || '-' }}</div>
            <div class="text-sm text-slate-600">{{ formatDateTime(log.createTime) }}</div>
          </div>
        </div>
      </div>

      <div v-if="totalPages > 1" class="mt-6 flex flex-col gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4 sm:flex-row sm:items-center sm:justify-between">
        <p class="text-sm text-slate-500">第 <span class="font-semibold text-slate-900">{{ filters.pageNum }}</span> / {{ totalPages }} 页，每页 {{ filters.pageSize }} 条</p>
        <div class="flex gap-2">
          <button type="button" class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50" :disabled="filters.pageNum === 1" @click="changePage(filters.pageNum - 1)">上一页</button>
          <button type="button" class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50" :disabled="filters.pageNum === totalPages" @click="changePage(filters.pageNum + 1)">下一页</button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import PageIntro from '../../components/PageIntro.vue'
import { fetchSystemLogs, fetchSystemLogStats } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 8, module: '', operation: '', status: '', username: '', startTime: '', endTime: '' })
const logs = ref([])
const total = ref(0)
const stats = ref({})
const loading = ref(false)
const errorMessage = ref('')
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadLogs()
loadStats()

async function loadLogs() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchSystemLogs(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载日志失败')
    logs.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载日志失败'
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  try {
    const response = await fetchSystemLogStats(buildParams(false))
    if (response.code === 200) {
      stats.value = response.data || {}
    }
  } catch {
    stats.value = {}
  }
}

function buildParams(includePagination = true) {
  return {
    ...(includePagination ? { pageNum: filters.pageNum, pageSize: filters.pageSize } : {}),
    ...(filters.module ? { module: filters.module } : {}),
    ...(filters.operation ? { operation: filters.operation } : {}),
    ...(filters.status ? { status: filters.status } : {}),
    ...(filters.username ? { username: filters.username } : {}),
    ...(filters.startTime ? { startTime: filters.startTime } : {}),
    ...(filters.endTime ? { endTime: filters.endTime } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  Promise.all([loadLogs(), loadStats()])
}

function resetFilters() {
  filters.pageNum = 1
  filters.module = ''
  filters.operation = ''
  filters.status = ''
  filters.username = ''
  filters.startTime = ''
  filters.endTime = ''
  Promise.all([loadLogs(), loadStats()])
}

function changePage(page) {
  filters.pageNum = page
  loadLogs()
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>
