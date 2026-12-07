export const STAGES = [
  { value: 1, label: '初步接洽', color: '#64748b', soft: '#f1f5f9', probability: 20 },
  { value: 2, label: '需求确认', color: '#0284c7', soft: '#e0f2fe', probability: 40 },
  { value: 3, label: '方案报价', color: '#6366f1', soft: '#eef2ff', probability: 60 },
  { value: 4, label: '商务谈判', color: '#d97706', soft: '#fef3c7', probability: 80 },
  { value: 5, label: '赢单', color: '#059669', soft: '#d1fae5', probability: 100 },
  { value: 6, label: '输单', color: '#dc2626', soft: '#fee2e2', probability: 0 }
]

export const LEAD_STATUS = [
  { value: 1, label: '新建', color: '#64748b', soft: '#f1f5f9' },
  { value: 2, label: '跟进中', color: '#0284c7', soft: '#e0f2fe' },
  { value: 3, label: '已转化', color: '#059669', soft: '#d1fae5' },
  { value: 4, label: '已丢弃', color: '#dc2626', soft: '#fee2e2' }
]

export const CONTRACT_STATUS = [
  { value: 1, label: '草稿', color: '#64748b', soft: '#f1f5f9' },
  { value: 2, label: '待签署', color: '#d97706', soft: '#fef3c7' },
  { value: 3, label: '执行中', color: '#0284c7', soft: '#e0f2fe' },
  { value: 4, label: '已完成', color: '#059669', soft: '#d1fae5' },
  { value: 5, label: '已作废', color: '#dc2626', soft: '#fee2e2' }
]

export const FOLLOWUP_TYPES = [
  { value: 1, label: '电话', icon: 'Phone', color: '#0284c7' },
  { value: 2, label: '拜访', icon: 'OfficeBuilding', color: '#7c3aed' },
  { value: 3, label: '微信', icon: 'ChatDotRound', color: '#059669' },
  { value: 4, label: '邮件', icon: 'Message', color: '#d97706' },
  { value: 5, label: '会议', icon: 'VideoCamera', color: '#db2777' }
]

export const PAYMENT_METHODS = [
  { value: 1, label: '银行转账' },
  { value: 2, label: '支票' },
  { value: 3, label: '现金' },
  { value: 4, label: '其他' }
]

export const INDUSTRIES = [
  '互联网/软件',
  '制造业',
  '医疗健康',
  '教育',
  '物流供应链',
  '能源',
  '传媒',
  '零售',
  '金融',
  '建筑',
  '汽车',
  '文旅',
  '其他'
]

export const SOURCES = ['官网表单', '市场活动', '老客户转介绍', '电话营销', '渠道合作', '社交媒体']

export const REGIONS = ['华东', '华北', '华南', '华中', '西南', '西北', '东北', '海外']

export const CUSTOMER_LEVELS = [
  { value: 'A', label: 'A 类', color: '#dc2626', soft: '#fee2e2' },
  { value: 'B', label: 'B 类', color: '#d97706', soft: '#fef3c7' },
  { value: 'C', label: 'C 类', color: '#64748b', soft: '#f1f5f9' }
]