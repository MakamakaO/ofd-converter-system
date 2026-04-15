<template>
  <div class="space-y-6">
    <PageIntro eyebrow="Admin" title="用户管理" description="管理员可以查看用户列表、按角色和状态筛选，并执行启用、禁用或删除操作。" />

    <section class="glass-card p-6 sm:p-8">
      <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-5">
        <label class="block xl:col-span-2">
          <span class="mb-2 block text-sm font-medium text-slate-700">关键字</span>
          <input v-model.trim="filters.keyword" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400" placeholder="用户名 / 昵称 / 邮箱" />
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">状态</span>
          <select v-model="filters.status" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
            <option value="">全部状态</option>
            <option value="ENABLED">ENABLED</option>
            <option value="DISABLED">DISABLED</option>
          </select>
        </label>
        <label class="block">
          <span class="mb-2 block text-sm font-medium text-slate-700">角色</span>
          <select v-model="filters.role" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-blue-400">
            <option value="">全部角色</option>
            <option value="USER">USER</option>
            <option value="ADMIN">ADMIN</option>
          </select>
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
          <p class="text-sm font-semibold uppercase tracking-[0.22em] text-blue-500">User Table</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">用户列表</h2>
        </div>
        <div class="rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-500">共 <span class="font-semibold text-slate-900">{{ total }}</span> 位用户</div>
      </div>

      <p v-if="errorMessage" class="mt-5 rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">{{ errorMessage }}</p>

      <div v-if="loading" class="mt-8 rounded-3xl bg-slate-50 px-6 py-12 text-center text-sm text-slate-500">正在加载用户列表...</div>
      <div v-else-if="users.length === 0" class="mt-8 rounded-3xl border-2 border-dashed border-slate-200 bg-slate-50/80 px-6 py-12 text-center text-sm text-slate-500">暂无用户数据</div>
      <div v-else class="mt-6 overflow-hidden rounded-[28px] border border-slate-200">
        <div class="hidden grid-cols-[1.1fr_1fr_1fr_0.8fr_0.8fr_1.2fr] gap-3 bg-slate-50 px-4 py-4 text-xs font-semibold uppercase tracking-[0.16em] text-slate-500 xl:grid">
          <span>用户名</span><span>昵称</span><span>邮箱</span><span>角色</span><span>状态</span><span>操作</span>
        </div>
        <div class="divide-y divide-slate-200 bg-white">
          <div v-for="user in users" :key="user.id" class="grid gap-3 px-4 py-4 xl:grid-cols-[1.1fr_1fr_1fr_0.8fr_0.8fr_1.2fr] xl:items-center">
            <div><p class="font-semibold text-slate-900">{{ user.username }}</p><p class="mt-1 text-xs text-slate-500">ID: {{ user.id }}</p></div>
            <div class="text-sm text-slate-600">{{ user.nickname || '-' }}</div>
            <div class="text-sm text-slate-600">{{ user.email || '-' }}</div>
            <div><span class="rounded-full px-3 py-1 text-xs font-semibold" :class="user.role === 'ADMIN' ? 'bg-blue-50 text-blue-600' : 'bg-slate-100 text-slate-600'">{{ user.role }}</span></div>
            <div><span class="rounded-full px-3 py-1 text-xs font-semibold" :class="user.status === 'ENABLED' ? 'bg-emerald-50 text-emerald-600' : 'bg-amber-50 text-amber-600'">{{ user.status }}</span></div>
            <div class="flex flex-wrap gap-2">
              <button type="button" class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600" :disabled="actioningId === user.id" @click="toggleUserStatus(user)">
                {{ actioningId === user.id ? '处理中...' : user.status === 'ENABLED' ? '禁用' : '启用' }}
              </button>
              <button type="button" class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 transition hover:border-red-200 hover:text-red-500" :disabled="actioningId === user.id" @click="handleDelete(user.id)">
                删除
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
import { deleteAdminUser, fetchAdminUsers, updateAdminUserStatus } from '../../api/admin'

const filters = reactive({ pageNum: 1, pageSize: 8, keyword: '', status: '', role: '' })
const users = ref([])
const total = ref(0)
const loading = ref(false)
const actioningId = ref(null)
const errorMessage = ref('')
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / filters.pageSize)))

loadUsers()

async function loadUsers() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchAdminUsers(buildParams())
    if (response.code !== 200) throw new Error(response.message || '加载用户失败')
    users.value = response.data?.list || []
    total.value = response.data?.total || 0
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '加载用户失败'
  } finally {
    loading.value = false
  }
}

function buildParams() {
  return {
    pageNum: filters.pageNum,
    pageSize: filters.pageSize,
    ...(filters.keyword ? { keyword: filters.keyword } : {}),
    ...(filters.status ? { status: filters.status } : {}),
    ...(filters.role ? { role: filters.role } : {}),
  }
}

function handleSearch() {
  filters.pageNum = 1
  loadUsers()
}

function resetFilters() {
  filters.pageNum = 1
  filters.keyword = ''
  filters.status = ''
  filters.role = ''
  loadUsers()
}

function changePage(page) {
  filters.pageNum = page
  loadUsers()
}

async function toggleUserStatus(user) {
  actioningId.value = user.id
  try {
    const targetStatus = user.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
    const response = await updateAdminUserStatus(user.id, { status: targetStatus })
    if (response.code !== 200) throw new Error(response.message || '更新状态失败')
    await loadUsers()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '更新状态失败'
  } finally {
    actioningId.value = null
  }
}

async function handleDelete(id) {
  actioningId.value = id
  try {
    const response = await deleteAdminUser(id)
    if (response.code !== 200) throw new Error(response.message || '删除用户失败')
    await loadUsers()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || error?.message || '删除用户失败'
  } finally {
    actioningId.value = null
  }
}
</script>
