import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { ResourceTreeNode, ResourceCreateRequest, ResourceUpdateRequest, ResourceMoveRequest } from '@/types/resource'

export function getTree(spaceId: number): Promise<ResourceTreeNode[]> {
  return request.get<ApiResult<ResourceTreeNode[]>>(`/spaces/${spaceId}/resources/tree`).then(r => r.data.data)
}

export function createResource(spaceId: number, data: ResourceCreateRequest): Promise<ResourceTreeNode> {
  return request.post<ApiResult<ResourceTreeNode>>(`/spaces/${spaceId}/resources`, data).then(r => r.data.data)
}

export function updateResource(spaceId: number, id: number, data: ResourceUpdateRequest): Promise<ResourceTreeNode> {
  return request.put<ApiResult<ResourceTreeNode>>(`/spaces/${spaceId}/resources/${id}`, data).then(r => r.data.data)
}

export function deleteResource(spaceId: number, id: number): Promise<void> {
  return request.delete(`/spaces/${spaceId}/resources/${id}`)
}

export function moveResource(spaceId: number, id: number, data: ResourceMoveRequest): Promise<void> {
  return request.put(`/spaces/${spaceId}/resources/${id}/move`, data)
}
