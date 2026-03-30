import request from '@/utils/request'

export function getTaskList(params) {
  return request({
    url: '/task/list',
    method: 'get',
    params
  })
}

export function getTaskDetail(id) {
  return request({
    url: `/task/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/task/create',
    method: 'post',
    data
  })
}

export function cancelTask(taskId) {
  return request({
    url: `/task/cancel/${taskId}`,
    method: 'post'
  })
}

export function completeTask(taskId) {
  return request({
    url: `/task/complete/${taskId}`,
    method: 'post'
  })
}

export function getNearbyTasks(params) {
  return request({
    url: '/task/nearby',
    method: 'get',
    params
  })
}

export function acceptApplication(taskId, applicantId) {
  return request({
    url: `/task/accept/${taskId}/${applicantId}`,
    method: 'post'
  })
}
