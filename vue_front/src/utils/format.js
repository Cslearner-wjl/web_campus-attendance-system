export function formatDateTime(value) {
  if (!value) {
    return '-'
  }
  const date = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(date.getTime())) {
    return value
  }
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function formatDate(value) {
  if (!value) {
    return '-'
  }
  return formatDateTime(value).slice(0, 10)
}

export function formatPercent(value) {
  if (value === null || typeof value === 'undefined') {
    return '0%'
  }
  const num = Number(value)
  if (Number.isNaN(num)) {
    return `${value}%`
  }
  return `${num.toFixed(2).replace(/\.00$/, '')}%`
}

export function sameDay(value, reference = new Date()) {
  if (!value) {
    return false
  }
  const date = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(date.getTime())) {
    return false
  }
  return date.getFullYear() === reference.getFullYear()
    && date.getMonth() === reference.getMonth()
    && date.getDate() === reference.getDate()
}
