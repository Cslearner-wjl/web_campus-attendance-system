import request from '@/utils/request'

export function submitMakeup(data) {
  return request.post('/makeup/applications', data)
}

export function listMakeupApplications(params) {
  return request.get('/makeup/applications', { params })
}

export function getMakeupApplication(id) {
  return request.get(`/makeup/applications/${id}`)
}

export function teacherAudit(id, data) {
  return request.put(`/makeup/applications/${id}/teacher-audit`, data)
}

export function adminAudit(id, data) {
  return request.put(`/makeup/applications/${id}/admin-audit`, data)
}
