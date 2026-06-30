import request from '@/utils/request'

export function listTasks(params) {
  return request.get('/attendance/tasks', { params })
}

export function getTask(id) {
  return request.get(`/attendance/tasks/${id}`)
}

export function createTask(data) {
  return request.post('/attendance/tasks', data)
}

export function updateTask(id, data) {
  return request.put(`/attendance/tasks/${id}`, data)
}

export function cancelTask(id, data) {
  return request.put(`/attendance/tasks/${id}/cancel`, data)
}

export function listTaskRecords(id) {
  return request.get(`/attendance/tasks/${id}/records`)
}

export function signTask(id, data) {
  return request.post(`/attendance/tasks/${id}/sign`, data)
}

export function settleTask(id) {
  return request.post(`/attendance/tasks/${id}/settle`)
}
