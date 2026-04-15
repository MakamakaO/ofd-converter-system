import request from '../utils/request'

export function fetchUserOverview() {
  return request({
    url: '/stats/user/overview',
    method: 'get',
  })
}

export function fetchUserTrend(params) {
  return request({
    url: '/stats/user/trend',
    method: 'get',
    params,
  })
}

export function fetchAdminOverview() {
  return request({
    url: '/admin/stats/overview',
    method: 'get',
  })
}

export function fetchAdminFormatDistribution() {
  return request({
    url: '/admin/stats/format-distribution',
    method: 'get',
  })
}

export function fetchAdminTrend(params) {
  return request({
    url: '/admin/stats/trend',
    method: 'get',
    params,
  })
}
