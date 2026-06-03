<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useSpaceStore } from '@/stores/space'
import request from '@/utils/request'

const emit = defineEmits<{ (e: 'confirm', v: {spaceId:number;parentId:number|null}): void; (e: 'close'): void }>()
const spaceStore = useSpaceStore()

const step = ref(0)
const selectedSpaceId = ref<number | null>(null)
const selectedFolderId = ref<number | null>(null)
const folders = ref<any[]>([])
const loadingFolders = ref(false)

onMounted(async () => {
  if (spaceStore.spaces.length === 0) await spaceStore.fetchSpaces()
})

async function selectSpace(id: number) {
  selectedSpaceId.value = id
  loadingFolders.value = true
  try {
    const r = await request.get(`/spaces/${id}/resources/tree`)
    folders.value = flattenFolders(r.data.data || [], 0)
  } catch { folders.value = [] } finally { loadingFolders.value = false }
  step.value = 1
}

function flattenFolders(nodes: any[], depth: number): any[] {
  const result: any[] = []
  for (const n of nodes) {
    if (n.type === 'FOLDER') {
      result.push({ ...n, _depth: depth })
      if (n.children) result.push(...flattenFolders(n.children, depth + 1))
    }
  }
  return result
}

function confirm() {
  emit('confirm', { spaceId: selectedSpaceId.value!, parentId: selectedFolderId.value })
  emit('close')
}
</script>

<template>
  <el-dialog :model-value="true" title="选择目标位置" width="480px" @close="emit('close')">
    <div class="sf-steps">
      <span class="sf-step" :class="{done:step>=0}">1. 选择空间</span>
      <span class="sf-line"></span>
      <span class="sf-step" :class="{done:step>=1}">2. 选择文件夹</span>
    </div>

    <div v-if="step===0" style="margin-top:16px">
      <p style="font-size:13px;color:#646a73;margin-bottom:8px">选择目标空间：</p>
      <div v-for="s in spaceStore.spaces" :key="s.id" class="sf-space" @click="selectSpace(s.id)">
        <span>{{ s.name }}</span>
        <span class="sf-arrow">→</span>
      </div>
    </div>

    <div v-if="step===1" style="margin-top:16px" v-loading="loadingFolders">
      <p style="font-size:13px;color:#646a73;margin-bottom:8px">
        目标空间：{{ spaceStore.spaces.find(s=>s.id===selectedSpaceId)?.name }}
        <el-button text size="small" style="margin-left:8px" @click="step=0">更换</el-button>
      </p>
      <p style="font-size:12px;color:#8f959e;margin-bottom:8px">选择文件夹（默认根目录）：</p>
      <el-tree
        :data="folders"
        :props="{children:'children',label:'name'}"
        node-key="id"
        highlight-current
        @node-click="(d:any)=>selectedFolderId=d.id"
        style="max-height:300px;overflow:auto"
      >
        <template #default="{data}">📁 {{ data.name }}</template>
      </el-tree>
    </div>

    <template #footer>
      <el-button @click="emit('close')">取消</el-button>
      <el-button v-if="step===1" type="primary" @click="confirm">确认创建</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.sf-steps { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.sf-step { font-size: 13px; color: #8f959e; }
.sf-step.done { color: #3370FF; font-weight: 500; }
.sf-line { flex: 1; height: 1px; background: #e5e6eb; }
.sf-space { display: flex; align-items: center; justify-content: space-between; padding: 10px 12px; border-radius: 8px; cursor: pointer; font-size: 13px; }
.sf-space:hover { background: #f0f1f3; }
.sf-arrow { color: #8f959e; }
</style>
