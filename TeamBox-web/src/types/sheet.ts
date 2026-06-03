export interface SheetData {
  id?: number
  resourceId: number
  versionNumber: number
  sheetJson: string
  creatorId?: number
  createTime?: string
}

export interface SheetVersion {
  id: number
  resourceId: number
  versionNumber: number
  creatorId: number
  createTime: string
}
