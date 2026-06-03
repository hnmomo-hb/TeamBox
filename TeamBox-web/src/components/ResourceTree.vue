<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Folder, FolderOpened, Document, DataBoard, Collection, Connection, Plus, Edit, Delete
} from '@element-plus/icons-vue'
import type { ResourceTreeNode, ResourceCreateRequest, ResourceUpdateRequest } from '@/types/resource'
import { getTree, createResource, updateResource, deleteResource, moveResource } from '@/api/resource'

const props = defineProps<{ spaceId: number; autoSelectId?: number }>()
const emit = defineEmits<{ (e: 'select', node: ResourceTreeNode): void }>()

const treeRef = ref()
const treeData = ref<any[]>([])
const loading = ref(false)
const selectedNode = ref<ResourceTreeNode | null>(null)

// 右键菜单
const menu = ref({ visible: false, x: 0, y: 0, node: null as ResourceTreeNode | null })
const menuStyle = ref({})

// 新建弹窗
const createVisible = ref(false)
const creating = ref(false)
const createForm = ref<ResourceCreateRequest>({ parentId: null, name: '', type: 'DOC' })

// 重命名弹窗
const renameVisible = ref(false)
const renaming = ref(false)
const renameForm = ref({ id: 0, name: '' })

function getIcon(type: string) {
  const map: Record<string, any> = {
    FOLDER: Folder,
    DOC: Document,
    SHEET: DataBoard,
    TABLE: Collection,
    MINDMAP: Connection,
  }
  return map[type] || Document
}

function getColor(type: string) {
  const map: Record<string, string> = {
    FOLDER: '#ffb800',
    DOC: '#3370FF',
    SHEET: '#00B578',
    TABLE: '#FF8F1F',
    MINDMAP: '#7B61FF',
  }
  return map[type] || '#8f959e'
}

function getTypeLabel(type: string) {
  const map: Record<string, string> = {
    FOLDER: '文件夹',
    DOC: '文档',
    SHEET: '电子表格',
    TABLE: '应用表格',
    MINDMAP: '思维导图',
  }
  return map[type] || type
}

function getCreateParentId(node: ResourceTreeNode | null): number | null {
  if (!node) return null
  if (node.type === 'FOLDER') return node.id
  return node.parentId
}

async function loadTree() {
  if (!props.spaceId || props.spaceId <= 0) return
  loading.value = true
  try {
    const data = await getTree(props.spaceId)
    treeData.value = data || []
    if (data && data.length > 0) {
      defaultExpandedKeys.value = data.map((n: any) => n.id)
    }
    if (props.autoSelectId && data) {
      await nextTick()
      const node = findNodeInTree(data, props.autoSelectId)
      if (node) {
        treeRef.value?.setCurrentKey(props.autoSelectId)
        selectedNode.value = node
        emit('select', node)
      }
    }
  } catch (e: any) {
    ElMessage.error(e.message || '加载目录失败')
  } finally {
    loading.value = false
  }
}

function findNodeInTree(nodes: any[], targetId: number): any {
  for (const n of nodes) {
    if (n.id === targetId) return n
    if (n.children) { const found = findNodeInTree(n.children, targetId); if (found) return found }
  }
  return null
}

// ---- 节点交互 ----

function handleNodeClick(data: any) {
  selectedNode.value = data
  emit('select', data)
}

function handleContextMenu(event: MouseEvent, data: any) {
  event.preventDefault()
  menu.value.node = data
  menu.value.x = event.clientX
  menu.value.y = event.clientY
  menu.value.visible = true
  nextTick(() => {
    const el = document.querySelector('.resource-context-menu') as HTMLElement
    if (!el) return
    let left = menu.value.x
    let top = menu.value.y
    if (left + el.offsetWidth > window.innerWidth) left -= el.offsetWidth
    if (top + el.offsetHeight > window.innerHeight) top -= el.offsetHeight
    menuStyle.value = { left: left + 'px', top: top + 'px' }
  })
}

function closeMenu() {
  menu.value.visible = false
}

function onPanelContextMenu(event: MouseEvent) {
  const hitNode = (event.target as HTMLElement).closest('.el-tree-node__content')
  if (!hitNode) {
    handleContextMenu(event, null)
  }
}

// ---- 新建 ----

