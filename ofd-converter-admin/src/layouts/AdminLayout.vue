<template>
  <div class="min-h-screen bg-[radial-gradient(circle_at_top_left,rgba(59,130,246,0.08),transparent_28%),linear-gradient(180deg,#f8fbff_0%,#eef4fb_100%)]">
    <AppSidebar />
    <div class="transition-all duration-300" :class="appStore.contentPaddingClass">
      <AppHeader />
      <main class="px-4 pb-10 pt-24 sm:px-6 lg:px-8">
        <div class="mx-auto max-w-[1600px]">
          <router-view />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { useAppStore } from '../stores/app'
import AppHeader from '../components/AppHeader.vue'
import AppSidebar from '../components/AppSidebar.vue'

const appStore = useAppStore()
</script>
