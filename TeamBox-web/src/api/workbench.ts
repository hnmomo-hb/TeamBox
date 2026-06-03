import request from '@/utils/request'
import type { ApiResult } from '@/types/api'

export function getWorkbench(): Promise<any> {
  return request.get('/workbench').then(r => r.data.data)
}
