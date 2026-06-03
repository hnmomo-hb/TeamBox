import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { SheetData, SheetVersion } from '@/types/sheet'

export function getSheetData(resourceId: number): Promise<SheetData> {
  return request.get<ApiResult<SheetData>>(`/sheets/${resourceId}`).then(r => r.data.data)
}

export function saveSheetData(resourceId: number, sheetJson: string): Promise<SheetData> {
  return request.post<ApiResult<SheetData>>(`/sheets/${resourceId}/save`, { sheetJson }).then(r => r.data.data)
}

export function getSheetVersions(resourceId: number): Promise<SheetVersion[]> {
  return request.get<ApiResult<SheetVersion[]>>(`/sheets/${resourceId}/versions`).then(r => r.data.data)
}

export function importExcelApi(resourceId: number, file: File): Promise<SheetData> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<ApiResult<SheetData>>(`/sheets/${resourceId}/import`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then(r => r.data.data)
}

export function exportExcelUrl(resourceId: number): string {
  return `/api/sheets/${resourceId}/export`
}
