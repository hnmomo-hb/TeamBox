import request from '@/utils/request'
import type { ApiResult } from '@/types/api'
import type { FieldDefinition, RowData } from '@/types/table'

export function getSchema(resourceId: number): Promise<FieldDefinition[]> {
  return request.get<ApiResult<FieldDefinition[]>>(`/tables/${resourceId}/schema`).then(r => r.data.data)
}

export function updateSchema(resourceId: number, fields: FieldDefinition[]): Promise<void> {
  return request.put(`/tables/${resourceId}/schema`, fields)
}

export function addField(resourceId: number, data: { name: string; type: string; options?: string[] }): Promise<void> {
  return request.post(`/tables/${resourceId}/fields`, data)
}

export function removeField(resourceId: number, fieldId: string): Promise<void> {
  return request.delete(`/tables/${resourceId}/fields/${fieldId}`)
}

export function getRows(resourceId: number): Promise<RowData[]> {
  return request.get<ApiResult<RowData[]>>(`/tables/${resourceId}/rows`).then(r => r.data.data)
}

export function addRow(resourceId: number, rowData: Record<string, any>): Promise<RowData> {
  return request.post<ApiResult<RowData>>(`/tables/${resourceId}/rows`, { rowData }).then(r => r.data.data)
}

export function updateRow(resourceId: number, rowId: number, rowData: Record<string, any>): Promise<RowData> {
  return request.put<ApiResult<RowData>>(`/tables/${resourceId}/rows/${rowId}`, { rowData }).then(r => r.data.data)
}

export function deleteRow(resourceId: number, rowId: number): Promise<void> {
  return request.delete(`/tables/${resourceId}/rows/${rowId}`)
}
