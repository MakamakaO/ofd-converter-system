import request from '../utils/request'

export function fetchTaskList(params) {
  return request({
    url: '/tasks',
    method: 'get',
    params,
  })
}

export function createTask(data) {
  return request({
    url: '/tasks',
    method: 'post',
    data,
  })
}

export function fetchTaskDetail(id) {
  return request({
    url: `/tasks/${id}`,
    method: 'get',
  })
}
