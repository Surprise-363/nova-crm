import { defineStore } from 'pinia'
import { authApi } from '@/api'
import { clearAuth } from '@/api/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    accessToken: localStorage.getItem('accessToken') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    userInfo: {} as any,
    role: {} as any,
    perms: [] as string[],
    loaded: false
  }),
  actions: {
    async login(form: { username: string; password: string }) {
      const res: any = await authApi.login(form)
      const { accessToken, refreshToken } = res.data
      this.accessToken = accessToken
      this.refreshToken = refreshToken
      localStorage.setItem('accessToken', accessToken)
      localStorage.setItem('refreshToken', refreshToken)
    },
    async loadProfile() {
      const res: any = await authApi.me()
      this.userInfo = res.data.user
      this.role = res.data.role
      this.perms = res.data.perms || []
      this.loaded = true
    },
    hasPerm(perm?: string) {
      if (!perm) return true
      return this.perms.includes(perm)
    },
    reset() {
      clearAuth()
      this.accessToken = ''
      this.refreshToken = ''
      this.userInfo = {}
      this.role = {}
      this.perms = []
      this.loaded = false
    },
    async logout() {
      try {
        await authApi.logout()
      } catch {
        // ignore
      }
      this.reset()
    }
  }
})