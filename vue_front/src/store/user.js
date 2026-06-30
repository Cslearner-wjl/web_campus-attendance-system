import { defineStore } from 'pinia'
import { currentUserApi, loginApi, logoutApi } from '@/api/auth'

const TOKEN_KEY = 'attendance_token'
const USER_KEY = 'attendance_user'

function loadSavedUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || '{}')
  } catch {
    return {}
  }
}

export const useUserStore = defineStore('user', {
  state: () => {
    const savedUser = loadSavedUser()
    return {
      token: localStorage.getItem(TOKEN_KEY) || '',
      userId: savedUser.userId || null,
      username: savedUser.username || '',
      realName: savedUser.realName || '',
      roleCode: savedUser.roleCode || '',
      roleName: savedUser.roleName || ''
    }
  },
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    displayName: (state) => state.realName || state.username || '未登录'
  },
  actions: {
    setSession(data) {
      this.token = data.token || this.token
      this.userId = data.userId
      this.username = data.username
      this.realName = data.realName
      this.roleCode = data.roleCode
      this.roleName = data.roleName || roleNameOf(data.roleCode)
      localStorage.setItem(TOKEN_KEY, this.token)
      localStorage.setItem(USER_KEY, JSON.stringify({
        userId: this.userId,
        username: this.username,
        realName: this.realName,
        roleCode: this.roleCode,
        roleName: this.roleName
      }))
    },
    async login(form) {
      const data = await loginApi(form)
      this.setSession(data)
      return data
    },
    async fetchCurrentUser() {
      const data = await currentUserApi()
      this.setSession({ ...data, token: this.token, roleName: roleNameOf(data.roleCode) })
      return data
    },
    async logout() {
      try {
        if (this.token) {
          await logoutApi()
        }
      } finally {
        this.clearSession()
      }
    },
    clearSession() {
      this.token = ''
      this.userId = null
      this.username = ''
      this.realName = ''
      this.roleCode = ''
      this.roleName = ''
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})

function roleNameOf(roleCode) {
  return {
    ADMIN: '系统管理员',
    TEACHER: '考勤管理员',
    STUDENT: '学生'
  }[roleCode] || roleCode || ''
}
