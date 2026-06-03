export interface MindmapNode {
  id: string
  topic: string
  children: MindmapNode[]
}

export interface MindmapData {
  id?: number
  resourceId: number
  mindJson: string
  creatorId?: number
  createTime?: string
  updateTime?: string
}
