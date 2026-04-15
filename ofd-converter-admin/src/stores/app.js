import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const mobileSidebarOpen = ref(false)
  const systemName = ref('OFD 文档转换系统')

  const contentPaddingClass = computed(() =>
    sidebarCollapsed.value ? 'lg:pl-[112px]' : 'lg:pl-[304px]',
  )

  function toggleSidebar() {
    if (typeof window !== 'undefined' && window.innerWidth < 1024) {
      mobileSidebarOpen.value = !mobileSidebarOpen.value
      return
    }
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function closeMobileSidebar() {
    mobileSidebarOpen.value = false
  }

  return {
    sidebarCollapsed,
    mobileSidebarOpen,
    systemName,
    contentPaddingClass,
    toggleSidebar,
    closeMobileSidebar,
  }
})
