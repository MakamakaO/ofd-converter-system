<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Records"
      title="转换记录"
      description="展示用户历史转换记录，支持按时间范围和格式筛选，并可对个人记录执行删除与结果下载操作。页面直接联调真实后端记录接口。"
    />

    <section class="glass-card p-6 sm:p-8">
      <div class="flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">History Filters</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">筛选条件</h2>
          <p class="mt-2 text-sm leading-7 text-slate-500">
            支持按原始格式、目标格式和转换时间筛选，适合展示文档转换系统的历史数据能力。
          </p>
        </div>
        <div class="flex flex-wrap gap-3">
          <button
            type="button"
            class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600"
            :disabled="loading"
            @click="loadRecords"
          >
            {{ loading ? '刷新中...' : '刷新列表' }}
          </button>
          <button
            type="button"
            class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-500 transition hover:border-slate-300 hover:text-slate-700"
            @click="resetFilters"
          >
            重置筛选
          </button>
        </div>
      </div>

      <div class="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-5">
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">原始格式</span>
          <select
            v-model="filters.sourceFormat"
            class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
          >
            <option value="">全部格式</option>
            <option v-for="item in formatOptions" :key="`source-${item}`" :value="item">{{ item.toUpperCase() }}</option>
          </select>
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">目标格式</span>
          <select
            v-model="filters.targetFormat"
            class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
          >
            <option value="">全部格式</option>
            <option v-for="item in formatOptions" :key="`target-${item}`" :value="item">{{ item.toUpperCase() }}</option>
          </select>
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">开始日期</span>
          <input
            v-model="filters.startTime"
            type="date"
            class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
          />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">结束日期</span>
          <input
            v-model="filters.endTime"
            type="date"
            class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
          />
        </label>
        <div class="flex items-end">
          <button
            type="button"
            class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800"
            @click="handleSearch"
          >
            查询记录
          </button>
        </div>
      </div>

      <div v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
        {{ errorMessage }}
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Record Table</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">历史转换记录</h2>
          <p class="mt-2 text-sm leading-7 text-slate-500">
            当前展示后端真实分页数据，删除记录后会自动刷新列表。
          </p>
        </div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">
          共 <span class="font-semibold text-slate-900">{{ total }}</span> 条记录
        </div>
      </div>

      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">
        正在加载转换记录...
      </div>

      <div v-else-if="records.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center">
        <p class="text-lg font-semibold text-slate-900">暂无转换记录</p>
        <p class="mt-3 text-sm leading-7 text-slate-500">完成任务转换后，记录会在这里展示，支持时间与格式筛选。</p>
      </div>

      <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
        <div class="hidden grid-cols-[1.8fr_0.8fr_0.8fr_1fr_0.8fr_0.8fr_1fr] gap-4 bg-slate-50 px-5 py-4 text-xs font-semibold uppercase tracking-[0.18em] text-slate-500 xl:grid">
          <span>文件名称</span>
          <span>原始格式</span>
          <span>目标格式</span>
          <span>转换时间</span>
          <span>状态</span>
          <span>文件大小</span>
          <span>操作</span>
        </div>

        <div class="divide-y divide-slate-200 bg-white">
          <div
            v-for="record in records"
            :key="record.id"
            class="grid gap-4 px-5 py-5 xl:grid-cols-[1.8fr_0.8fr_0.8fr_1fr_0.8fr_0.8fr_1fr] xl:items-center"
          >
            <div>
              <p class="truncate text-sm font-semibold text-slate-900">{{ record.fileName }}</p>
              <p class="mt-1 text-xs text-slate-500">记录ID：{{ record.id }}</p>
            </div>
            <div class="text-sm text-slate-600">{{ record.sourceFormat?.toUpperCase() || '-' }}</div>
            <div class="text-sm text-slate-600">{{ record.targetFormat?.toUpperCase() || '-' }}</div>
            <div class="text-sm text-slate-600">{{ formatDateTime(record.convertedTime) }}</div>
            <div>
              <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="statusClass(record.taskStatus)">
                {{ record.taskStatus }}
              </span>
            </div>
            <div class="text-sm text-slate-600">{{ formatFileSize(record.resultFileSize || record.sourceFileSize) }}</div>
            <div class="flex flex-wrap gap-2">
              <button
                v-if="record.downloadLink"
                type="button"
                class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600"
                :disabled="downloadingId === record.id"
                @click="handleDownload(record)"
              >
                {{ downloadingId === record.id ? '下载中...' : '下载' }}
              </button>
              <button
                type="button"
                class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-red-200 hover:text-red-500"
                :disabled="deletingId === record.id"
                @click="handleDelete(record.id)"
              >
                {{ deletingId === record.id ? '删除中...' : '删除' }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="totalPages > 1" class="mt-6 flex flex-col gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4 sm:flex-row sm:items-center sm:justify-between">
        <p class="text-sm text-slate-500">
          第 <span class="font-semibold text-slate-900">{{ filters.pageNum }}</span> / {{ totalPages }} 页，每页 {{ filters.pageSize }} 条
        </p>
        <div class="flex gap-2">
          <button
            type="button"
            class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
            :disabled="filters.pageNum === 1"
            @click="changePage(filters.pageNum - 1)"
          >
            上一页
          </button>
          <button
            type="button"
            class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
            :disabled="filters.pageNum === totalPages"
            @click="changePage(filters.pageNum + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { deleteRecord, downloadRecordFile, fetchRecordList } from '../api/record'
import PageIntro from '../components/PageIntro.vue'

const formatOptions = ['ofd', 'pdf', 'txt', 'doc', 'docx', 'xls', 'xlsx', 'png', 'jpg', 'jpeg']

const filters = reactive({
  pageNum: 1,
  pageSize: 8,
  sourceFormat: '',
  targetFormat: '',
  startTime: '',
  endTime: '',
})

const records = ref([])
const total = ref(0)
const loading = ref(false)
const errorMessage = ref('')
const deletingId = ref(null)
const downloadingId = ref(null)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadRecords()

async function loadRecords() {
  loading.value = true
  errorMessage.value = ''

  try {
    const response = await fetchRecordList(buildParams())
    if (response.code !== 200) {
      throw new Error(response.message || '加载记录失败')
    }

    records.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载记录失败'
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.sourceFormat ? { sourceFormat: filters.sourceFormat } : {}),
    ...(filters.targetFormat ? { targetFormat: filters.targetFormat } : {}),
    ...(filters.startTime ? { startTime: filters.startTime } : {}),
    ...(filters.endTime ? { endTime: filters.endTime } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadRecords()
}

function resetFilters() {
  filters.pageNum = 1
  filters.pageSize = 8
  filters.sourceFormat = ''
  filters.targetFormat = ''
  filters.startTime = ''
  filters.endTime = ''
  loadRecords()
}

function changePage(pageNum) {
  filters.pageNum = pageNum
  loadRecords()
}

async function handleDelete(id) {
  deletingId.value = id
  errorMessage.value = ''

  try {
    const response = await deleteRecord(id)
    if (response.code !== 200) {
      throw new Error(response.message || '删除记录失败')
    }

    await loadRecords()
    if (records.value.length === 0 && filters.pageNum > 1) {
      filters.pageNum -= 1
      await loadRecords()
    }
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '删除记录失败'
  } finally {
    deletingId.value = null
  }
}

async function handleDownload(record) {
  if (!record.downloadLink) {
    return
  }

  downloadingId.value = record.id
  errorMessage.value = ''

  try {
    const blob = await downloadRecordFile(record.downloadLink)
    const objectUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = buildDownloadName(record)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(objectUrl)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '下载失败'
  } finally {
    downloadingId.value = null
  }
}

function buildDownloadName(record) {
  if (!record.fileName) {
    return `record-${record.id}.${record.targetFormat || 'file'}`
  }
  return record.fileName
}

function statusClass(status) {
  return {
    SUCCESS: 'bg-emerald-50 text-emerald-600',
    FAILED: 'bg-red-50 text-red-500',
    WAITING: 'bg-amber-50 text-amber-600',
    PROCESSING: 'bg-blue-50 text-blue-600',
  }[status] || 'bg-slate-100 text-slate-500'
}

function formatDateTime(value) {
  if (!value) {
    return '-'
  }

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatFileSize(size) {
  if (!size && size !== 0) {
    return '-'
  }
  if (size < 1024) {
    return `${size} B`
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`
  }
  if (size < 1024 * 1024 * 1024) {
    return `${(size / (1024 * 1024)).toFixed(1)} MB`
  }
  return `${(size / (1024 * 1024 * 1024)).toFixed(1)} GB`
}
</script>
