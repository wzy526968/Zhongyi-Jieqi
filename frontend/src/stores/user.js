import { defineStore } from 'pinia'
import { authApi } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('jq_token') || '',
    info: JSON.parse(localStorage.getItem('jq_user') || 'null')
  }),
  getters: {
    isLogin: s => !!s.token,
    role: s => s.info?.role || '',
    isDoctor: s => s.info?.role === 'DOCTOR',
    isAdmin: s => s.info?.role === 'ADMIN'
  },
  actions: {
    setLogin(token, user) {
      this.token = token
      this.info = user
      localStorage.setItem('jq_token', token)
      localStorage.setItem('jq_user', JSON.stringify(user))
    },
    async login(username, password) {
      const data = await authApi.login({ username, password })
      this.setLogin(data.token, data.user)
      return data
    },
    async fetchMe() {
      try {
        this.info = await authApi.me()
        localStorage.setItem('jq_user', JSON.stringify(this.info))
      } catch (e) { /* 忽略 */ }
    },
    logout() {
      this.token = ''
      this.info = null
      localStorage.removeItem('jq_token')
      localStorage.removeItem('jq_user')
    }
  }
})
