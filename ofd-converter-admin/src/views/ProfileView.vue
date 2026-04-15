<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="Profile"
      title="个人资料"
      description="集中维护当前登录用户的昵称、邮箱和密码，所有操作均对接真实后端认证接口，适合毕业设计展示完整用户闭环。"
    />

    <section class="grid gap-6 xl:grid-cols-[1.05fr_0.95fr]">
      <section class="glass-card p-6 sm:p-8">
        <div class="flex items-start justify-between gap-4">
          <div>
            <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Profile Settings</p>
            <h2 class="mt-2 text-2xl font-bold text-slate-900">基础信息</h2>
            <p class="mt-2 text-sm leading-7 text-slate-500">
              当前登录用户可以在这里修改昵称与邮箱，保存后会同步更新本地登录信息。
            </p>
          </div>
          <button
            type="button"
            class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600"
            :disabled="loading"
            @click="loadProfile"
          >
            {{ loading ? '刷新中...' : '刷新资料' }}
          </button>
        </div>

        <form class="mt-6 space-y-5" @submit.prevent="handleUpdateProfile">
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">用户名</span>
            <input
              :value="authStore.userInfo?.username || '-'"
              disabled
              class="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-500 outline-none"
            />
          </label>

          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">昵称</span>
            <input
              v-model.trim="profileForm.nickname"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              placeholder="请输入昵称"
            />
          </label>

          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">邮箱</span>
            <input
              v-model.trim="profileForm.email"
              type="email"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              placeholder="请输入邮箱"
            />
          </label>

          <p v-if="profileMessage" class="rounded-2xl px-4 py-3 text-sm" :class="profileMessageClass">
            {{ profileMessage }}
          </p>

          <button
            type="submit"
            class="w-full rounded-2xl bg-slate-950 px-4 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="updatingProfile"
          >
            {{ updatingProfile ? '保存中...' : '保存个人信息' }}
          </button>
        </form>
      </section>

      <section class="glass-card p-6 sm:p-8">
        <div>
          <p class="text-sm font-semibold uppercase tracking-[0.24em] text-blue-500">Password Security</p>
          <h2 class="mt-2 text-2xl font-bold text-slate-900">修改密码</h2>
          <p class="mt-2 text-sm leading-7 text-slate-500">
            为了保证账户安全，修改密码需要先输入原密码，新密码与确认密码必须一致。
          </p>
        </div>

        <form class="mt-6 space-y-5" @submit.prevent="handleUpdatePassword">
          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">原密码</span>
            <input
              v-model.trim="passwordForm.oldPassword"
              type="password"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              placeholder="请输入原密码"
            />
          </label>

          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">新密码</span>
            <input
              v-model.trim="passwordForm.newPassword"
              type="password"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              placeholder="请输入新密码"
            />
          </label>

          <label class="block">
            <span class="mb-2 block text-sm font-medium text-slate-700">确认新密码</span>
            <input
              v-model.trim="passwordForm.confirmPassword"
              type="password"
              class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-blue-400"
              placeholder="请再次输入新密码"
            />
          </label>

          <p v-if="passwordMessage" class="rounded-2xl px-4 py-3 text-sm" :class="passwordMessageClass">
            {{ passwordMessage }}
          </p>

          <button
            type="submit"
            class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="updatingPassword"
          >
            {{ updatingPassword ? '提交中...' : '修改密码' }}
          </button>
        </form>
      </section>
    </section>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { getCurrentUser, updatePassword, updateProfile } from '../api/auth'
import PageIntro from '../components/PageIntro.vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const updatingProfile = ref(false)
const updatingPassword = ref(false)
const profileMessage = ref('')
const passwordMessage = ref('')
const profileMessageType = ref('success')
const passwordMessageType = ref('success')

const profileForm = reactive({
  nickname: '',
  email: '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const profileMessageClass = computed(() => (
  profileMessageType.value === 'success'
    ? 'border border-emerald-100 bg-emerald-50 text-emerald-600'
    : 'border border-red-100 bg-red-50 text-red-500'
))

const passwordMessageClass = computed(() => (
  passwordMessageType.value === 'success'
    ? 'border border-emerald-100 bg-emerald-50 text-emerald-600'
    : 'border border-red-100 bg-red-50 text-red-500'
))

loadProfile()

async function loadProfile() {
  loading.value = true
  profileMessage.value = ''

  try {
    const response = await getCurrentUser()
    if (response.code === 200 && response.data) {
      profileForm.nickname = response.data.nickname || ''
      profileForm.email = response.data.email || ''
      authStore.updateUserInfo(response.data)
    }
  } finally {
    loading.value = false
  }
}

async function handleUpdateProfile() {
  if (!profileForm.nickname || !profileForm.email) {
    profileMessageType.value = 'error'
    profileMessage.value = '请完整填写昵称和邮箱'
    return
  }

  updatingProfile.value = true
  profileMessage.value = ''

  try {
    const response = await updateProfile({
      nickname: profileForm.nickname,
      email: profileForm.email,
    })

    if (response.code !== 200 || !response.data) {
      throw new Error(response.message || '保存失败')
    }

    authStore.updateUserInfo(response.data)
    profileMessageType.value = 'success'
    profileMessage.value = '个人信息已更新'
  } catch (error) {
    profileMessageType.value = 'error'
    profileMessage.value = error?.response?.data?.message || error?.message || '个人信息修改失败'
  } finally {
    updatingProfile.value = false
  }
}

async function handleUpdatePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    passwordMessageType.value = 'error'
    passwordMessage.value = '请完整填写密码信息'
    return
  }

  updatingPassword.value = true
  passwordMessage.value = ''

  try {
    const response = await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword,
    })

    if (response.code !== 200) {
      throw new Error(response.message || '密码修改失败')
    }

    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordMessageType.value = 'success'
    passwordMessage.value = '密码修改成功'
  } catch (error) {
    passwordMessageType.value = 'error'
    passwordMessage.value = error?.response?.data?.message || error?.message || '密码修改失败'
  } finally {
    updatingPassword.value = false
  }
}
</script>
