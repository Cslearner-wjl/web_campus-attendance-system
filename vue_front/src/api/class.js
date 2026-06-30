import request from '@/utils/request'

export function listClasses(params) {
  return request.get('/classes', { params })
}

export function createClass(data) {
  return request.post('/classes', data)
}

export function updateClass(id, data) {
  return request.put(`/classes/${id}`, data)
}

export function disableClass(id) {
  return request.delete(`/classes/${id}`)
}

export function listClassMembers(id) {
  return request.get(`/classes/${id}/members`)
}

export function addClassMember(id, data) {
  return request.post(`/classes/${id}/members`, data)
}

export function removeClassMember(id, studentId) {
  return request.delete(`/classes/${id}/members/${studentId}`)
}
