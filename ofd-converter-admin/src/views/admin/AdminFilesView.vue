<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="文件管理" description="管理员可查看全量文件，按用户名、文件名和格式筛选，并执行删除操作。" />

    <section class="glass-card p-6 sm:p-8">
      <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-5">
        <label class="block xl:col-span-2">
          <span class="mb-2 block text-sm font-medium text-slate-700">关键字</span>
          <input v-model.trim="filters.keyword" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="原文件名 / 存储文件名" />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">用户名</span>
          <input v-model.trim="filters.username" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="上传用户" />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">格式</span>
          <input v-model.trim="filters.fileExt" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="如 pdf / ofd" />
        </label>
        <div class="flex items-end gap-3">
          <button type="button" class="flex-1 rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800" @click="handleSearch">查询</button>
          <button type="button" class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" @click="resetFilters">重置</button>
        </div>
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex items-center justify-between gap-4">
        <div>
          <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">File Table</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">全部文件</h2>
        </div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">共 <span class="font-semibold text-slate-900">{{ total }}</span> 个文件</div>
      </div>

      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>
      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载文件列表...</div>
      <div v-else-if="files.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无文件数据</div>
      <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
        <div class="hidden grid-cols-[1.5fr_0.9fr_0.8fr_0.9fr_1fr_0.8fr] gap-3 bg-slate-50 px-4 py-4 text-xs font-semibold uppercase tracking-[0.16em] text-slate-500 xl:grid">
          <span>文件名</span><span>用户名</span><span>格式</span><span>大小</span><span>上传时间</span><span>操作</span>
        </div>
        <div class="divide-y divide-slate-200 bg-white">
          <div v-for="file in files" :key="file.id" class="grid gap-3 px-4 py-4 xl:grid-cols-[1.5fr_0.9fr_0.8fr_0.9fr_1fr_0.8fr] xl:items-center">
            <div><p class="truncate font-semibold text-slate-900">{{ file.originalFileName }}</p><p class="mt-1 text-xs text-slate-500">ID: {{ file.id }}</p></div>
            <div class="text-sm text-slate-600">{{ file.username || '-' }}</div>
            <div class="text-sm text-slate-600">{{ file.fileExt?.toUpperCase() || '-' }}</div>
            <div class="text-sm text-slate-600">{{ formatFileSize(file.fileSize) }}</div>
            <div class="text-sm text-slate-600">{{ formatDateTime(file.createdTime) }}</div>
            <div class="flex flex-wrap gap-2">
              <button type="button" class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-red-200 hover:text-red-500" :disabled="deletingId === file.id" @click="handleDelete(file.id)">
                {{ deletingId === file.id ? '删除中...' : '删除' }}
              </button>
            </div>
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
import { deleteAdminFile, fetchAdminFiles } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 8, keyword: '', fileExt: '', username: '' })
const files = ref([])
const total = ref(0)
const loading = ref(false)
const deletingId = ref(null)
const errorMessage = ref('')
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadFiles()

async function loadFiles() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchAdminFiles(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载文件失败')
    files.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载文件失败'
  } finally {
    loading.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.keyword ? { keyword: filters.keyword } : {}),
    ...(filters.fileExt ? { fileExt: filters.fileExt.toLowerCase() } : {}),
    ...(filters.username ? { username: filters.username } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadFiles()
}

function resetFilters() {
  filters.pageNum = 1
  filters.keyword = ''
  filters.fileExt = ''
  filters.username = ''
  loadFiles()
}

function changePage(page) {
  filters.pageNum = page
  loadFiles()
}

async function handleDelete(id) {
  deletingId.value = id
  try {
    const response = await deleteAdminFile(id)
    if (response.code !== 200) throw new Error(response.message || '删除文件失败')
    await loadFiles()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '删除文件失败'
  } finally {
    deletingId.value = null
  }
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatFileSize(size) {
  const value = Number(size || 0)
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  if (value < 1024 * 1024 * 1024) return `${(value / (1024 * 1024)).toFixed(1)} MB`
  return `${(value / (1024 * 1024 * 1024)).toFixed(2)} GB`
}
</script>
