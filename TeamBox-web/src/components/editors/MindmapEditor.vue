<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete, RefreshLeft, RefreshRight } from '@element-plus/icons-vue'
import type { MindmapNode } from '@/types/mindmap'
import { getMindmap, saveMindmap, generateFromDoc } from '@/api/mindmap'

const props = defineProps<{ resourceId: number }>()

const loading = ref(true)
const saving = ref(false)
const saveStatus = ref('saved')
const root = ref<MindmapNode>({ id: 'root', topic: '新思维导图', children: [] })

// Layout
const nodes = ref<{ node: MindmapNode; x: number; y: number; depth: number; parentId: string | null }[]>([])
const svgW = ref(2000)
const svgH = ref(1600)

// Interaction
const selectedId = ref<string | null>(null)
const editingId = ref<string | null>(null)
const editText = ref('')
const viewBox = ref({ x: -400, y: -300, w: 1200, h: 700 })
const panning = ref(false)
const panStart = ref({ x: 0, y: 0 })
const zoom = ref(1)

// Context menu
const menu = ref({ visible: false, x: 0, y: 0, nodeId: '' })

// Undo
const history = ref<string[]>([])
const historyIdx = ref(-1)

// Theme
const theme = ref<'default' | 'simple' | 'dark' | 'ocean' | 'forest'>('default')
const themeColors: Record<string, { bg: string; line: string; node: string; text: string; accent: string; depth: string[] }> = {
  default: { bg: '#f5f6f8', line: '#c9cdd4', node: '#fff', text: '#1f2329', accent: '#3370FF', depth: ['#3370FF','#00B578','#FF8F1F','#7B61FF','#E06060','#33C4FF'] },
  simple:  { bg: '#fff',    line: '#e5e6eb', node: '#fff', text: '#1f2329', accent: '#8f959e', depth: ['#646a73','#8f959e','#b3b6bb','#646a73','#8f959e','#b3b6bb'] },
  dark:    { bg: '#1e1e2f', line: '#3a3a50', node: '#2a2a3d', text: '#c9cdd4', accent: '#5c8aff', depth: ['#5c8aff','#ffb800','#00e0a0','#ff6b9d','#c084fc','#33C4FF'] },
  ocean:   { bg: '#eef6fb', line: '#b8d4e8', node: '#fff', text: '#1a3a4a', accent: '#0088cc', depth: ['#0088cc','#0099aa','#00aa88','#0088cc','#0099aa','#00aa88'] },
  forest:  { bg: '#f0f5ee', line: '#c4d4be', node: '#fff', text: '#2a3a24', accent: '#4a8c3f', depth: ['#4a8c3f','#6aaa4a','#88c060','#4a8c3f','#6aaa4a','#88c060'] },
}

let saveTimer: ReturnType<typeof setTimeout> | null = null

function scheduleSave() { saveStatus.value = 'unsaved'; if (saveTimer) clearTimeout(saveTimer); saveTimer = setTimeout(doSave, 3000) }
async function doSave() {
  saveStatus.value = 'saving'; saving.value = true
  try {
    await saveMindmap(props.resourceId, JSON.stringify(root.value))
    saveStatus.value = 'saved'
  } catch { saveStatus.value = 'unsaved' } finally { saving.value = false }
}

// Layout
function layoutTree(node: MindmapNode, x: number, y: number, depth: number, parentId: string | null, result: typeof nodes.value) {
  result.push({ node, x, y, depth, parentId })
  if (!node.children || node.children.length === 0) return
  const totalHeight = node.children.length * 70
  let cy = y - totalHeight / 2 + 35
  const cx = x + 180
  for (const child of node.children) {
    layoutTree(child, cx, cy, depth + 1, node.id, result)
    cy += 70
  }
}

function buildLayout() {
  const layout: typeof nodes.value = []
  layoutTree(root.value, 100, svgH.value / 2, 0, null, layout)
  nodes.value = layout
  // Center root
  const rootNode = layout[0]
  if (rootNode) {
    viewBox.value = { x: rootNode.x - 400, y: rootNode.y - 350, w: viewBox.value.w, h: viewBox.value.h }
  }
}

// Node helpers
function getNodeColor(depth: number): string {
  const t = themeColors[theme.value]
  return t.depth[depth % t.depth.length]
}

function findNode(tree: MindmapNode, id: string): MindmapNode | null {
  if (tree.id === id) return tree
  for (const c of tree.children) { const r = findNode(c, id); if (r) return r }
  return null
}

