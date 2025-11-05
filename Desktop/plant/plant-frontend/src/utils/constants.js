/**
 * 常量定义
 */

// 植物状态
export const PLANT_STATUS = {
  ALIVE: 0,      // 存活
  WITHERED: 1,   // 枯萎
  TRANSPLANTED: 2 // 移栽
}

// 植物状态标签
export const PLANT_STATUS_LABELS = {
  [PLANT_STATUS.ALIVE]: '存活',
  [PLANT_STATUS.WITHERED]: '枯萎',
  [PLANT_STATUS.TRANSPLANTED]: '移栽'
}

// 植物状态标签类型
export const PLANT_STATUS_TYPES = {
  [PLANT_STATUS.ALIVE]: 'success',
  [PLANT_STATUS.WITHERED]: 'danger',
  [PLANT_STATUS.TRANSPLANTED]: 'info'
}

// 审核状态
export const AUDIT_STATUS = {
  PENDING: 0,   // 待审核
  APPROVED: 1,  // 已通过
  REJECTED: 2   // 已拒绝
}

// 审核状态标签
export const AUDIT_STATUS_LABELS = {
  [AUDIT_STATUS.PENDING]: '待审核',
  [AUDIT_STATUS.APPROVED]: '已通过',
  [AUDIT_STATUS.REJECTED]: '已拒绝'
}

// 养护类型
export const CARE_TYPES = ['浇水', '施肥', '修剪', '除虫']

// 提醒方式（仅保留邮件通知）
export const REMIND_WAYS = ['邮件']

// 分页默认值
export const PAGINATION = {
  DEFAULT_PAGE: 1,
  DEFAULT_PAGE_SIZE: 10,
  PAGE_SIZES: [10, 20, 50]
}

// 日期格式化
export const formatDateTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

// 日期格式化（仅日期）
export const formatDate = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}

