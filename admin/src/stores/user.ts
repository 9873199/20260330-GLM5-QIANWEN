import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)

  // Getters
  const isLoggedIn = computed(() => !!token.value)

  // Actions
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const clearToken = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const loginAction = async (phone: string, password: string) => {
    const res = await login({
      phone,
      password,
      userType: 2 // 后台管理用户
    })
    if (res.code === 200) {
      setToken(res.data.token)
      userInfo.value = res.data
      return true
    }
    return false
  }

  const logout = () => {
    clearToken()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    clearToken,
    loginAction,
    logout
  }
})
