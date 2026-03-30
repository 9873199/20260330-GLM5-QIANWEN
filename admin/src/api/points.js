import request from '@/utils/request'

export function getPointsAccount() {
  return request({
    url: '/points/account',
    method: 'get'
  })
}

export function getPointsTransactions(params) {
  return request({
    url: '/points/transactions',
    method: 'get',
    params
  })
}

export function createRecharge(data) {
  return request({
    url: '/points/recharge',
    method: 'post',
    data
  })
}

export function createWithdraw(data) {
  return request({
    url: '/points/withdraw',
    method: 'post',
    data
  })
}

export function transferPoints(data) {
  return request({
    url: '/points/transfer',
    method: 'post',
    data
  })
}

export function processWithdraw(orderId, params) {
  return request({
    url: `/points/admin/withdraw/process/${orderId}`,
    method: 'post',
    params
  })
}

export function getTaskFreezeRecords(taskId) {
  return request({
    url: `/points/task-freeze/${taskId}`,
    method: 'get'
  })
}
