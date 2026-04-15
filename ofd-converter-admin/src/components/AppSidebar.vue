<template>
  <div>
    <div
      v-if="appStore.mobileSidebarOpen"
      class="fixed inset-0 z-40 bg-slate-950/50 backdrop-blur-sm lg:hidden"
      @click="appStore.closeMobileSidebar"
    />

    <aside
      class="fixed inset-y-0 left-0 z-50 border-r border-slate-200/80 bg-slate-950 text-white shadow-2xl shadow-slate-900/10 transition-all duration-300"
      :class="sidebarClass"
    >
      <div class="flex h-full flex-col px-4 py-5">
        <router-link to="/" class="flex items-center gap-3 rounded-2xl px-3 py-3 transition hover:bg-white/6" @click="appStore.closeMobileSidebar">
          <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-600 shadow-lg shadow-blue-600/25">
            <svg viewBox="0 0 24 24" fill="none" class="h-6 w-6">
              <path d="M6 18.5A4.5 4.5 0 1 1 7.24 9.66 5.5 5.5 0 0 1 18 11a3.5 3.5 0 1 1-.5 7H6Z" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </span>
          <div v-if="showMenuText">
            <p class="text-xs font-medium uppercase tracking-[0.28em] text-slate-400">OFD System</p>
            <p class="text-lg font-bold text-white">{{ appStore.systemName }}</p>
          </div>
        </router-link>

        <div v-if="showMenuText" class="mt-6 rounded-3xl border border-white/10 bg-white/6 p-4">
          <p class="text-xs uppercase tracking-[0.24em] text-slate-400">{{ authStore.isAdmin ? 'Admin Mode' : 'User Mode' }}</p>
          <p class="mt-2 text-base font-semibold text-white">{{ authStore.displayName }}</p>
          <p class="mt-1 text-sm text-slate-300">{{ authStore.isAdmin ? '管理员菜单已启用' : '个人工作台已启用' }}</p>
        </div>

        <div class="mt-8 flex-1 overflow-y-auto">
          <p v-if="showMenuText" class="px-3 text-xs font-semibold uppercase tracking-[0.28em] text-slate-500">
            导航菜单
          </p>
          <nav class="mt-3 space-y-1">
            <router-link
              v-for="item in currentMenus"
              :key="item.to"
              :to="item.to"
              class="flex items-center gap-3 rounded-2xl px-3 py-3 text-sm font-medium text-slate-300 transition hover:bg-white/7 hover:text-white"
              active-class="bg-white/10 text-white"
              @click="appStore.closeMobileSidebar"
            >
              <component :is="iconMap[item.icon]" />
              <span v-if="showMenuText">{{ item.label }}</span>
            </router-link>
          </nav>
        </div>

        <button
          type="button"
          class="rounded-2xl border border-white/10 bg-white/5 px-3 py-3 text-sm font-medium text-slate-200 transition hover:bg-white/10"
          @click="handleLogout"
        >
          <span v-if="showMenuText">退出登录</span>
          <span v-else class="flex justify-center">
            <ExitIcon />
          </span>
        </button>
      </div>
    </aside>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '../stores/app'
import { useAuthStore } from '../stores/auth'
import { getMenusByRole } from '../utils/menu'

const appStore = useAppStore()
const authStore = useAuthStore()
const router = useRouter()

const HomeIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M4 10.5 12 4l8 6.5V20H4v-9.5Z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/><path d="M9 20v-5h6v5" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/></svg>' }
const FileIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M7 3h7l5 5v13H7V3Z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/><path d="M14 3v5h5M10 12h4M10 16h4" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/></svg>' }
const TaskIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M4 7h10M4 12h16M4 17h12" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><circle cx="18" cy="7" r="2" stroke="currentColor" stroke-width="1.8"/><circle cx="16" cy="17" r="2" stroke="currentColor" stroke-width="1.8"/></svg>' }
const RecordIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M12 7v5l3 2" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><circle cx="12" cy="12" r="8" stroke="currentColor" stroke-width="1.8"/></svg>' }
const UserIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M12 12a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7Z" stroke="currentColor" stroke-width="1.8"/><path d="M5 20a7 7 0 0 1 14 0" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>' }
const LogIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M8 7h8M8 12h8M8 17h5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><path d="M5 4h14v16H5z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/></svg>' }
const ConfigIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M12 8.5a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7Z" stroke="currentColor" stroke-width="1.8"/><path d="M19 12a7 7 0 0 0-.08-1l2.02-1.57-2-3.46-2.4.94a7.22 7.22 0 0 0-1.73-1.01L14.5 3h-5l-.31 2.91c-.61.23-1.2.57-1.73 1.01l-2.4-.94-2 3.46L5.08 11a7 7 0 0 0 0 2l-2.02 1.57 2 3.46 2.4-.94c.53.44 1.12.78 1.73 1.01L9.5 21h5l.31-2.91c.61-.23 1.2-.57 1.73-1.01l2.4.94 2-3.46L18.92 13c.05-.33.08-.66.08-1Z" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round"/></svg>' }
const StatsIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5 shrink-0"><path d="M5 19V9M12 19V5M19 19v-7" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><path d="M4 19h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>' }
const ExitIcon = { template: '<svg viewBox="0 0 24 24" fill="none" class="h-5 w-5"><path d="M10 17 15 12 10 7M15 12H4M14 4h4a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-4" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/></svg>' }

const iconMap = {
  home: HomeIcon,
  file: FileIcon,
  task: TaskIcon,
  record: RecordIcon,
  user: UserIcon,
  log: LogIcon,
  config: ConfigIcon,
  stats: StatsIcon,
}

const currentMenus = computed(() => getMenusByRole(authStore.userInfo?.role))
const showMenuText = computed(() => !appStore.sidebarCollapsed)
const sidebarClass = computed(() => {
  const widthClass = appStore.sidebarCollapsed ? 'lg:w-[88px]' : 'lg:w-[272px]'
  const mobileClass = appStore.mobileSidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
  return `${widthClass} ${mobileClass} w-[272px]`
})

function handleLogout() {
  authStore.clearAuth()
  appStore.closeMobileSidebar()
  router.replace('/login')
}
</script>
