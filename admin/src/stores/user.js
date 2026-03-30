import { defineStore } from 'pinia'
import { login, logout, refreshToken } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userId: (state) => state.userInfo?.userId,
    nickname: (state) => state.userInfo?.nickname,
    avatar: (state) => state.userInfo?.avatar
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm)
      this.token = res.data.token
      this.userInfo = {
        userId: res.data.userId,
        phone: res.data.phone,
        nickname: res.data.nickname,
        avatar: res.data.avatar
      }
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      return res
    },

    async logout() {
      try {
        await logout()
      } catch (e) {
        console.error('logout error:', e)
      }
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
    },

    async refreshToken() {
      const res = await refreshToken()
      this.token = res.data
      localStorage.setItem('token', res.data)
      return res
    }
  }
})
