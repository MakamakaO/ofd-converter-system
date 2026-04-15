export const userMenus = [
  { label: '首页', to: '/', icon: 'home' },
  { label: '文件管理', to: '/files', icon: 'file' },
  { label: '转换任务', to: '/tasks', icon: 'task' },
  { label: '转换记录', to: '/records', icon: 'record' },
  { label: '统计分析', to: '/stats', icon: 'stats' },
]

export const adminMenus = [
  { label: '首页', to: '/', icon: 'home' },
  { label: '用户管理', to: '/admin/users', icon: 'user' },
  { label: '文件管理', to: '/admin/files', icon: 'file' },
  { label: '任务管理', to: '/admin/tasks', icon: 'task' },
  { label: '日志管理', to: '/admin/logs', icon: 'log' },
  { label: '清理任务', to: '/admin/cleanup', icon: 'task' },
  { label: '系统配置', to: '/admin/config', icon: 'config' },
  { label: '统计分析', to: '/admin/stats', icon: 'stats' },
]

export function getMenusByRole(role) {
  return role === 'ADMIN' ? adminMenus : userMenus
}
