export interface DocData {
  id?: number
  resourceId: number
  contentJson: string
  plainText: string
  versionNumber: number
  creatorId?: number
  createTime?: string
}

export interface VersionItem {
  id: number
  resourceId: number
  versionNumber: number
  creatorId: number
  createTime: string
}
