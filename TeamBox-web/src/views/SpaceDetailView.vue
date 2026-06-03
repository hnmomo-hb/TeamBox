<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useSpaceStore } from '@/stores/space'
import type { ResourceTreeNode } from '@/types/resource'
import ResourceTree from '@/components/ResourceTree.vue'
import DocEditor from '@/components/editors/DocEditor.vue'
import SheetEditor from '@/components/editors/SheetEditor.vue'
import TableEditor from '@/components/editors/TableEditor.vue'
import MindmapEditor from '@/components/editors/MindmapEditor.vue'
import CommentPanel from '@/components/CommentPanel.vue'
import CollaboratorList from '@/components/CollaboratorList.vue'
import { Document, DataBoard, Collection, Connection, ChatDotRound, Star } from '@element-plus/icons-vue'

import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const spaceStore = useSpaceStore()
const selectedResource = ref<ResourceTreeNode | null>(null)
const spaceId = ref(0)
const autoSelectId = computed(() => {
  const rid = route.query.resourceId
  return rid ? Number(rid) : undefined
})
const showComments = ref(false)
const isFavorited = ref(false)
const saveTemplateVisible = ref(false)
const saveTemplateForm = ref({ name: '', description: '', category: 'OTHER', scope: 1 })

function onResourceSelect(node: ResourceTreeNode | null) {
  selectedResource.value = node
  if (node) checkFavorite(node.id)
  else isFavorited.value = false
}

async function checkFavorite(resourceId: number) {
  try {
    const r = await request.get(`/favorites/${resourceId}/status`)
    isFavorited.value = r.data?.data?.isFavorited || false
  } catch { isFavorited.value = false }
}

async function toggleFavorite() {
  if (!selectedResource.value) return
  const id = selectedResource.value.id
  try {
    if (isFavorited.value) {
      await request.delete(`/favorites/${id}`)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await request.post(`/favorites/${id}`)
      isFavorited.value = true
      ElMessage.success('已添加收藏')
    }
  } catch { ElMessage.error('操作失败') }
}

function getTypeIcon(type: string) {
  const map: Record<string, any> = { DOC: Document, SHEET: DataBoard, TABLE: Collection, MINDMAP: Connection }
  return map[type] || Document
}

function getTypeColor(type: string) {
  return { DOC: '#3370FF', SHEET: '#00B578', TABLE: '#FF8F1F', MINDMAP: '#7B61FF' }[type] || '#3370FF'
}

function getTypeName(type: string) {
  return { FOLDER: '文件夹', DOC: '文档', SHEET: '电子表格', TABLE: '应用表格', MINDMAP: '思维导图' }[type] || type
}

function saveAsTemplate(res: ResourceTreeNode) {
  saveTemplateForm.value = { name: res.name, description: '', category: 'OTHER', scope: 1 }
  saveTemplateVisible.value = true
}
async function handleSaveTemplate() {
  try {
    await request.post(`/api/templates/resources/${selectedResource.value?.id}/save-as-template`, saveTemplateForm.value)
    ElMessage.success('已保存为模板')
    saveTemplateVisible.value = false
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '保存失败') }
}

onMounted(() => {
  const id = Number(route.params.id)
  if (id) {
    spaceId.value = id
    const cached = spaceStore.spaces.find(s => s.id === id)
    if (cached) {
      spaceStore.setCurrentSpace(cached)
    } else {
      spaceStore.loadCurrentSpace(id)
    }
  }
})
</script>

