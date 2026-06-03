import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { SearchResult } from '@/types/search'

export function search(keyword: string, spaceId?: number, type?: string): Promise<SearchResult[]> {
  const params: any = { keyword }
  if (spaceId) params.spaceId = spaceId
  if (type) params.type = type
  return request.get<ApiResult<SearchResult[]>>('/search', { params }).then(r => r.data.data)
}
