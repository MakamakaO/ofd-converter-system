<template>
  <header class="fixed inset-x-0 top-0 z-30 transition-all duration-300" :class="appStore.contentPaddingClass">
    <div class="px-4 pt-4 sm:px-6 lg:px-8">
      <div class="glass-card flex h-[72px] items-center justify-between px-4 sm:px-6">
        <div class="flex items-center gap-3">
          <button
            type="button"
            class="flex h-11 w-11 items-center justify-center rounded-2xl border border-slate-200 bg-slate-50 text-slate-600 transition hover:border-blue-300 hover:text-blue-600"
            @click="appStore.toggleSidebar"
          >
            <svg viewBox="0 0 24 24" fill="none" class="h-5 w-5">
              <path d="M4 7h16M4 12h16M4 17h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
            </svg>
          </button>
          <div>
            <p class="text-sm font-medium text-slate-400">Graduation Project</p>
            <h1 class="text-lg font-bold text-slate-900">{{ currentTitle }}</h1>
          </div>
        </div>

        <div class="flex items-center gap-2 sm:gap-3">
          <div class="hidden rounded-2xl bg-slate-50 px-4 py-2 text-sm text-slate-500 xl:block">
            {{ platformLabel }}
          </div>
          <button
            type="button"
            class="hidden rounded-2xl border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-600 transition hover:border-blue-300 hover:text-blue-600 lg:inline-flex"
            @click="router.push('/profile')"
          >
            个人资料
          </button>
          <div class="hidden text-right sm:block">
            <p class="text-sm font-semibold text-slate-900">{{ authStore.displayName }}</p>
            <p class="text-xs text-slate-500">{{ authStore.userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
          </div>
          <div class="flex h-11 w-11 items-center justify-center rounded-2xl bg-blue-600 text-white shadow-lg shadow-blue-600/20">
            <span class="text-sm font-bold">{{ avatarText }}</span>
          </div>
          <button
            type="button"
            class="rounded-2xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-600 transition hover:border-red-200 hover:text-red-500 sm:px-4"
            @click="handleLogout"
          >
            <span class="hidden sm:inline">退出登录</span>
            <span class="sm:hidden">退出</span>
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useRoute } from 'vue-router'
import { useAppStore } from '../stores/app'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const authStore = useAuthStore()

const currentTitle = computed(() => route.meta?.title || '首页')
const avatarText = computed(() => (authStore.displayName || '用户').slice(0, 1).toUpperCase())
const platformLabel = computed(() => (authStore.isAdmin ? '管理员后台布局' : '普通用户工作台'))

function handleLogout() {
  authStore.clearAuth()
  router.replace('/login')
}
</script>