<template>
  <div class="space-detail">
    <!-- 404 -->
    <div v-if="!spaceStore.loading && !spaceStore.currentSpace" class="not-found">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#dee0e4" stroke-width="1" stroke-linecap="round">
        <circle cx="12" cy="12" r="10" />
        <line x1="12" y1="8" x2="12" y2="12" />
        <line x1="12" y1="16" x2="12.01" y2="16" />
      </svg>
      <p class="not-found-text">空间不存在</p>
      <p class="not-found-hint">该空间可能已被删除，或你没有访问权限</p>
    </div>

    <template v-else>
      <!-- 左侧资源树 -->
      <aside class="tree-panel">
        <div class="panel-header">
          <h3 class="panel-title">{{ spaceStore.currentSpace?.name }}</h3>
        </div>
        <ResourceTree v-if="spaceId > 0" :space-id="spaceId" :auto-select-id="autoSelectId" @select="onResourceSelect" />
      </aside>

      <!-- 右侧内容区 -->
      <section class="content-area">
        <!-- 未选中 -->
        <div v-if="!selectedResource" class="content-empty">
          <svg width="72" height="72" viewBox="0 0 24 24" fill="none" stroke="#dee0e4" stroke-width="1" stroke-linecap="round">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
            <polyline points="14 2 14 8 20 8" />
          </svg>
          <p class="empty-title">请选择左侧文件开始查看</p>
          <p class="empty-desc">点击文件或右键文件夹创建新资源</p>
        </div>

        <!-- 选中文件夹 -->
        <div v-else-if="selectedResource.type === 'FOLDER'" class="content-folder">
          <div class="folder-icon-wrap">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="#ffb800">
              <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2v11z" />
            </svg>
          </div>
          <h2 class="resource-name">{{ selectedResource.name }}</h2>
          <p class="resource-type-tag">文件夹 · {{ selectedResource.children?.length || 0 }} 个子资源</p>
        </div>

        <!-- 选中文档 - 富文本编辑器 -->
        <div v-else-if="selectedResource.type === 'DOC'" class="content-editor">
          <div class="editor-header">
            <el-icon :size="18" color="#3370FF"><Document /></el-icon>
            <span class="editor-title">{{ selectedResource.name }}</span>
            <div class="editor-actions">
              <CollaboratorList :resource-id="selectedResource.id" />
              <el-button size="small" :icon="ChatDotRound" @click="showComments=!showComments">批注</el-button>
              <el-button size="small" :icon="Star" :type="isFavorited?'warning':'default'" @click="toggleFavorite">{{ isFavorited?'已收藏':'收藏' }}</el-button>
              <el-button size="small" @click="saveAsTemplate(selectedResource)">保存为模板</el-button>
            </div>
          </div>
          <div class="editor-with-comments">
            <DocEditor :resource-id="selectedResource.id" :key="selectedResource.id" />
            <CommentPanel v-if="showComments" :resource-id="selectedResource.id" />
          </div>
        </div>

        <!-- 选中应用表格 -->
        <div v-else-if="selectedResource.type === 'TABLE'" class="content-editor">
          <div class="editor-header">
            <el-icon :size="18" color="#FF8F1F"><Collection /></el-icon>
            <span class="editor-title">{{ selectedResource.name }}</span>
            <div class="editor-actions">
              <el-button size="small" :icon="Star" :type="isFavorited?'warning':'default'" @click="toggleFavorite">{{ isFavorited?'已收藏':'收藏' }}</el-button>
            </div>
          </div>
          <TableEditor :resource-id="selectedResource.id" :key="selectedResource.id" />
        </div>

        <!-- 选中电子表格 -->
        <div v-else-if="selectedResource.type === 'SHEET'" class="content-editor">
          <div class="editor-header">
            <el-icon :size="18" color="#00B578"><DataBoard /></el-icon>
            <span class="editor-title">{{ selectedResource.name }}</span>
            <div class="editor-actions">
              <el-button size="small" :icon="Star" :type="isFavorited?'warning':'default'" @click="toggleFavorite">{{ isFavorited?'已收藏':'收藏' }}</el-button>
            </div>
          </div>
          <SheetEditor :resource-id="selectedResource.id" :key="selectedResource.id" />
        </div>

        <!-- 选中思维导图 -->
        <div v-else-if="selectedResource.type === 'MINDMAP'" class="content-editor">
          <div class="editor-header">
            <el-icon :size="18" color="#7B61FF"><Connection /></el-icon>
            <span class="editor-title">{{ selectedResource.name }}</span>
            <div class="editor-actions">
              <el-button size="small" :icon="Star" :type="isFavorited?'warning':'default'" @click="toggleFavorite">{{ isFavorited?'已收藏':'收藏' }}</el-button>
            </div>
          </div>
          <MindmapEditor :resource-id="selectedResource.id" :key="selectedResource.id" />
        </div>

        <!-- 选中其他文件类型 -->
        <div v-else class="content-file">
          <div class="file-icon-wrap">
            <el-icon :size="48" :color="getTypeColor(selectedResource.type)">
              <component :is="getTypeIcon(selectedResource.type)" />
            </el-icon>
          </div>
          <h2 class="resource-name">{{ selectedResource.name }}</h2>
          <p class="resource-type-tag">{{ getTypeName(selectedResource.type) }}</p>
          <p class="coming-soon">{{ getTypeName(selectedResource.type) }}编辑器（即将上线）</p>
        </div>
      </section>
    </template>

    <!-- 保存为模板弹窗 -->
    <el-dialog v-model="saveTemplateVisible" title="保存为模板" width="440px">
      <el-form label-position="top">
        <el-form-item label="模板名称">
          <el-input v-model="saveTemplateForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="saveTemplateForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="saveTemplateForm.category" style="width:100%">
            <el-option label="会议纪要" value="MEETING" />
            <el-option label="周报" value="WEEKLY" />
            <el-option label="需求文档" value="REQUIREMENT" />
            <el-option label="项目计划" value="PROJECT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="范围">
          <el-radio-group v-model="saveTemplateForm.scope">
            <el-radio :value="1">空间模板</el-radio>
            <el-radio :value="2">公共模板</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="saveTemplateVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTemplate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.space-detail {
  display: flex;
  height: 100%;
}

// --- 404 ---
.not-found {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}
.not-found-text {
  margin-top: 16px;
  font-size: 16px;
  font-weight: 500;
  color: #8f959e;
}
.not-found-hint {
  margin-top: 6px;
  font-size: 13px;
  color: #c9cdd4;
}

// --- 左侧资源树 ---
.tree-panel {
  width: 280px;
  min-width: 280px;
  height: 100%;
  background: #fafbfc;
  border-right: 1px solid #e5e6eb;
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 16px 16px 0;
}

.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2329;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

// --- 右侧内容区 ---
.content-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  overflow: hidden;
}

.content-editor {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.editor-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e6eb;
  flex-shrink: 0;
}

.editor-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2329;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}
.editor-actions { margin-left: auto; flex-shrink: 0; display: flex; align-items: center; gap: 8px; }
.editor-with-comments { flex: 1; display: flex; overflow: hidden; }

.content-empty {
  text-align: center;
  user-select: none;
}
.empty-title {
  margin-top: 20px;
  font-size: 16px;
  color: #8f959e;
  font-weight: 500;
}
.empty-desc {
  margin-top: 6px;
  font-size: 13px;
  color: #c9cdd4;
}

// --- 文件夹视图 ---
.content-folder {
  text-align: center;
}
.folder-icon-wrap {
  margin-bottom: 16px;
}
.resource-name {
  font-size: 18px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 6px;
  max-width: 400px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.resource-type-tag {
  font-size: 13px;
  color: #8f959e;
}

// --- 文件视图 ---
.content-file {
  text-align: center;
}
.file-icon-wrap {
  margin-bottom: 16px;
}
.coming-soon {
  margin-top: 20px;
  padding: 10px 20px;
  background: #f5f6f8;
  border-radius: 8px;
  font-size: 13px;
  color: #8f959e;
}
</style>