function findParent(tree: MindmapNode, id: string, parent: MindmapNode | null = null): MindmapNode | null {
  if (tree.id === id) return parent
  for (const c of tree.children) { const r = findParent(c, id, tree); if (r) return r }
  return null
}

// Actions
function addChild(parentId: string) {
  const parent = findNode(root.value, parentId)
  if (!parent) return
  const id = 'n' + Date.now()
  parent.children.push({ id, topic: '新节点', children: [] })
  pushHistory()
  buildLayout(); scheduleSave()
}

function addSibling(nodeId: string) {
  const parent = findParent(root.value, nodeId)
  if (!parent) return
  const id = 'n' + Date.now()
  const idx = parent.children.findIndex(c => c.id === nodeId)
  parent.children.splice(idx + 1, 0, { id, topic: '新节点', children: [] })
  pushHistory()
  buildLayout(); scheduleSave()
}

function deleteNode(nodeId: string) {
  if (nodeId === root.value.id) return
  const parent = findParent(root.value, nodeId)
  if (!parent) return
  parent.children = parent.children.filter(c => c.id !== nodeId)
  pushHistory()
  buildLayout(); scheduleSave()
}

function updateTopic(nodeId: string, topic: string) {
  const node = findNode(root.value, nodeId)
  if (node) { node.topic = topic }
  buildLayout(); scheduleSave()
}

// History
function pushHistory() {
  history.value = history.value.slice(0, historyIdx.value + 1)
  history.value.push(JSON.stringify(root.value))
  historyIdx.value++
}
function undo() {
  if (historyIdx.value <= 0) return
  historyIdx.value--
  root.value = JSON.parse(history.value[historyIdx.value])
  buildLayout()
}
function redo() {
  if (historyIdx.value >= history.value.length - 1) return
  historyIdx.value++
  root.value = JSON.parse(history.value[historyIdx.value])
  buildLayout()
}

// SVG helpers
function bezierPath(x1: number, y1: number, x2: number, y2: number): string {
  const mx = (x1 + x2) / 2
  return `M ${x1} ${y1} C ${mx} ${y1}, ${mx} ${y2}, ${x2} ${y2}`
}

// Events
function handleSvgMouseDown(e: MouseEvent) {
  if (e.button === 0 && (e.target as SVGElement)?.closest('.mm-bg')) {
    panning.value = true; panStart.value = { x: e.clientX, y: e.clientY }
  }
}
function handleSvgMouseMove(e: MouseEvent) {
  if (!panning.value) return
  const dx = (e.clientX - panStart.value.x) / zoom.value
  const dy = (e.clientY - panStart.value.y) / zoom.value
  viewBox.value.x -= dx; viewBox.value.y -= dy
  panStart.value = { x: e.clientX, y: e.clientY }
}
function handleSvgMouseUp() { panning.value = false }
function handleWheel(e: WheelEvent) {
  e.preventDefault()
  const d = e.deltaY > 0 ? 0.9 : 1.1
  zoom.value = Math.max(0.3, Math.min(3, zoom.value * d))
  viewBox.value.w = 1200 / zoom.value
  viewBox.value.h = 700 / zoom.value
}

function selectNode(nodeId: string) { selectedId.value = nodeId; menu.value.visible = false }
function startEdit(nodeId: string) {
  const node = findNode(root.value, nodeId)
  if (!node) return
  editingId.value = nodeId; editText.value = node.topic
}
function finishEdit() {
  if (editingId.value && editText.value.trim()) {
    updateTopic(editingId.value, editText.value.trim())
  }
  editingId.value = null
}

function showMenu(e: MouseEvent, nodeId: string) {
  e.preventDefault(); e.stopPropagation()
  menu.value = { visible: true, x: e.clientX, y: e.clientY, nodeId }
}
function closeMenu() { menu.value.visible = false }

// Export
function exportPNG() {
  const svg = document.querySelector('.mindmap-svg') as SVGElement
  if (!svg) return
  const clone = svg.cloneNode(true) as SVGElement
  clone.setAttribute('viewBox', `0 0 ${svgW.value} ${svgH.value}`)
  const data = new XMLSerializer().serializeToString(clone)
  const img = new Image()
  img.onload = () => {
    const canvas = document.createElement('canvas')
    canvas.width = svgW.value; canvas.height = svgH.value
    canvas.getContext('2d')!.fillStyle = themeColors[theme.value].bg
    canvas.getContext('2d')!.fillRect(0, 0, canvas.width, canvas.height)
    canvas.getContext('2d')!.drawImage(img, 0, 0)
    const a = document.createElement('a'); a.download = 'mindmap.png'
    a.href = canvas.toDataURL(); a.click()
  }
  img.src = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(data)))
}

