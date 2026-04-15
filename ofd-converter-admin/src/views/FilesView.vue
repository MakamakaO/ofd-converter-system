<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Files"
      title="文件管理"
      description="支持普通用户上传个人文件、批量提交转换源文件，并直接查看自己的文件列表。当前已联调真实后端接口，支持上传、删除、下载和列表刷新。"
    />

    <section class="grid gap-6 xl:grid-cols-[1.05fr_0.95fr]">
      <section class="glass-card p-6 sm:p-8">
        <div class="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Upload Center</p>
            <h2 class="mt-2 text-2xl font-bold text-slate-900">文件上传</h2>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              支持 ofd、pdf、txt、doc、docx、xls、xlsx、png、jpg、jpeg、zip，可多选批量上传。
            </p>
          </div>
          <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">
            已选择 <span class="font-semibold text-slate-900">{{ uploadQueue.length }}</span> 个文件
          </div>
        </div>

        <div
          class="mt-6 rounded-[28px] border-2 border-dashed transition"
          :class="isDragging ? 'border-blue-400 bg-blue-50/80' : 'border-slate-200 bg-slate-50/70'"
          @dragover.prevent="isDragging = true"
          @dragleave.prevent="isDragging = false"
          @drop.prevent="handleDrop"
        >
          <div class="flex flex-col items-center px-6 py-12 text-center">
            <div class="flex h-16 w-16 items-center justify-center rounded-3xl bg-white text-blue-600 shadow-[0_12px_30px_rgba(37,99,235,0.12)]">
              <svg viewBox="0 0 24 24" fill="none" class="h-8 w-8">
                <path d="M12 16V5m0 0-4 4m4-4 4 4M5 16.5v1A1.5 1.5 0 0 0 6.5 19h11a1.5 1.5 0 0 0 1.5-1.5v-1" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </div>
            <p class="mt-5 text-lg font-semibold text-slate-900">拖拽文件到此处，或点击按钮选择文件</p>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              适合毕业设计展示的批量上传入口，zip 文件也可直接上传并在列表中管理。
            </p>
            <div class="mt-6 flex flex-wrap justify-center gap-3">
              <label class="cursor-pointer rounded-2xl bg-blue-600 px-5 py-3 text-sm font-semibold text-white shadow-lg shadow-blue-600/20 transition hover:bg-blue-700">
                选择文件
                <input class="hidden" type="file" multiple @change="handleFileSelect" />
              </label>
              <button
                type="button"
                class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-60"
                :disabled="uploadQueue.length === 0 || uploading"
                @click="uploadAll"
              >
                {{ uploading ? '上传中...' : '开始上传' }}
              </button>
              <button
                type="button"
                class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-500 transition hover:border-slate-300 hover:text-slate-700 disabled:cursor-not-allowed disabled:opacity-60"
                :disabled="uploadQueue.length === 0 || uploading"
                @click="clearQueue"
              >
                清空队列
              </button>
            </div>
          </div>
        </div>

        <div v-if="uploadError" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
          {{ uploadError }}
        </div>

        <div v-if="uploadQueue.length" class="mt-6 space-y-3">
          <div
            v-for="item in uploadQueue"
            :key="item.uid"
            class="rounded-2xl border border-slate-200 bg-white px-4 py-4"
          >
            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="min-w-0">
                <p class="truncate text-sm font-semibold text-slate-900">{{ item.file.name }}</p>
                <p class="mt-1 text-xs text-slate-500">
                  {{ formatFileSize(item.file.size) }} · {{ getFileExtension(item.file.name).toUpperCase() || '未知类型' }}
                </p>
              </div>
              <div class="flex items-center gap-3">
                <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="statusClassMap[item.status]">
                  {{ statusTextMap[item.status] }}
                </span>
                <span class="w-12 text-right text-sm font-semibold text-slate-600">{{ item.progress }}%</span>
              </div>
            </div>
            <div class="mt-3 h-2 overflow-hidden rounded-full bg-slate-100">
              <div class="h-full rounded-full bg-blue-600 transition-all duration-300" :style="{ width: `${item.progress}%` }" />
            </div>
            <p v-if="item.message" class="mt-3 text-sm text-red-500">{{ item.message }}</p>
          </div>
        </div>
      </section>

      <section class="glass-card p-6 sm:p-8">
        <div class="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">File Assets</p>
            <h2 class="mt-2 text-2xl font-bold text-slate-900">文件列表</h2>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              文件列表直接读取后端真实数据。普通用户只会看到自己的文件，管理员后续可在后台页面查看全量文件。
            </p>
          </div>
          <div class="flex flex-wrap gap-3">
            <select
              v-model="fileExtFilter"
              class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              @change="loadFiles"
            >
              <option value="">全部类型</option>
              <option v-for="ext in supportedTypes" :key="ext" :value="ext">{{ ext.toUpperCase() }}</option>
            </select>
            <button
              type="button"
              class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600"
              :disabled="loadingFiles"
              @click="loadFiles"
            >
              {{ loadingFiles ? '刷新中...' : '刷新列表' }}
            </button>
          </div>
        </div>

        <div v-if="loadingFiles" class="mt-8 rounded-3xl bg-slate-50 px-6 py-10 text-center text-sm text-slate-500">
          正在加载文件列表...
        </div>

        <div v-else-if="files.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center">
          <p class="text-lg font-semibold text-slate-900">暂无文件</p>
          <p class="mt-3 text-sm leading-7 text-slate-500">上传成功后，文件会立即显示在这里，并支持下载与删除。</p>
        </div>

        <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
          <div class="hidden grid-cols-[2fr_0.8fr_0.8fr_1fr_0.8fr_1fr] gap-4 bg-slate-50 px-5 py-4 text-xs font-semibold uppercase tracking-[0.18em] text-slate-500 lg:grid">
            <span>文件名</span>
            <span>类型</span>
            <span>大小</span>
            <span>上传时间</span>
            <span>状态</span>
            <span>操作</span>
          </div>

          <div class="divide-y divide-slate-200 bg-white">
            <div
              v-for="file in files"
              :key="file.id"
              class="grid gap-4 px-5 py-5 lg:grid-cols-[2fr_0.8fr_0.8fr_1fr_0.8fr_1fr] lg:items-center"
            >
              <div>
                <p class="truncate text-sm font-semibold text-slate-900">{{ file.originalFileName }}</p>
                <p class="mt-1 text-xs text-slate-500">ID: {{ file.id }}</p>
              </div>
              <div class="text-sm text-slate-600">{{ file.fileExt?.toUpperCase() || '-' }}</div>
              <div class="text-sm text-slate-600">{{ formatFileSize(file.fileSize) }}</div>
              <div class="text-sm text-slate-600">{{ formatDateTime(file.createdTime) }}</div>
              <div>
                <span class="rounded-full px-3 py-1 text-xs font-semibold" :class="file.fileStatus === 'ACTIVE' ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-100 text-slate-500'">
                  {{ file.fileStatus === 'ACTIVE' ? '可用' : file.fileStatus || '未知' }}
                </span>
              </div>
              <div class="flex flex-wrap gap-2">
                <button
                  type="button"
                  class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600"
                  :disabled="downloadingId === file.id"
                  @click="handleDownload(file)"
                >
                  {{ downloadingId === file.id ? '下载中...' : '下载' }}
                </button>
                <button
                  type="button"
                  class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-red-200 hover:text-red-500"
                  :disabled="deletingId === file.id"
                  @click="handleDelete(file)"
                >
                  {{ deletingId === file.id ? '删除中...' : '删除' }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { deleteFile, downloadFile, fetchFileList, uploadFile } from '../api/file'
import PageIntro from '../components/PageIntro.vue'

const supportedTypes = ['ofd', 'pdf', 'txt', 'doc', 'docx', 'xls', 'xlsx', 'png', 'jpg', 'jpeg', 'zip']
const statusTextMap = {
  waiting: '等待上传',
  uploading: '上传中',
  success: '上传成功',
  error: '上传失败',
}
const statusClassMap = {
  waiting: 'bg-slate-100 text-slate-500',
  uploading: 'bg-blue-50 text-blue-600',
  success: 'bg-emerald-50 text-emerald-600',
  error: 'bg-red-50 text-red-500',
}

const uploadQueue = ref([])
const files = ref([])
const loadingFiles = ref(false)
const uploading = ref(false)
const isDragging = ref(false)
const uploadError = ref('')
const fileExtFilter = ref('')
const downloadingId = ref(null)
const deletingId = ref(null)

loadFiles()

function addFiles(selectedFiles) {
  const items = Array.from(selectedFiles || [])
  if (!items.length) {
    return
  }

  const existingKeys = new Set(uploadQueue.value.map((item) => `${item.file.name}_${item.file.size}`))
  const nextItems = items
    .filter((file) => !existingKeys.has(`${file.name}_${file.size}`))
    .map((file) => ({
      uid: `${file.name}_${file.size}_${Date.now()}_${Math.random().toString(16).slice(2)}`,
      file,
      progress: 0,
      status: 'waiting',
      message: '',
    }))

  uploadQueue.value = [...uploadQueue.value, ...nextItems]
}

function handleFileSelect(event) {
  addFiles(event.target.files)
  event.target.value = ''
}

function handleDrop(event) {
  isDragging.value = false
  addFiles(event.dataTransfer?.files)
}

async function uploadAll() {
  if (!uploadQueue.value.length || uploading.value) {
    return
  }

  uploadError.value = ''
  uploading.value = true

  let hasError = false
  for (const item of uploadQueue.value) {
    if (item.status === 'success') {
      continue
    }

    item.status = 'uploading'
    item.message = ''

    try {
      const response = await uploadFile(item.file, (progressEvent) => {
        const total = progressEvent.total || item.file.size || 1
        item.progress = Math.min(100, Math.round((progressEvent.loaded / total) * 100))
      })

      if (response.code !== 200) {
        throw new Error(response.message || '上传失败')
      }

      item.progress = 100
      item.status = 'success'
    } catch (error) {
      hasError = true
      item.status = 'error'
      item.message = error?.response?.data?.message || error?.message || '上传失败，请稍后重试'
    }
  }

  uploading.value = false
  if (hasError) {
    uploadError.value = '部分文件上传失败，请检查列表中的错误信息。'
  }

  await loadFiles()
}

function clearQueue() {
  uploadQueue.value = []
  uploadError.value = ''
}

async function loadFiles() {
  loadingFiles.value = true

  try {
    const response = await fetchFileList(fileExtFilter.value ? { fileExt: fileExtFilter.value } : {})
    files.value = response.code === 200 ? response.data || [] : []
  } finally {
    loadingFiles.value = false
  }
}

async function handleDelete(file) {
  deletingId.value = file.id

  try {
    const response = await deleteFile(file.id)
    if (response.code !== 200) {
      throw new Error(response.message || '删除失败')
    }
    files.value = files.value.filter((item) => item.id !== file.id)
  } catch (error) {
    uploadError.value = error?.response?.data?.message || error?.message || '删除失败'
  } finally {
    deletingId.value = null
  }
}

async function handleDownload(file) {
  downloadingId.value = file.id

  try {
    const blob = await downloadFile(file.id)
    const objectUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = file.originalFileName || `file-${file.id}`
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(objectUrl)
  } catch (error) {
    uploadError.value = error?.response?.data?.message || error?.message || '下载失败'
  } finally {
    downloadingId.value = null
  }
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

function getFileExtension(name) {
  if (!name || !name.includes('.')) {
    return ''
  }
  return name.split('.').pop()?.toLowerCase() || ''
}
</script>
