const maps = {
  taskDisplay: {
    NOT_STARTED: { label: '未开始', type: 'info' },
    IN_PROGRESS: { label: '进行中', type: 'success' },
    ENDED: { label: '已结束', type: 'warning' },
    CANCELLED: { label: '已取消', type: 'danger' }
  },
  taskPersist: {
    NORMAL: { label: '正常', type: 'success' },
    CANCELLED: { label: '已取消', type: 'danger' }
  },
  record: {
    PENDING: { label: '待签到', type: 'warning' },
    SIGNED: { label: '已签到', type: 'success' },
    TIMEOUT_UNSIGNED: { label: '超时未签', type: 'danger' }
  },
  signType: {
    NORMAL: { label: '正常签到', type: 'success' },
    MAKEUP: { label: '补签', type: 'warning' },
    NULL: { label: '未签到', type: 'info' }
  },
  audit: {
    TEACHER_PENDING: { label: '初审待处理', type: 'warning' },
    TEACHER_APPROVED: { label: '初审已通过', type: 'primary' },
    TEACHER_REJECTED: { label: '初审已驳回', type: 'danger' },
    ADMIN_PENDING: { label: '复核待处理', type: 'warning' },
    ADMIN_APPROVED: { label: '复核已通过', type: 'success' },
    ADMIN_REJECTED: { label: '复核已驳回', type: 'danger' }
  },
  user: {
    1: { label: '启用', type: 'success' },
    0: { label: '停用', type: 'info' }
  },
  role: {
    ADMIN: { label: '系统管理员', type: 'danger' },
    TEACHER: { label: '考勤管理员', type: 'primary' },
    STUDENT: { label: '学生', type: 'success' }
  }
}

export function statusMeta(kind, value) {
  const key = typeof value === 'number' ? String(value) : value
  return maps[kind]?.[key] || { label: value || '-', type: 'info' }
}

export function canSignTask(task) {
  return task?.status === 'NORMAL' && task?.displayStatus === 'IN_PROGRESS'
}

export function canEditTask(task) {
  return task?.status === 'NORMAL' && task?.displayStatus === 'NOT_STARTED'
}

export function canSettleTask(task) {
  return task?.status === 'NORMAL' && task?.displayStatus === 'ENDED'
}

export function canApplyMakeup(record) {
  return record?.status === 'TIMEOUT_UNSIGNED'
}

export function auditStepStatus(auditStatus, step) {
  const order = ['TEACHER_PENDING', 'ADMIN_PENDING', 'ADMIN_APPROVED']
  if (auditStatus?.includes('REJECTED')) {
    return step === 3 ? 'error' : 'finish'
  }
  if (auditStatus === 'ADMIN_APPROVED') {
    return 'finish'
  }
  const current = auditStatus === 'TEACHER_PENDING' ? 0 : auditStatus === 'ADMIN_PENDING' ? 1 : 2
  const index = step - 1
  if (index < current) {
    return 'finish'
  }
  if (index === current) {
    return 'process'
  }
  return 'wait'
}
