import dayjs from 'dayjs'
import { CONTRACT_STATUS, CUSTOMER_LEVELS, FOLLOWUP_TYPES, LEAD_STATUS, STAGES } from './constants'

export function money(value: any) {
  const n = Number(value || 0)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

export function wan(value: any) {
  const n = Number(value || 0)
  if (Math.abs(n) >= 100000000) return (n / 100000000).toFixed(2) + ' 亿'
  if (Math.abs(n) >= 10000) {
    const v = n / 10000
    return (Number.isInteger(v) ? v : v.toFixed(1)) + ' 万'
  }
  return n.toLocaleString('zh-CN')
}

export function dt(value?: string | null) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '—'
}

export function day(value?: string | null) {
  return value ? dayjs(value).format('YYYY-MM-DD') : '—'
}

export function relative(value?: string | null) {
  if (!value) return '—'
  const target = dayjs(value)
  const diffHours = dayjs().diff(target, 'hour')
  if (diffHours < 1) return '刚刚'
  if (diffHours < 24) return `${diffHours} 小时前`
  const diffDays = dayjs().diff(target, 'day')
  if (diffDays === 1) return '昨天'
  if (diffDays < 30) return `${diffDays} 天前`
  return target.format('YYYY-MM-DD')
}

export function initials(name?: string | null) {
  return (name || '?').trim().slice(0, 1).toUpperCase()
}

export function stageOf(stage?: number | null) {
  return STAGES.find((s) => s.value === stage) || STAGES[0]
}

export function leadStatusOf(status?: number | null) {
  return LEAD_STATUS.find((s) => s.value === status) || LEAD_STATUS[0]
}

export function contractStatusOf(status?: number | null) {
  return CONTRACT_STATUS.find((s) => s.value === status) || CONTRACT_STATUS[0]
}

export function levelOf(level?: string | null) {
  return CUSTOMER_LEVELS.find((l) => l.value === level) || CUSTOMER_LEVELS[1]
}

export function followupTypeOf(type?: number | null) {
  return FOLLOWUP_TYPES.find((t) => t.value === type) || FOLLOWUP_TYPES[0]
}

export function dateColor(value?: string | null) {
  if (!value) return '#94a3b8'
  const d = dayjs(value)
  if (d.isBefore(dayjs(), 'day')) return '#ef4444'
  if (d.isSame(dayjs(), 'day')) return '#f59e0b'
  return '#64748b'
}