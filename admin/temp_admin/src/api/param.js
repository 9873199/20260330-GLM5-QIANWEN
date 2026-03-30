import request from '@/utils/request'

export function getParamList(params) {
  return request({
    url: '/param/list',
    method: 'get',
    params
  })
}

export function getParamDetail(id) {
  return request({
    url: `/param/${id}`,
    method: 'get'
  })
}

export function createParam(data) {
  return request({
    url: '/param/create',
    method: 'post',
    data
  })
}

export function updateParam(id, data) {
  return request({
    url: `/param/update/${id}`,
    method: 'put',
    data
  })
}

export function deleteParam(id) {
  return request({
    url: `/param/delete/${id}`,
    method: 'delete'
  })
}

export function batchDeleteParams(ids) {
  return request({
    url: '/param/batch-delete',
    method: 'delete',
    data: ids
  })
}

export function refreshCache() {
  return request({
    url: '/param/refresh-cache',
    method: 'post'
  })
}

export function getAllParams() {
  return request({
    url: '/param/all',
    method: 'get'
  })
}
