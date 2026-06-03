export interface ResourceTreeNode {
  id: number
  name: string
  type: 'FOLDER' | 'DOC' | 'SHEET' | 'TABLE' | 'MINDMAP'
  parentId: number | null
  sortOrder: number
  creatorId?: number
  createTime?: string
  children: ResourceTreeNode[] | null
}

export interface ResourceCreateRequest {
  parentId: number | null
  name: string
  type: string
  sortOrder?: number
}

export interface ResourceUpdateRequest {
  name?: string
  parentId?: number | null
  sortOrder?: number
}

export interface ResourceMoveRequest {
  targetParentId: number | null
  sortOrder?: number
}