function openCreate(node: ResourceTreeNode | null) {
  createForm.value = {
    parentId: getCreateParentId(node),
    name: '',
    type: 'DOC',
  }
  createVisible.value = true
}

async function handleCreate() {
  if (!createForm.value.name.trim()) {
    ElMessage.warning('请输入名称')
    return
  }
  creating.value = true
  try {
    await createResource(props.spaceId, createForm.value)
    ElMessage.success('创建成功')
    createVisible.value = false
    await loadTree()
  } catch (e: any) {
    ElMessage.error(e.message || '创建失败')
  } finally {
    creating.value = false
  }
}

// ---- 重命名 ----

function openRename(node: ResourceTreeNode) {
  renameForm.value = { id: node.id, name: node.name }
  renameVisible.value = true
}

async function handleRename() {
  if (!renameForm.value.name.trim()) {
    ElMessage.warning('名称不能为空')
    return
  }
  renaming.value = true
  try {
    await updateResource(props.spaceId, renameForm.value.id, { name: renameForm.value.name })
    ElMessage.success('重命名成功')
    renameVisible.value = false
    await loadTree()
  } catch (e: any) {
    ElMessage.error(e.message || '重命名失败')
  } finally {
    renaming.value = false
  }
}

// ---- 删除 ----

function openDelete(node: ResourceTreeNode) {
  ElMessageBox.confirm(
    `确定要删除「${node.name}」吗？${node.type === 'FOLDER' ? '子资源将一并删除。' : ''}`,
    '删除确认',
    { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteResource(props.spaceId, node.id)
      ElMessage.success('删除成功')
      if (selectedNode.value?.id === node.id) {
        selectedNode.value = null
        emit('select', null as any)
      }
      await loadTree()
    } catch (e: any) {
      ElMessage.error(e.message || '删除失败')
    }
  }).catch(() => {})
}

async function handleNodeDrop(draggingNode: any, dropNode: any, dropType: string) {
  const dragId = draggingNode.data.id
  let targetParentId: number | null = null
  if (dropType === 'inner') targetParentId = dropNode.data.id
  else targetParentId = dropNode.data.parentId
  try { await moveResource(props.spaceId, dragId, { targetParentId, sortOrder: 0 }); await loadTree() }
  catch { ElMessage.error('移动失败') }
}

const defaultExpandedKeys = ref<number[]>([])

onMounted(() => {
  if (props.spaceId > 0) loadTree()
  document.addEventListener('click', closeMenu)
})

onUnmounted(() => {
  document.removeEventListener('click', closeMenu)
})

watch(() => props.spaceId, (newId) => {
  if (newId && newId > 0) loadTree()
})
</script>

