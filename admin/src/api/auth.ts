import request from './request'

export interface LoginParams {
  phone: string
  password: string
  userType?: number
}

export const login = (params: LoginParams) => {
  return request.post('/auth/login', params)
}

export const logout = () => {
  return request.post('/auth/logout')
}
