import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { MindmapData } from '@/types/mindmap'

export function getMindmap(resourceId: number): Promise<MindmapData> {
  return request.get<ApiResult<MindmapData>>(`/mindmaps/${resourceId}`).then(r => r.data.data)
}

export function saveMindmap(resourceId: number, mindJson: string): Promise<MindmapData> {
  return request.put<ApiResult<MindmapData>>(`/mindmaps/${resourceId}`, { mindJson }).then(r => r.data.data)
}

export function generateFromDoc(resourceId: number): Promise<MindmapData> {
  return request.post<ApiResult<MindmapData>>(`/mindmaps/${resourceId}/from-doc`).then(r => r.data.data)
}
