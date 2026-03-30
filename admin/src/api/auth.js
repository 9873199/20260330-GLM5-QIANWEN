import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

export function refreshToken() {
  return request({
    url: '/auth/refresh-token',
    method: 'post'
  })
}

export function sendSms(data) {
  return request({
    url: '/auth/send-sms',
    method: 'post',
    data
  })
}
