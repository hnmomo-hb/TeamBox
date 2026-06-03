import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { DocData, VersionItem } from '@/types/doc'

export function getDocContent(resourceId: number): Promise<DocData> {
  return request.get<ApiResult<DocData>>(`/docs/${resourceId}`).then(r => r.data.data)
}

export function saveDocContent(resourceId: number, data: { contentJson: string; plainText: string }): Promise<DocData> {
  return request.post<ApiResult<DocData>>(`/docs/${resourceId}/save`, data).then(r => r.data.data)
}

export function getVersionList(resourceId: number): Promise<VersionItem[]> {
  return request.get<ApiResult<VersionItem[]>>(`/docs/${resourceId}/versions`).then(r => r.data.data)
}
