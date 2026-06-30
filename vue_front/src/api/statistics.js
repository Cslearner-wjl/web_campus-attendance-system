import request from '@/utils/request'

export function getTaskStatistics(taskId) {
  return request.get(`/statistics/tasks/${taskId}`)
}

export function getClassStatistics(classId) {
  return request.get(`/statistics/classes/${classId}`)
}

export function getMyStatistics() {
  return request.get('/statistics/students/me')
}

export function getStudentStatistics(studentId) {
  return request.get(`/statistics/students/${studentId}`)
}

export function searchStudentStatistics(keyword) {
  return request.get('/statistics/students/search', { params: { keyword } })
}

export function getTaskChart(taskId) {
  return request.get(`/statistics/tasks/${taskId}/chart`)
}
