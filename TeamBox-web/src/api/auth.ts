import request from '@/utils/request'
import type { ApiResult, LoginRequest, LoginResponse } from '@/types/api'

export function login(data: LoginRequest): Promise<LoginResponse> {
  return request.post<ApiResult<LoginResponse>>('/auth/login', data).then((res) => res.data.data)
}
