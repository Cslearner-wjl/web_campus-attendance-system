import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const TOKEN_KEY = 'attendance_token'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const body = response.data
    if (!body || typeof body.code === 'undefined') {
      return body
    }
    if (body.code === 200) {
      return body.data
    }
    handleBusinessError(body.code, body.message)
    return Promise.reject(new Error(body.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常'
    handleBusinessError(status, message)
    return Promise.reject(error)
  }
)

function handleBusinessError(code, message) {
  const text = message || '请求失败'
  if (code === 401) {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem('attendance_user')
    ElMessage.error(text || '登录已失效')
    if (router.currentRoute.value.path !== '/login') {
      router.replace({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    }
    return
  }
  if (code === 403) {
    ElMessage.error(text || '无访问权限')
    if (router.currentRoute.value.path !== '/403') {
      router.replace('/403')
    }
    return
  }
  ElMessage.error(text)
}

export default service
