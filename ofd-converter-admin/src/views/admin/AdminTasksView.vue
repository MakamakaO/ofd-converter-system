<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="任务管理" description="管理员可查看全量转换任务，按状态、用户名、格式和任务号筛选，并查看失败原因。" />

    <section class="glass-card p-6 sm:p-8">
      <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-6">
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">任务状态</span>
          <select v-model="filters.taskStatus" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
            <option value="">全部状态</option>
            <option value="WAITING">WAITING</option>
            <option value="PROCESSING">PROCESSING</option>
            <option value="SUCCESS">SUCCESS</option>
            <option value="FAILED">FAILED</option>
          </select>
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">用户名</span>
          <input v-model.trim="filters.username" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="用户账号" />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">任务号</span>
          <input v-model.trim="filters.taskNo" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="TASK..." />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">源格式</span>
          <input v-model.trim="filters.sourceFormat" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="如 pdf" />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">目标格式</span>
          <input v-model.trim="filters.targetFormat" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="如 ofd" />
        </label>
        <div class="flex items-end gap-3">
          <button type="button" class="flex-1 rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800" @click="handleSearch">查询</button>
          <button type="button" class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" @click="resetFilters">重置</button>
        </div>
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex items-center justify-between gap-4">
        <div><p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Task Table</p><h2 class="mt-2 text-2xl font-bold text-slate-900">全量任务</h2></div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">共 <span class="font-semibold text-slate-900">{{ total }}</span> 条任务</div>
      </div>
      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>
      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载任务列表...</div>
      <div v-else-if="tasks.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无任务数据</div>
      <div v-else class="mt-6 space-y-4">
        <article v-for="task in tasks" :key="task.id" class="rounded-[28px] border border-slate-200 bg-white p-5 shadow-[0_10px_24px_rgba(15,23,42,0.04)]">
          <div class="flex flex-col gap-4 xl:flex-row xl:items-start xl:justify-between">
            <div class="min-w-0 flex-1">
              <div class="flex flex-wrap items-center gap-3">
                <h3 class="text-base font-bold text-slate-900">{{ task.taskNo }}</h3>
                <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="statusClass(task.taskStatus)">{{ task.taskStatus }}</span>
              </div>
              <p class="mt-3 text-sm font-semibold text-slate-800">{{ task.username || '-' }} · {{ task.sourceFileName || '未知文件' }}</p>
              <div class="mt-3 grid gap-3 text-sm text-slate-500 sm:grid-cols-2 xl:grid-cols-4">
                <p>源格式：<span class="font-medium text-slate-700">{{ task.sourceFormat?.toUpperCase() || '-' }}</span></p>
                <p>目标格式：<span class="font-medium text-slate-700">{{ task.targetFormat?.toUpperCase() || '-' }}</span></p>
                <p>创建时间：<span class="font-medium text-slate-700">{{ formatDateTime(task.submitTime) }}</span></p>
                <p>完成时间：<span class="font-medium text-slate-700">{{ formatDateTime(task.finishTime) }}</span></p>
              </div>
              <p v-if="task.failReason" class="mt-4 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">失败原因：{{ task.failReason }}</p>
            </div>
          </div>
        </article>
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
import { fetchAdminTasks } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 6, taskStatus: '', sourceFormat: '', targetFormat: '', username: '', taskNo: '' })
const tasks = ref([])
const total = ref(0)
const loading = ref(false)
const errorMessage = ref('')
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadTasks()

async function loadTasks() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchAdminTasks(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载任务失败')
    tasks.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载任务失败'
  } finally {
    loading.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.taskStatus ? { taskStatus: filters.taskStatus } : {}),
    ...(filters.sourceFormat ? { sourceFormat: filters.sourceFormat.toLowerCase() } : {}),
    ...(filters.targetFormat ? { targetFormat: filters.targetFormat.toLowerCase() } : {}),
    ...(filters.username ? { username: filters.username } : {}),
    ...(filters.taskNo ? { taskNo: filters.taskNo } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadTasks()
}

function resetFilters() {
  filters.pageNum = 1
  filters.taskStatus = ''
  filters.sourceFormat = ''
  filters.targetFormat = ''
  filters.username = ''
  filters.taskNo = ''
  loadTasks()
}

function changePage(page) {
  filters.pageNum = page
  loadTasks()
}

function statusClass(status) {
  return {
    WAITING: 'bg-amber-50 text-amber-600',
    PROCESSING: 'bg-blue-50 text-blue-600',
    SUCCESS: 'bg-emerald-50 text-emerald-600',
    FAILED: 'bg-red-50 text-red-500',
  }[status] || 'bg-slate-100 text-slate-500'
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>
