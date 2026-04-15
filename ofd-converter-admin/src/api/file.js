import request from '../utils/request'

export function fetchFileList(params) {
  return request({
    url: '/files',
    method: 'get',
    params,
  })
}

export function uploadFile(file, onUploadProgress) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data',
    },
    onUploadProgress,
  })
}

export function deleteFile(id) {
  return request({
    url: `/files/${id}`,
    method: 'delete',
  })
}

export function downloadFile(id) {
  return request({
    url: `/files/download/${id}`,
    method: 'get',
    responseType: 'blob',
  })
}
