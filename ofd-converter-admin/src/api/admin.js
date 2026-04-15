import request from '../utils/request'

export function fetchAdminUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params,
  })
}

export function updateAdminUserStatus(id, data) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    data,
  })
}

export function deleteAdminUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete',
  })
}

export function fetchAdminFiles(params) {
  return request({
    url: '/admin/files',
    method: 'get',
    params,
  })
}

export function deleteAdminFile(id) {
  return request({
    url: `/admin/files/${id}`,
    method: 'delete',
  })
}

export function fetchAdminTasks(params) {
  return request({
    url: '/admin/tasks',
    method: 'get',
    params,
  })
}

export function fetchSystemLogs(params) {
  return request({
    url: '/admin/logs',
    method: 'get',
    params,
  })
}

export function fetchSystemLogStats(params) {
  return request({
    url: '/admin/logs/stats',
    method: 'get',
    params,
  })
}

export function fetchSystemConfigs(params) {
  return request({
    url: '/admin/configs',
    method: 'get',
    params,
  })
}

export function updateSystemConfig(id, data) {
  return request({
    url: `/admin/configs/${id}`,
    method: 'put',
    data,
  })
}

export function executeCleanup() {
  return request({
    url: '/admin/cleanup/execute',
    method: 'post',
  })
}

export function fetchCleanupLogs(params) {
  return request({
    url: '/admin/cleanup/logs',
    method: 'get',
    params,
  })
}
