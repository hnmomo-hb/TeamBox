import request from '@/utils/request'
import type { ApiResult } from '@/types/api'

export function getPublicTemplates(type?: string) {
  return request.get('/templates/public', { params: { type } }).then(r => r.data.data)
}
export function useTemplate(id: number, spaceId: number, parentId: number | null) {
  return request.post(`/templates/${id}/use`, { spaceId, parentId }).then(r => r.data.data)
}
export function saveAsTemplate(resourceId: number, data: { name: string; description: string; category: string }) {
  return request.post(`/templates/resources/${resourceId}/save-as-template`, data).then(r => r.data.data)
}
