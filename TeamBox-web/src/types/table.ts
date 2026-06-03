export interface FieldDefinition {
  fieldId: string
  name: string
  type: string
  required?: boolean
  options?: string[]
  min?: number; max?: number
  format?: string
  linkedResourceId?: number
  formula?: string
  autoNumberFormat?: string
}

export interface RowData {
  id: number
  rowData: Record<string, any>
  sortOrder: number
  creatorId?: number
  createTime?: string
  updateTime?: string
}

export type ViewType = 'table' | 'kanban' | 'calendar'
