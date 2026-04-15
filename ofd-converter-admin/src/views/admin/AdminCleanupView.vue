<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="清理任务" description="支持管理员手动执行过期文件与转换记录清理，并查看每次清理任务的执行结果、耗时和失败情况。">
      <template #extra>
        <button
          type="button"
          class="rounded-2xl bg-slate-950 px-5 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
          :disabled="executing"
          @click="handleExecuteCleanup"
        >
          {{ executing ? '正在执行...' : '立即执行清理' }}
        </button>
      </template>
    </PageIntro>

    <section class="grid gap-4 md:grid-cols-4">
      <div class="glass-card p-6">
        <p class="text-sm text-slate-500">执行总数</p>
        <p class="mt-3 text-3xl font-bold text-slate-900">{{ total }}</p>
      </div>
      <div class="glass-card p-6">
        <p class="text-sm text-slate-500">最近清理文件</p>
        <p class="mt-3 text-3xl font-bold text-blue-600">{{ latestLog?.cleanedFileCount ?? 0 }}</p>
      </div>
      <div class="glass-card p-6">
        <p class="text-sm text-slate-500">最近清理记录</p>
        <p class="mt-3 text-3xl font-bold text-emerald-600">{{ latestLog?.cleanedRecordCount ?? 0 }}</p>
      </div>
      <div class="glass-card p-6">
        <p class="text-sm text-slate-500">最近失败文件</p>
        <p class="mt-3 text-3xl font-bold text-red-500">{{ latestLog?.failedFileCount ?? 0 }}</p>
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">触发方式</span>
          <select v-model="filters.triggerType" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
            <option value="">全部方式</option>
            <option value="MANUAL">MANUAL</option>
            <option value="SCHEDULED">SCHEDULED</option>
          </select>
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">执行状态</span>
          <select v-model="filters.status" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
            <option value="">全部状态</option>
            <option value="SUCCESS">SUCCESS</option>
            <option value="FAILED">FAILED</option>
          </select>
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
        <button type="button" class="rounded-2xl bg-slate-950 px-5 py-3 text-sm font-semibold text-white transition hover:bg-slate-800" @click="handleSearch">查询记录</button>
        <button type="button" class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" @click="resetFilters">重置筛选</button>
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex items-center justify-between gap-4">
        <div>
          <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Cleanup Records</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">执行记录列表</h2>
        </div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">
          共 <span class="font-semibold text-slate-900">{{ total }}</span> 条记录
        </div>
      </div>

      <p v-if="successMessage" class="mt-5 rounded-2xl border border-emerald-100 bg-emerald-50 px-4 py-3 text-sm text-emerald-600">{{ successMessage }}</p>
      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>

      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载清理记录...</div>
      <div v-else-if="logs.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无清理执行记录</div>
      <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
        <div class="hidden grid-cols-[0.9fr_0.9fr_1fr_0.9fr_0.9fr_0.9fr_1.3fr_1fr] gap-3 bg-slate-50 px-4 py-4 text-xs font-semibold uppercase tracking-[0.16em] text-slate-500 xl:grid">
          <span>触发方式</span><span>执行人</span><span>保留策略</span><span>文件清理</span><span>记录清理</span><span>失败文件</span><span>结果说明</span><span>执行时间</span>
        </div>
        <div class="divide-y divide-slate-200 bg-white">
          <div v-for="log in logs" :key="log.id" class="grid gap-3 px-4 py-4 xl:grid-cols-[0.9fr_0.9fr_1fr_0.9fr_0.9fr_0.9fr_1.3fr_1fr] xl:items-center">
            <div>
              <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="log.triggerType === 'MANUAL' ? 'bg-blue-50 text-blue-600' : 'bg-slate-100 text-slate-600'">
                {{ log.triggerType }}
              </span>
            </div>
            <div class="text-sm text-slate-600">{{ log.triggerUsername || 'system' }}</div>
            <div class="text-sm text-slate-600">保留 {{ log.retentionDays }} 天<br><span class="text-xs text-slate-400">截止 {{ formatDateTime(log.expireBefore) }}</span></div>
            <div class="text-sm font-semibold text-blue-600">{{ log.cleanedFileCount }}</div>
            <div class="text-sm font-semibold text-emerald-600">{{ log.cleanedRecordCount }}</div>
            <div class="text-sm font-semibold text-red-500">{{ log.failedFileCount }}</div>
            <div class="text-sm text-slate-600">
              <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="statusClass(log.status)">{{ log.status }}</span>
              <p class="mt-2">{{ log.message || '-' }}</p>
            </div>
            <div class="text-sm text-slate-600">{{ formatDateTime(log.finishTime || log.createTime) }}<br><span class="text-xs text-slate-400">{{ log.durationMs }} ms</span></div>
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
import { executeCleanup, fetchCleanupLogs } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 8, triggerType: '', status: '', startTime: '', endTime: '' })
const logs = ref([])
const total = ref(0)
const loading = ref(false)
const executing = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))
const latestLog = computed(() => logs.value[0] || null)

loadLogs()

async function loadLogs() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchCleanupLogs(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载清理记录失败')
    logs.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载清理记录失败'
  } finally {
    loading.value = false
  }
}

async function handleExecuteCleanup() {
  executing.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const response = await executeCleanup()
    if (response.code !== 200) throw new Error(response.message || '执行清理失败')
    successMessage.value = `清理已完成：文件 ${response.data?.cleanedFileCount ?? 0} 个，记录 ${response.data?.cleanedRecordCount ?? 0} 条，失败文件 ${response.data?.failedFileCount ?? 0} 个。`
    filters.pageNum = 1
    await loadLogs()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '执行清理失败'
  } finally {
    executing.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.triggerType ? { triggerType: filters.triggerType } : {}),
    ...(filters.status ? { status: filters.status } : {}),
    ...(filters.startTime ? { startTime: filters.startTime } : {}),
    ...(filters.endTime ? { endTime: filters.endTime } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadLogs()
}

function resetFilters() {
  filters.pageNum = 1
  filters.triggerType = ''
  filters.status = ''
  filters.startTime = ''
  filters.endTime = ''
  loadLogs()
}

function changePage(page) {
  filters.pageNum = page
  loadLogs()
}

function statusClass(status) {
  return status === 'SUCCESS' ? 'bg-emerald-50 text-emerald-600' : 'bg-red-50 text-red-500'
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>
