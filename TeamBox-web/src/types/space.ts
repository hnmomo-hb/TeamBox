export interface SpaceInfo {
  id: number
  name: string
  description: string
  icon: string
  visibility: number
  creatorId: number
  creatorName: string
  memberCount: number
  createTime: string
}

export interface SpaceCreateData {
  name: string
  description?: string
  icon?: string
  visibility?: number
}
