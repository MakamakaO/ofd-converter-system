<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="系统配置" description="管理员可查看系统配置项，并直接修改配置值、启用状态和备注信息。" />

    <section class="glass-card p-6 sm:p-8">
      <div class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <label class="block sm:min-w-[320px]">
          <span class="mb-2 block text-sm font-medium text-slate-700">关键字</span>
          <input v-model.trim="filters.keyword" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="配置键 / 配置名称" />
        </label>
        <div class="flex gap-3">
          <button type="button" class="rounded-2xl bg-slate-950 px-5 py-3 text-sm font-semibold text-white transition hover:bg-slate-800" @click="handleSearch">查询配置</button>
          <button type="button" class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" @click="resetFilters">重置</button>
        </div>
      </div>
    </section>

    <section class="glass-card p-6 sm:p-8">
      <div class="flex items-center justify-between gap-4">
        <div><p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">Config Table</p><h2 class="mt-2 text-2xl font-bold text-slate-900">系统配置项</h2></div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">共 <span class="font-semibold text-slate-900">{{ total }}</span> 项配置</div>
      </div>
      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>
      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载配置...</div>
      <div v-else-if="configs.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无配置数据</div>
      <div v-else class="mt-6 space-y-4">
        <article v-for="config in configs" :key="config.id" class="rounded-[28px] border border-slate-200 bg-white p-5 shadow-[0_10px_24px_rgba(15,23,42,0.04)]">
          <div class="grid gap-4 xl:grid-cols-[1fr_1fr_0.7fr]">
            <div>
              <p class="text-xs uppercase tracking-[0.2em] text-slate-400">{{ config.configKey }}</p>
              <h3 class="mt-2 text-lg font-bold text-slate-900">{{ config.configName }}</h3>
              <p class="mt-2 text-sm text-slate-500">类型：{{ config.configType }} · 更新时间：{{ formatDateTime(config.updateTime) }}</p>
            </div>
            <div class="space-y-3">
              <label class="block">
                <span class="mb-2 block text-sm font-medium text-slate-700">配置值</span>
                <input v-model="editState[config.id].configValue" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" />
              </label>
              <label class="block">
                <span class="mb-2 block text-sm font-medium text-slate-700">备注</span>
                <input v-model="editState[config.id].remark" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" />
              </label>
            </div>
            <div class="space-y-3">
              <label class="block">
                <span class="mb-2 block text-sm font-medium text-slate-700">启用状态</span>
                <select v-model.number="editState[config.id].enabled" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
                  <option :value="1">启用</option>
                  <option :value="0">禁用</option>
                </select>
              </label>
              <button type="button" class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-60" :disabled="savingId === config.id" @click="handleSave(config.id)">
                {{ savingId === config.id ? '保存中...' : '保存修改' }}
              </button>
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
import { fetchSystemConfigs, updateSystemConfig } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 6, keyword: '' })
const configs = ref([])
const total = ref(0)
const loading = ref(false)
const savingId = ref(null)
const errorMessage = ref('')
const editState = reactive({})
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadConfigs()

async function loadConfigs() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchSystemConfigs(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载配置失败')
    configs.value = response.data?.list || []
    total.value = response.data?.total || 0
    syncEditState()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载配置失败'
  } finally {
    loading.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.keyword ? { keyword: filters.keyword } : {}),
  }
}

function syncEditState() {
  for (const item of configs.value) {
    editState[item.id] = {
      configValue: item.configValue ?? '',
      remark: item.remark ?? '',
      enabled: item.enabled ?? 1,
    }
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadConfigs()
}

function resetFilters() {
  filters.pageNum = 1
  filters.keyword = ''
  loadConfigs()
}

function changePage(page) {
  filters.pageNum = page
  loadConfigs()
}

async function handleSave(id) {
  savingId.value = id
  try {
    const response = await updateSystemConfig(id, editState[id])
    if (response.code !== 200) throw new Error(response.message || '更新配置失败')
    await loadConfigs()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '更新配置失败'
  } finally {
    savingId.value = null
  }
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>