async function handleGenerateFromDoc() {
  loading.value = true
  try {
    const data = await generateFromDoc(props.resourceId)
    if (data?.mindJson) {
      root.value = JSON.parse(data.mindJson)
      pushHistory(); buildLayout()
      ElMessage.success('已从文档生成')
    }
  } catch (e: any) { ElMessage.error(e.message || '生成失败') } finally { loading.value = false }
}

// Init
async function load() {
  loading.value = true
  try {
    const data = await getMindmap(props.resourceId)
    if (data?.mindJson) {
      root.value = JSON.parse(data.mindJson)
    }
  } catch { /* new mindmap */ }
  pushHistory(); buildLayout()
  saveStatus.value = 'saved'; loading.value = false
}

onMounted(() => { load(); document.addEventListener('click', closeMenu) })
onUnmounted(() => { if (saveTimer) clearTimeout(saveTimer); document.removeEventListener('click', closeMenu) })
watch(() => props.resourceId, () => { load() })

const t = computed(() => themeColors[theme.value])
</script>

<template>
  <div class="mindmap-editor" v-loading="loading">
    <!-- Toolbar -->
    <div class="toolbar">
      <span class="tb-title">思维导图</span>
      <div class="toolbar-divider"></div>
      <button class="tb-btn" title="添加子节点" @click="selectedId && addChild(selectedId)" :disabled="!selectedId"><el-icon :size="14"><Plus /></el-icon> 子节点</button>
      <button class="tb-btn" title="添加同级节点" @click="selectedId && addSibling(selectedId)" :disabled="!selectedId || selectedId === root.id">同级</button>
      <button class="tb-btn" title="删除" @click="selectedId && deleteNode(selectedId)" :disabled="!selectedId || selectedId === root.id"><el-icon :size="14"><Delete /></el-icon></button>
      <div class="toolbar-divider"></div>
      <button class="tb-btn" title="撤销" @click="undo"><el-icon :size="14"><RefreshLeft /></el-icon></button>
      <button class="tb-btn" title="重做" @click="redo"><el-icon :size="14"><RefreshRight /></el-icon></button>
      <div class="toolbar-divider"></div>
      <select v-model="theme" class="tb-select">
        <option value="default">默认</option>
        <option value="simple">简约</option>
        <option value="dark">深色</option>
        <option value="ocean">海洋</option>
        <option value="forest">森林</option>
      </select>
      <div class="toolbar-divider"></div>
      <button class="tb-btn" @click="exportPNG">📷 导出 PNG</button>
      <button class="tb-btn" @click="handleGenerateFromDoc">📄 从文档生成</button>
      <div class="toolbar-spacer"></div>
      <span class="save-status" :class="saveStatus">{{ {saved:'已保存',saving:'保存中...',unsaved:'未保存'}[saveStatus] }}</span>
      <button class="tb-btn save-btn" @click="doSave" :disabled="saving">保存</button>
    </div>

    <!-- SVG Mindmap -->
    <div class="mm-canvas" :style="{background: t.bg}">
      <svg
        class="mindmap-svg"
        :viewBox="`${viewBox.x} ${viewBox.y} ${viewBox.w} ${viewBox.h}`"
        @mousedown="handleSvgMouseDown" @mousemove="handleSvgMouseMove" @mouseup="handleSvgMouseUp"
        @wheel="handleWheel" @contextmenu.prevent
      >
        <rect class="mm-bg" :x="viewBox.x - 2000" :y="viewBox.y - 2000" width="5000" height="5000" fill="transparent" />

        <!-- Lines -->
        <template v-for="n in nodes" :key="'l'+n.node.id">
          <path
            v-if="n.parentId"
            :d="bezierPath(
              nodes.find(p => p.node.id === n.parentId)?.x! + 120,
              nodes.find(p => p.node.id === n.parentId)?.y! + 22,
              n.x, n.y + 22
            )"
            fill="none" :stroke="t.line" stroke-width="2"
          />
        </template>

        <!-- Nodes -->
        <template v-for="n in nodes" :key="n.node.id">
          <!-- Edit mode -->
          <foreignObject v-if="editingId === n.node.id" :x="n.x" :y="n.y" width="200" height="60">
            <input
              v-model="editText"
              class="mm-edit-input"
              @blur="finishEdit"
              @keyup.enter="finishEdit"
              @keyup.escape="editingId = null"
              autofocus
            />
          </foreignObject>

          <!-- Display mode -->
          <g v-else @click="selectNode(n.node.id)" @dblclick="startEdit(n.node.id)" @contextmenu="showMenu($event, n.node.id)" style="cursor:pointer">
            <rect
              :x="n.x" :y="n.y" width="120" height="44" rx="8"
              :fill="n.node.id === selectedId ? getNodeColor(n.depth) : t.node"
              :stroke="n.node.id === root.id ? getNodeColor(n.depth) : getNodeColor(n.depth)"
              :stroke-width="n.node.id === selectedId || n.node.id === root.id ? 2.5 : 1.5"
              :style="{ filter: n.node.id === selectedId ? 'drop-shadow(0 2px 8px rgba(0,0,0,0.12))' : 'none' }"
            />
            <text
              :x="n.x + 60" :y="n.y + 27" text-anchor="middle"
              :fill="n.node.id === selectedId ? '#fff' : t.text"
              font-size="13" font-weight="500"
              style="pointer-events:none"
            >{{ n.node.topic.length > 10 ? n.node.topic.slice(0,10)+'..' : n.node.topic }}</text>
          </g>
        </template>
      </svg>
    </div>

    <!-- Context Menu -->
    <Teleport to="body">
      <div v-if="menu.visible" class="mm-menu" :style="{left:menu.x+'px',top:menu.y+'px'}" @click.stop>
        <div class="mm-menu-item" @click="addChild(menu.nodeId);closeMenu()"><el-icon :size="13"><Plus /></el-icon> 添加子节点</div>
        <div class="mm-menu-item" @click="addSibling(menu.nodeId);closeMenu()" v-if="menu.nodeId !== root.id">添加同级</div>
        <div class="mm-menu-item" @click="startEdit(menu.nodeId);closeMenu()">编辑文字</div>
        <div class="mm-menu-divider" v-if="menu.nodeId !== root.id"></div>
        <div class="mm-menu-item mm-menu-item--danger" @click="deleteNode(menu.nodeId);closeMenu()" v-if="menu.nodeId !== root.id">删除</div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.mindmap-editor { display: flex; flex-direction: column; height: 100%; background: #fff; }
.toolbar {
  display: flex; align-items: center; gap: 4px; padding: 8px 16px;
  background: #fafbfc; border-bottom: 1px solid #e5e6eb; flex-shrink: 0; flex-wrap: wrap;
}
.tb-title { font-size: 14px; font-weight: 600; color: #1f2329; margin-right: 8px; }
.toolbar-divider { width: 1px; height: 20px; background: #e5e6eb; margin: 0 6px; }
.toolbar-spacer { flex: 1; }
.tb-btn {
  height: 30px; border: none; border-radius: 6px; background: transparent;
  font-size: 12px; color: #646a73; cursor: pointer; display: flex; align-items: center; gap: 4px; padding: 0 10px;
  transition: all 0.12s ease;
}
.tb-btn:hover:not(:disabled) { background: #e8eaed; color: #1f2329; }
.tb-btn:disabled { opacity: 0.4; cursor: default; }
.tb-select {
  height: 30px; border: 1px solid #e5e6eb; border-radius: 6px; font-size: 12px; padding: 0 8px; color: #646a73; background: #fff; outline: none;
}
.save-status { font-size: 12px; color: #8f959e; min-width: 56px; text-align: right; }
.save-status.unsaved { color: #ff8f1f; }
.save-status.saving { color: #3370FF; }
.save-btn { background: #3370FF; color: #fff; font-weight: 500; }
.save-btn:hover { background: #2b5fd9; }

.mm-canvas { flex: 1; overflow: hidden; }
.mindmap-svg { width: 100%; height: 100%; display: block; }

.mm-edit-input {
  width: 180px; height: 36px; border: 2px solid #3370FF; border-radius: 6px;
  padding: 4px 10px; font-size: 14px; outline: none; font-family: inherit;
}

.mm-menu {
  position: fixed; z-index: 9999; background: #fff; border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.12); padding: 6px; min-width: 150px;
}
.mm-menu-item {
  display: flex; align-items: center; gap: 8px; padding: 8px 12px; border-radius: 6px;
  font-size: 13px; color: #1f2329; cursor: pointer; transition: background 0.12s;
}
.mm-menu-item:hover { background: #f0f1f3; }
.mm-menu-item--danger { color: #e06060; }
.mm-menu-item--danger:hover { background: #fef0f0; }
.mm-menu-divider { height: 1px; background: #e5e6eb; margin: 4px 8px; }
</style>
