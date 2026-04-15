<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Tasks"
      title="转换任务"
      description="支持从已上传文件中创建文档转换任务，并实时查看任务状态、失败原因与结果下载入口。页面已联调真实后端任务接口，适合毕业设计答辩演示。"
    />

    <section class="grid gap-6 xl:grid-cols-[0.9fr_1.1fr]">
      <section class="glass-card p-6 sm:p-8">
        <div class="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Task Creator</p>
            <h2 class="mt-2 text-2xl font-bold text-slate-900">创建转换任务</h2>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              先选择一个已上传文件，再指定目标格式，系统会进入异步转换流程。
            </p>
          </div>
          <button
            type="button"
            class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600"
            :disabled="loadingFiles"
            @click="loadFiles"
          >
            {{ loadingFiles ? '刷新文件中...' : '刷新文件列表' }}
          </button>
        </div>

        <form class="mt-6 space-y-5" @submit.prevent="handleCreateTask">
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">选择已上传文件</span>
            <select
              v-model="taskForm.sourceFileId"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
            >
              <option value="">请选择文件</option>
              <option v-for="file in sourceFiles" :key="file.id" :value="String(file.id)">
                {{ file.originalFileName }} · {{ file.fileExt?.toUpperCase() }}
              </option>
            </select>
          </label>

          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">目标格式</span>
            <select
              v-model="taskForm.targetFormat"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
            >
              <option value="">请选择目标格式</option>
              <option v-for="format in targetFormats" :key="format.value" :value="format.value">
                {{ format.label }}
              </option>
            </select>
          </label>

          <div v-if="createError" class="rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
            {{ createError }}
          </div>
          <div v-if="createSuccess" class="rounded-2xl border border-emerald-100 bg-emerald-50 px-4 py-3 text-sm text-emerald-600">
            {{ createSuccess }}
          </div>

          <button
            type="submit"
            class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="creatingTask || !sourceFiles.length"
          >
            {{ creatingTask ? '创建中...' : '创建转换任务' }}
          </button>
        </form>

        <div class="mt-8 rounded-[28px] border border-slate-200 bg-slate-50/80 p-5">
          <p class="text-sm font-semibold text-slate-900">当前可用文件</p>
          <p class="mt-2 text-sm text-slate-500">
            共 {{ sourceFiles.length }} 个，可作为转换任务的源文件。普通用户只会读取自己的上传文件。
          </p>
        </div>
      </section>

      <section class="glass-card p-6 sm:p-8">
        <div class="flex flex-col gap-3 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Task Monitor</p>
            <h2 class="mt-2 text-2xl font-bold text-slate-900">任务列表</h2>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              支持按状态筛选，使用真实后端任务数据，并在前端做分页展示。
            </p>
          </div>
          <div class="flex flex-wrap gap-3">
            <select
              v-model="statusFilter"
              class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              @change="loadTasks"
            >
              <option value="">全部状态</option>
              <option value="WAITING">WAITING</option>
              <option value="PROCESSING">PROCESSING</option>
              <option value="SUCCESS">SUCCESS</option>
              <option value="FAILED">FAILED</option>
            </select>
            <button
              type="button"
              class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600"
              :disabled="loadingTasks"
              @click="loadTasks"
            >
              {{ loadingTasks ? '刷新中...' : '刷新任务' }}
            </button>
          </div>
        </div>

        <div v-if="loadingTasks" class="mt-8 rounded-3xl bg-slate-50 px-6 py-10 text-center text-sm text-slate-500">
          正在加载任务列表...
        </div>

        <div v-else-if="pagedTasks.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center">
          <p class="text-lg font-semibold text-slate-900">暂无任务</p>
          <p class="mt-3 text-sm leading-7 text-slate-500">创建任务后，这里会实时展示任务状态、失败原因和结果文件下载入口。</p>
        </div>

        <div v-else class="mt-6 space-y-4">
          <article
            v-for="task in pagedTasks"
            :key="task.id"
            class="rounded-[28px] border border-slate-200 bg-white p-5 shadow-[0_10px_24px_rgba(15,23,42,0.04)]"
          >
            <div class="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
              <div class="min-w-0 flex-1">
                <div class="flex flex-wrap items-center gap-3">
                  <h3 class="text-base font-bold text-slate-900">任务 #{{ task.id }}</h3>
                  <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="taskStatusClass(task.taskStatus)">
                    {{ task.taskStatus }}
                  </span>
                </div>
                <p class="mt-3 truncate text-sm font-semibold text-slate-800">{{ task.sourceFileName || '未知文件' }}</p>
                <div class="mt-3 grid gap-3 text-sm text-slate-500 sm:grid-cols-2 xl:grid-cols-4">
                  <p>源格式：<span class="font-medium text-slate-700">{{ task.sourceFormat?.toUpperCase() || '-' }}</span></p>
                  <p>目标格式：<span class="font-medium text-slate-700">{{ task.targetFormat?.toUpperCase() || '-' }}</span></p>
                  <p>创建时间：<span class="font-medium text-slate-700">{{ formatDateTime(task.submitTime) }}</span></p>
                  <p>完成时间：<span class="font-medium text-slate-700">{{ formatDateTime(task.finishTime) }}</span></p>
                </div>
                <p v-if="task.failReason" class="mt-4 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
                  失败原因：{{ task.failReason }}
                </p>
              </div>

              <div class="flex flex-wrap gap-2 lg:justify-end">
                <button
                  type="button"
                  class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600"
                  :disabled="refreshingTaskId === task.id"
                  @click="refreshTask(task.id)"
                >
                  {{ refreshingTaskId === task.id ? '刷新中...' : '刷新状态' }}
                </button>
                <button
                  v-if="task.taskStatus === 'SUCCESS' && task.resultFileId"
                  type="button"
                  class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-emerald-300 hover:text-emerald-600"
                  :disabled="downloadingTaskId === task.id"
                  @click="handleDownloadResult(task)"
                >
                  {{ downloadingTaskId === task.id ? '下载中...' : '下载结果' }}
                </button>
              </div>
            </div>
          </article>

          <div class="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4 sm:flex-row sm:items-center sm:justify-between">
            <p class="text-sm text-slate-500">
              第 <span class="font-semibold text-slate-900">{{ currentPage }}</span> / {{ totalPages }} 页，共 {{ filteredTasks.length }} 条任务
            </p>
            <div class="flex gap-2">
              <button
                type="button"
                class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
                :disabled="currentPage === 1"
                @click="currentPage -= 1"
              >
                上一页
              </button>
              <button
                type="button"
                class="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
                :disabled="currentPage === totalPages"
                @click="currentPage += 1"
              >
                下一页
              </button>
            </div>
          </div>
        </div>
      </section>
    </section>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { fetchFileList, downloadFile } from '../api/file'
