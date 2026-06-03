import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { SpaceInfo, SpaceCreateData } from '@/types/space'

export function getMySpaces(): Promise<SpaceInfo[]> {
  return request.get<ApiResult<SpaceInfo[]>>('/spaces').then((res) => res.data.data)
}

export function createSpace(data: SpaceCreateData): Promise<SpaceInfo> {
  return request.post<ApiResult<SpaceInfo>>('/spaces', data).then((res) => res.data.data)
}

export function getSpaceDetail(id: number): Promise<SpaceInfo> {
  return request.get<ApiResult<SpaceInfo>>(`/spaces/${id}`).then((res) => res.data.data)
}