<template>
  <div class="resource-tree" v-loading="loading" @contextmenu.prevent="onPanelContextMenu">

    <div class="tree-header">
      <h3 class="tree-title">目录</h3>
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && treeData.length === 0" class="tree-empty">
      <p class="empty-text">目录为空</p>
      <p class="empty-hint">右键新建资源</p>
    </div>

    <!-- el-tree -->
    <el-tree
      v-else
      ref="treeRef"
      :data="treeData"
      :props="{ children: 'children', label: 'name' }"
      node-key="id"
      :default-expanded-keys="defaultExpandedKeys"
      :expand-on-click-node="false"
      highlight-current
      draggable
      :allow-drop="() => true"
      :allow-drag="(node: any) => true"
      @node-click="handleNodeClick"
      @node-contextmenu="handleContextMenu"
      @node-drop="handleNodeDrop"
    >
      <template #default="{ data }">
        <span class="tree-node">
          <el-icon :size="16" :color="getColor(data.type)" class="tree-node-icon">
            <component :is="getIcon(data.type)" />
          </el-icon>
          <span class="tree-node-label">{{ data.name }}</span>
        </span>
      </template>
    </el-tree>

    <!-- 右键菜单 -->
    <Teleport to="body">
      <div
        v-if="menu.visible"
        class="resource-context-menu"
        :style="menuStyle"
        @click.stop
      >
        <!-- 新建菜单（所有节点都可用） -->
        <div class="menu-item" @click="openCreate(menu.node); createForm.type = 'FOLDER'; closeMenu()">
          <el-icon :size="14"><Folder /></el-icon>
          <span>新建文件夹</span>
        </div>
        <div class="menu-item" @click="openCreate(menu.node); createForm.type = 'DOC'; closeMenu()">
          <el-icon :size="14"><Document /></el-icon>
          <span>新建文档</span>
        </div>
        <div class="menu-item" @click="openCreate(menu.node); createForm.type = 'SHEET'; closeMenu()">
          <el-icon :size="14"><DataBoard /></el-icon>
          <span>新建电子表格</span>
        </div>
        <div class="menu-item" @click="openCreate(menu.node); createForm.type = 'TABLE'; closeMenu()">
          <el-icon :size="14"><Collection /></el-icon>
          <span>新建应用表格</span>
        </div>
        <div class="menu-item" @click="openCreate(menu.node); createForm.type = 'MINDMAP'; closeMenu()">
          <el-icon :size="14"><Connection /></el-icon>
          <span>新建思维导图</span>
        </div>
        <template v-if="menu.node">
          <div class="menu-divider"></div>
          <div class="menu-item" @click="openRename(menu.node!); closeMenu()">
            <el-icon :size="14"><Edit /></el-icon>
            <span>重命名</span>
          </div>
          <div class="menu-divider"></div>
          <div class="menu-item menu-item--danger" @click="openDelete(menu.node!); closeMenu()">
            <el-icon :size="14"><Delete /></el-icon>
            <span>删除</span>
          </div>
        </template>
      </div>
    </Teleport>

    <!-- 新建弹窗 -->
    <el-dialog v-model="createVisible" title="新建资源" width="420px" :close-on-click-modal="false">
      <el-form label-position="top">
        <el-form-item label="资源类型">
          <el-radio-group v-model="createForm.type" class="type-selector">
            <el-radio-button value="FOLDER">
              <el-icon><Folder /></el-icon> 文件夹
            </el-radio-button>
            <el-radio-button value="DOC">
              <el-icon><Document /></el-icon> 文档
            </el-radio-button>
            <el-radio-button value="SHEET">
              <el-icon><DataBoard /></el-icon> 表格
            </el-radio-button>
            <el-radio-button value="MINDMAP">
              <el-icon><Connection /></el-icon> 导图
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="createForm.name" placeholder="输入资源名称" maxlength="100" @keyup.enter="handleCreate" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>

    <!-- 重命名弹窗 -->
    <el-dialog v-model="renameVisible" title="重命名" width="380px" :close-on-click-modal="false">
      <el-input v-model="renameForm.name" placeholder="输入新名称" maxlength="100" @keyup.enter="handleRename" />
      <template #footer>
        <el-button @click="renameVisible = false">取消</el-button>
        <el-button type="primary" :loading="renaming" @click="handleRename">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.resource-tree {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #fafbfc;
}

.tree-header {
  padding: 16px 16px 10px;
}

.tree-title {
  font-size: 13px;
  font-weight: 600;
  color: #646a73;
}

.tree-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  user-select: none;
  padding: 40px 16px;
}

.empty-text {
  font-size: 13px;
  color: #8f959e;
}

.empty-hint {
  font-size: 12px;
  color: #c9cdd4;
  margin-top: 4px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
  width: 100%;
}

.tree-node-icon {
  flex-shrink: 0;
}

.tree-node-label {
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

// --- el-tree 覆盖 ---
:deep(.el-tree) {
  background: transparent;
  flex: 1;
  overflow-y: auto;
  padding: 4px 8px;
}

:deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 6px;
  padding-right: 8px;

  &:hover {
    background: #f0f1f3;
  }
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background: #e8f0fe;
  color: #3370FF;
}

// --- 右键菜单 ---
.resource-context-menu {
  position: fixed;
  z-index: 9999;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  padding: 6px;
  min-width: 170px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 13px;
  color: #1f2329;
  cursor: pointer;
  transition: background 0.12s ease;

  &:hover {
    background: #f0f1f3;
  }

  &--danger {
    color: #e06060;

    &:hover {
      background: #fef0f0;
    }
  }
}

.menu-divider {
  height: 1px;
  background: #e5e6eb;
  margin: 4px 8px;
}

// --- 弹窗 ---
.type-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

:deep(.type-selector .el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 6px 12px;
}
</style>
