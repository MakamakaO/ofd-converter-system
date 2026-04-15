<template>
  <div class="flex min-h-screen items-center justify-center px-4 py-10">
    <div class="grid w-full max-w-6xl overflow-hidden rounded-[32px] border border-white/70 bg-white shadow-panel lg:grid-cols-[1.05fr_0.95fr]">
      <div class="bg-[linear-gradient(145deg,#0f172a_0%,#1d4ed8_52%,#93c5fd_100%)] p-8 text-white sm:p-10">
        <p class="text-sm font-semibold uppercase tracking-[0.28em] text-blue-100">User Register</p>
        <h1 class="mt-4 text-4xl font-bold tracking-tight">创建系统账号</h1>
        <p class="mt-5 text-base leading-8 text-blue-50">
          注册完成后即可登录 OFD 文档转换系统，使用文件上传、转换任务、历史记录和统计分析等功能。页面沿用统一的简洁现代风格，适合毕业设计展示。
        </p>
        <div class="mt-10 grid gap-4">
          <div class="rounded-2xl bg-white/12 p-4 backdrop-blur">
            <p class="text-sm text-blue-100">注册信息</p>
            <p class="mt-2 text-xl font-semibold">用户名、昵称、邮箱、密码</p>
          </div>
          <div class="rounded-2xl bg-white/12 p-4 backdrop-blur">
            <p class="text-sm text-blue-100">接口联调</p>
            <p class="mt-2 text-xl font-semibold">POST /api/auth/register</p>
          </div>
        </div>
      </div>

      <div class="p-8 sm:p-10">
        <h2 class="text-3xl font-bold text-slate-900">用户注册</h2>
        <p class="mt-3 text-sm leading-7 text-slate-500">
          请填写基础信息完成注册。注册成功后会自动跳转到登录页。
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
            <span class="mb-2 block text-sm font-medium text-slate-700">昵称</span>
            <input
              v-model.trim="form.nickname"
              class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
              placeholder="请输入昵称"
            />
          </label>
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">邮箱</span>
            <input
              v-model.trim="form.email"
              type="email"
              class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
              placeholder="请输入邮箱"
            />
          </label>
          <div class="grid gap-5 md:grid-cols-2">
            <label class="block">
              <span class="mb-2 block text-sm font-medium text-slate-700">密码</span>
              <input
                v-model.trim="form.password"
                type="password"
                class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
                placeholder="请输入密码"
              />
            </label>
            <label class="block">
              <span class="mb-2 block text-sm font-medium text-slate-700">确认密码</span>
              <input
                v-model.trim="form.confirmPassword"
                type="password"
                class="w-full rounded-2xl border border-slate-200 px-4 py-3 outline-none transition focus:border-blue-500"
                placeholder="请再次输入密码"
              />
            </label>
          </div>

          <p v-if="successMessage" class="rounded-2xl border border-emerald-100 bg-emerald-50 px-4 py-3 text-sm text-emerald-600">
            {{ successMessage }}
          </p>
          <p v-if="errorMessage" class="rounded-2xl border border-red-100 bg-red-50 px-4 py-3 text-sm text-red-500">
            {{ errorMessage }}
          </p>

          <button
            type="submit"
            class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-70"
            :disabled="submitting"
          >
            {{ submitting ? '注册中...' : '立即注册' }}
          </button>

          <div class="flex items-center justify-between gap-3 rounded-2xl bg-slate-50 px-4 py-4 text-sm leading-7 text-slate-500">
            <span>已有账号？可直接返回登录页。</span>
            <RouterLink class="font-semibold text-blue-600 transition hover:text-blue-700" to="/login">
              去登录
            </RouterLink>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { register } from '../api/auth'

const router = useRouter()

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const submitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

async function handleSubmit() {
  if (!form.username || !form.nickname || !form.email || !form.password || !form.confirmPassword) {
    errorMessage.value = '请完整填写注册信息'
    successMessage.value = ''
    return
  }

  if (form.password !== form.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致'
    successMessage.value = ''
    return
  }

  submitting.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await register({
      username: form.username,
      nickname: form.nickname,
      email: form.email,
      password: form.password,
    })

    if (response.code !== 200) {
      errorMessage.value = response.message || '注册失败'
      return
    }

    successMessage.value = '注册成功，正在跳转到登录页...'
    window.setTimeout(() => {
      router.replace('/login')
    }, 800)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '注册失败，请检查输入信息'
  } finally {
    submitting.value = false
  }
}
</script>