import { createTask, fetchTaskDetail, fetchTaskList } from '../api/task'
import PageIntro from '../components/PageIntro.vue'

const pageSize = 6
const sourceFiles = ref([])
const tasks = ref([])
const loadingFiles = ref(false)
const loadingTasks = ref(false)
const creatingTask = ref(false)
const refreshingTaskId = ref(null)
const downloadingTaskId = ref(null)
const createError = ref('')
const createSuccess = ref('')
const statusFilter = ref('')
const currentPage = ref(1)

const taskForm = reactive({
  sourceFileId: '',
  targetFormat: '',
})
let pollTimer = null

const targetFormats = [
  { label: 'OFD', value: 'ofd' },
  { label: 'PDF', value: 'pdf' },
  { label: 'TXT', value: 'txt' },
  { label: 'Word', value: 'docx' },
  { label: 'Excel', value: 'xlsx' },
  { label: 'PNG', value: 'png' },
  { label: 'JPG', value: 'jpg' },
]

const filteredTasks = computed(() => tasks.value)
const hasActiveTasks = computed(() => tasks.value.some((task) => ['WAITING', 'PROCESSING'].includes(task.taskStatus)))
const totalPages = computed(() => Math.max(1, Math.ceil(filteredTasks.value.length / pageSize)))
const pagedTasks = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredTasks.value.slice(start, start + pageSize)
})

