import request from '../utils/request'

export function fetchRecordList(params) {
  return request({
    url: '/records',
    method: 'get',
    params,
  })
}

export function fetchRecordDetail(id) {
  return request({
    url: `/records/${id}`,
    method: 'get',
  })
}

export function deleteRecord(id) {
  return request({
    url: `/records/${id}`,
    method: 'delete',
  })
}

export function downloadRecordFile(downloadLink) {
  return request({
    url: downloadLink,
    method: 'get',
    responseType: 'blob',
  })
}
