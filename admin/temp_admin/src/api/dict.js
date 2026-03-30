import request from '@/utils/request'

export function getDictTypeList(params) {
  return request({
    url: '/dict/type/list',
    method: 'get',
    params
  })
}

export function getDictTypeDetail(id) {
  return request({
    url: `/dict/type/${id}`,
    method: 'get'
  })
}

export function createDictType(data) {
  return request({
    url: '/dict/type/create',
    method: 'post',
    data
  })
}

export function updateDictType(id, data) {
  return request({
    url: `/dict/type/update/${id}`,
    method: 'put',
    data
  })
}

export function deleteDictType(id) {
  return request({
    url: `/dict/type/delete/${id}`,
    method: 'delete'
  })
}

export function getDictDataList(params) {
  return request({
    url: '/dict/data/list',
    method: 'get',
    params
  })
}

export function getDictDataByType(dictType) {
  return request({
    url: `/dict/data/type/${dictType}`,
    method: 'get'
  })
}

export function getDictDataDetail(id) {
  return request({
    url: `/dict/data/${id}`,
    method: 'get'
  })
}

export function createDictData(data) {
  return request({
    url: '/dict/data/create',
    method: 'post',
    data
  })
}

export function updateDictData(id, data) {
  return request({
    url: `/dict/data/update/${id}`,
    method: 'put',
    data
  })
}

export function deleteDictData(id) {
  return request({
    url: `/dict/data/delete/${id}`,
    method: 'delete'
  })
}

export function batchDeleteDictData(ids) {
  return request({
    url: '/dict/data/batch-delete',
    method: 'delete',
    data: ids
  })
}

export function refreshDictCache() {
  return request({
    url: '/dict/cache/refresh',
    method: 'post'
  })
}

export function getAllDictData() {
  return request({
    url: '/dict/data/all',
    method: 'get'
  })
}