onMounted(async () => {
  await Promise.all([loadFiles(), loadTasks()])
  startPolling()
})

onBeforeUnmount(() => {
  stopPolling()
})

async function loadFiles() {
  loadingFiles.value = true
  try {
    const response = await fetchFileList()
    sourceFiles.value = response.code === 200 ? response.data || [] : []
  } finally {
    loadingFiles.value = false
  }
}

async function loadTasks(options = {}) {
  const { preservePage = false, silent = false } = options
  if (!silent) {
    loadingTasks.value = true
  }
  try {
    const params = statusFilter.value ? { taskStatus: statusFilter.value } : {}
    const response = await fetchTaskList(params)
    tasks.value = response.code === 200 ? response.data || [] : []
    if (!preservePage) {
      currentPage.value = 1
    } else if (currentPage.value > totalPages.value) {
      currentPage.value = totalPages.value
    }
  } finally {
    if (!silent) {
      loadingTasks.value = false
    }
  }
}

async function handleCreateTask() {
  if (!taskForm.sourceFileId || !taskForm.targetFormat) {
    createError.value = '请选择源文件和目标格式'
    return
  }

  creatingTask.value = true
  createError.value = ''
  createSuccess.value = ''

  try {
    const response = await createTask({
      sourceFileId: Number(taskForm.sourceFileId),
      targetFormat: taskForm.targetFormat,
    })

    if (response.code !== 200) {
      throw new Error(response.message || '创建任务失败')
    }

    const result = response.data || {}
    if (result.batch) {
      createSuccess.value = `批量任务已提交，成功创建 ${result.createdCount || 0} 个任务，跳过 ${result.skippedCount || 0} 个文件。`
    } else {
      createSuccess.value = '任务创建成功，系统已进入异步处理流程。'
    }

    taskForm.sourceFileId = ''
    taskForm.targetFormat = ''
    await loadTasks()
  } catch (error) {
    createError.value = error?.response?.data?.message || error?.message || '创建任务失败'
  } finally {
    creatingTask.value = false
  }
}

async function refreshTask(taskId) {
  refreshingTaskId.value = taskId

  try {
    const response = await fetchTaskDetail(taskId)
    if (response.code === 200 && response.data) {
      const index = tasks.value.findIndex((item) => item.id === taskId)
      if (index > -1) {
        tasks.value[index] = response.data
      }
    }
  } finally {
    refreshingTaskId.value = null
  }
}

async function handleDownloadResult(task) {
  if (!task.resultFileId) {
    return
  }

  downloadingTaskId.value = task.id

  try {
    const blob = await downloadFile(task.resultFileId)
    const objectUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = task.resultFileName || `${task.sourceFileName || 'result'}.${task.targetFormat || 'file'}`
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(objectUrl)
  } finally {
    downloadingTaskId.value = null
  }
}

function taskStatusClass(status) {
  return {
    WAITING: 'bg-amber-50 text-amber-600',
    PROCESSING: 'bg-blue-50 text-blue-600',
    SUCCESS: 'bg-emerald-50 text-emerald-600',
    FAILED: 'bg-red-50 text-red-500',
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

function startPolling() {
  stopPolling()
  pollTimer = window.setInterval(async () => {
    if (document.hidden || !hasActiveTasks.value) {
      return
    }
    await loadTasks({ preservePage: true, silent: true })
  }, 5000)
}

function stopPolling() {
  if (pollTimer) {
    window.clearInterval(pollTimer)
    pollTimer = null
  }
}
</script>
