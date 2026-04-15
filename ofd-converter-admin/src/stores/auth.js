import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

const TOKEN_KEY = 'ofd_token'
const USER_KEY = 'ofd_user'

function readUser() {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(readUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const displayName = computed(() => userInfo.value?.nickname || userInfo.value?.username || '未登录用户')

  function setAuth(loginData) {
    token.value = loginData?.token || ''
    userInfo.value = loginData?.userInfo || null

    if (token.value) {
      localStorage.setItem(TOKEN_KEY, token.value)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }

    if (userInfo.value) {
      localStorage.setItem(USER_KEY, JSON.stringify(userInfo.value))
    } else {
      localStorage.removeItem(USER_KEY)
    }
  }

  function clearAuth() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  function updateUserInfo(nextUserInfo) {
    userInfo.value = nextUserInfo || null
    if (userInfo.value) {
      localStorage.setItem(USER_KEY, JSON.stringify(userInfo.value))
    } else {
      localStorage.removeItem(USER_KEY)
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    displayName,
    setAuth,
    updateUserInfo,
    clearAuth,
  }
})
