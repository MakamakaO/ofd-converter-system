<template>
  <div class="flex min-h-screen items-center justify-center px-4 py-10">
    <div class="grid w-full max-w-5xl overflow-hidden rounded-[32px] border border-white/70 bg-white shadow-panel lg:grid-cols-[1.1fr_0.9fr]">
      <div class="bg-[linear-gradient(135deg,#1e3a8a_0%,#2563eb_55%,#60a5fa_100%)] p-8 text-white sm:p-10">
        <p class="text-sm font-semibold uppercase tracking-[0.28em] text-blue-100">OFD Converter</p>
        <h1 class="mt-4 text-4xl font-bold tracking-tight">OFD 文档转换系统</h1>
        <p class="mt-5 text-base leading-8 text-blue-50">
          面向本科毕业设计展示的登录入口，支持用户认证、角色区分和后续管理员后台联动。页面采用简洁现代的卡片布局，适合答辩展示与系统演示。
        </p>
        <div class="mt-10 grid gap-4 sm:grid-cols-2">
          <div class="rounded-2xl bg-white/12 p-4 backdrop-blur">
            <p class="text-sm text-blue-100">支持特性</p>
            <p class="mt-2 text-xl font-semibold">JWT 认证 + 路由守卫</p>
          </div>
          <div class="rounded-2xl bg-white/12 p-4 backdrop-blur">
            <p class="text-sm text-blue-100">后续联调</p>
            <p class="mt-2 text-xl font-semibold">用户端与管理员端统一接入</p>
          </div>
        </div>
      </div>

      <div class="p-8 sm:p-10">
        <h2 class="text-3xl font-bold text-slate-900">登录系统</h2>
        <p class="mt-3 text-sm leading-7 text-slate-500">
          登录后自动保存身份信息与令牌，并根据用户角色展示不同的导航菜单。
        </p>

        <form class="mt-8 space-y-5" @submit.prevent="handleSubmit">
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">用户名</span>
            <input
              v-model.trim="form.username"
              class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
              placeholder="请输入用户名"
            />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">密码</span>
            <input
              v-model.trim="form.password"
              type="password"
              class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
              placeholder="请输入密码"
            />
          </label>
          <p v-if="errorMessage" class="rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
            {{ errorMessage }}
          </p>
          <button
            type="submit"
            class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-70"
            :disabled="submitting"
          >
            {{ submitting ? '登录中...' : '登录' }}
          </button>
          <div class="flex items-center justify-between gap-3 rounded-2xl bg-slate-50 px-4 py-4 text-sm leading-7 text-slate-500">
            <span>还没有账号？先注册后再登录。</span>
            <RouterLink class="font-semibold text-blue-600 transition hover:text-blue-700" to="/register">
              去注册
            </RouterLink>
          </div>
          <div class="rounded-2xl bg-slate-50 px-4 py-4 text-sm leading-7 text-slate-500">
            接口对应：`POST /api/auth/login`
            <br />
            登录成功后保存 `token` 与 `userInfo`，并跳转到首页。
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const form = reactive({
  username: '',
  password: '',
})

const submitting = ref(false)
const errorMessage = ref('')

async function handleSubmit() {
  if (!form.username || !form.password) {
    errorMessage.value = '请输入用户名和密码'
    return
  }

  submitting.value = true
  errorMessage.value = ''

  try {
    const response = await login({
      username: form.username,
      password: form.password,
    })

    if (response.code !== 200 || !response.data?.token) {
      errorMessage.value = response.message || '登录失败'
      return
    }

    authStore.setAuth(response.data)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect || '/')
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '登录失败，请检查账号和密码'
  } finally {
    submitting.value = false
  }
}
</script>
