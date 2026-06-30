import request from '@/utils/request'

export function loginApi(data) {
  return request.post('/auth/login', data)
}

export function currentUserApi() {
  return request.get('/auth/me')
}

export function logoutApi() {
  return request.post('/auth/logout')
}
