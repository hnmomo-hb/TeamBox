<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import { Placeholder } from '@tiptap/extension-placeholder'
import { Table } from '@tiptap/extension-table'
import { TableRow } from '@tiptap/extension-table-row'
import { TableCell } from '@tiptap/extension-table-cell'
import { TableHeader } from '@tiptap/extension-table-header'
import { Image } from '@tiptap/extension-image'
import { Link } from '@tiptap/extension-link'
import { Underline } from '@tiptap/extension-underline'
import { TaskList } from '@tiptap/extension-task-list'
import { TaskItem } from '@tiptap/extension-task-item'
import { Highlight } from '@tiptap/extension-highlight'
import { TextAlign } from '@tiptap/extension-text-align'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDocContent, saveDocContent, getVersionList } from '@/api/doc'
import type { VersionItem } from '@/types/doc'

const props = defineProps<{ resourceId: number }>()

const saving = ref(false)
const saveStatus = ref<'已保存' | '保存中...' | '未保存'>('已保存')
const statusClass = ref('saved')
const versionPanel = ref(false)
const versions = ref<VersionItem[]>([])
const loading = ref(false)

let saveTimer: ReturnType<typeof setTimeout> | null = null

const editor = useEditor({
  extensions: [
    StarterKit,
    Placeholder.configure({ placeholder: '开始输入内容...' }),
    Table.configure({ resizable: true }),
    TableRow, TableCell, TableHeader,
    Image.configure({ allowBase64: true }),
    Link.configure({ openOnClick: false }),
    Underline,
    TaskList, TaskItem.configure({ nested: true }),
    Highlight,
    TextAlign.configure({ types: ['heading', 'paragraph'] }),
  ],
  editorProps: { attributes: { class: 'tiptap-body' } },
  onUpdate: () => { scheduleSave() },
})

function setStatus(s: typeof saveStatus.value, cls: string) {
  saveStatus.value = s
  statusClass.value = cls
}

function scheduleSave() {
  setStatus('未保存', 'unsaved')
  if (saveTimer) clearTimeout(saveTimer)
  saveTimer = setTimeout(() => handleSave(), 3000)
}

async function handleSave() {
  if (!editor.value) return
  setStatus('保存中...', 'saving')
  saving.value = true
  try {
    const json = JSON.stringify(editor.value.getJSON())
    const text = editor.value.getText()
    await saveDocContent(props.resourceId, { contentJson: json, plainText: text })
    setStatus('已保存', 'saved')
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
    setStatus('未保存', 'unsaved')
  } finally {
    saving.value = false
  }
}

async function loadContent() {
  loading.value = true
  try {
    const doc = await getDocContent(props.resourceId)
    if (doc && doc.contentJson) {
      try {
        const json = JSON.parse(doc.contentJson)
        editor.value?.commands.setContent(json)
      } catch {
        editor.value?.commands.setContent(doc.contentJson)
      }
    } else {
      editor.value?.commands.setContent('')
    }
    setStatus('已保存', 'saved')
  } catch {
    // 新文档，无内容
    editor.value?.commands.setContent('')
    setStatus('已保存', 'saved')
  } finally {
    loading.value = false
  }
}

async function loadVersions() {
  try {
    versions.value = await getVersionList(props.resourceId)
  } catch { versions.value = [] }
}

function addImage() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = (e: any) => {
    const file = e.target?.files?.[0]
    if (!file) return
    const reader = new FileReader()
    reader.onload = () => {
      editor.value?.chain().focus().setImage({ src: reader.result as string }).run()
    }
    reader.readAsDataURL(file)
  }
  input.click()
}

function addLink() {
  ElMessageBox.prompt('请输入链接地址', '插入链接', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: 'https://...',
  }).then(({ value }) => {
    if (value) { editor.value?.chain().focus().setLink({ href: value }).run() }
  }).catch(() => {})
}

function addTable() {
  editor.value?.chain().focus().insertTable({ rows: 3, cols: 3, withHeaderRow: true }).run()
}

function toggleVersionPanel() {
  versionPanel.value = !versionPanel.value
  if (versionPanel.value) loadVersions()
}

onMounted(() => { loadContent() })

onUnmounted(() => {
  if (saveTimer) clearTimeout(saveTimer)
  editor.value?.destroy()
})

watch(() => props.resourceId, () => { loadContent() })

defineExpose({ editor })
</script>

<template>
  <div class="doc-editor" v-loading="loading">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-group">
        <button class="tb-btn" title="加粗" @click="editor?.chain().focus().toggleBold().run()" :class="{ active: editor?.isActive('bold') }"><b>B</b></button>
        <button class="tb-btn" title="斜体" @click="editor?.chain().focus().toggleItalic().run()" :class="{ active: editor?.isActive('italic') }"><i>I</i></button>
        <button class="tb-btn" title="下划线" @click="editor?.chain().focus().toggleUnderline().run()" :class="{ active: editor?.isActive('underline') }"><u>U</u></button>
        <button class="tb-btn" title="删除线" @click="editor?.chain().focus().toggleStrike().run()" :class="{ active: editor?.isActive('strike') }"><s>S</s></button>
        <button class="tb-btn" title="高亮" @click="editor?.chain().focus().toggleHighlight().run()" :class="{ active: editor?.isActive('highlight') }">H</button>
      </div>
      <div class="toolbar-divider"></div>
      <div class="toolbar-group">
        <button class="tb-btn" title="标题1" @click="editor?.chain().focus().toggleHeading({level:1}).run()" :class="{ active: editor?.isActive('heading',{level:1}) }">H1</button>
        <button class="tb-btn" title="标题2" @click="editor?.chain().focus().toggleHeading({level:2}).run()" :class="{ active: editor?.isActive('heading',{level:2}) }">H2</button>
        <button class="tb-btn" title="标题3" @click="editor?.chain().focus().toggleHeading({level:3}).run()" :class="{ active: editor?.isActive('heading',{level:3}) }">H3</button>
      </div>
      <div class="toolbar-divider"></div>
      <div class="toolbar-group">
        <button class="tb-btn" title="无序列表" @click="editor?.chain().focus().toggleBulletList().run()" :class="{ active: editor?.isActive('bulletList') }">•≡</button>
        <button class="tb-btn" title="有序列表" @click="editor?.chain().focus().toggleOrderedList().run()" :class="{ active: editor?.isActive('orderedList') }">1.</button>
        <button class="tb-btn" title="任务列表" @click="editor?.chain().focus().toggleTaskList().run()" :class="{ active: editor?.isActive('taskList') }">☑</button>
        <button class="tb-btn" title="引用" @click="editor?.chain().focus().toggleBlockquote().run()" :class="{ active: editor?.isActive('blockquote') }">❞</button>
        <button class="tb-btn" title="代码块" @click="editor?.chain().focus().toggleCodeBlock().run()" :class="{ active: editor?.isActive('codeBlock') }">&lt;/&gt;</button>
      </div>
      <div class="toolbar-divider"></div>
      <div class="toolbar-group">
        <button class="tb-btn" title="插入表格" @click="addTable">⊞</button>
        <button class="tb-btn" title="插入图片" @click="addImage">🖼</button>
        <button class="tb-btn" title="插入链接" @click="addLink">🔗</button>
      </div>
      <div class="toolbar-divider"></div>
      <div class="toolbar-group">
        <button class="tb-btn" title="左对齐" @click="editor?.chain().focus().setTextAlign('left').run()" :class="{ active: editor?.isActive({textAlign:'left'}) }">⇤</button>
        <button class="tb-btn" title="居中" @click="editor?.chain().focus().setTextAlign('center').run()" :class="{ active: editor?.isActive({textAlign:'center'}) }">⇔</button>
        <button class="tb-btn" title="右对齐" @click="editor?.chain().focus().setTextAlign('right').run()" :class="{ active: editor?.isActive({textAlign:'right'}) }">⇥</button>
      </div>
      <div class="toolbar-divider"></div>
      <div class="toolbar-group">
        <button class="tb-btn" title="撤销" @click="editor?.chain().focus().undo().run()">↩</button>
        <button class="tb-btn" title="重做" @click="editor?.chain().focus().redo().run()">↪</button>
      </div>
      <div class="toolbar-spacer"></div>

      <!-- 保存 & 版本 -->
      <div class="toolbar-right">
        <span class="save-status" :class="statusClass">{{ saveStatus }}</span>
        <button class="tb-btn save-btn" @click="handleSave" :disabled="saving">保存</button>
        <button class="tb-btn" title="版本历史" @click="toggleVersionPanel" :class="{ active: versionPanel }">📋</button>
      </div>
    </div>

    <!-- 编辑区域 -->
    <div class="editor-area">
      <div class="editor-container">
        <EditorContent :editor="editor" />
      </div>

      <!-- 版本历史面板 -->
      <aside v-if="versionPanel" class="version-panel">
        <h4 class="vp-title">版本历史</h4>
        <div class="vp-list">
          <div v-for="v in versions" :key="v.id" class="vp-item">
            <span class="vp-dot"></span>
            <div>
              <p class="vp-version">v{{ v.versionNumber }}</p>
              <p class="vp-time">{{ v.createTime?.substring(0,16).replace('T',' ') }}</p>
            </div>
          </div>
        </div>
        <p v-if="versions.length === 0" class="vp-empty">暂无版本</p>
      </aside>
    </div>
  </div>
</template>

<style scoped lang="scss">
.doc-editor {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #fff;
}

// --- 工具栏 ---
.toolbar {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  background: #fafbfc;
  border-bottom: 1px solid #e5e6eb;
  flex-wrap: wrap;
  min-height: 44px;
  z-index: 10;
}

.toolbar-group {
  display: flex;
  gap: 2px;
}

.toolbar-divider {
  width: 1px;
  height: 20px;
  background: #e5e6eb;
  margin: 0 6px;
}

.toolbar-spacer {
  flex: 1;
}

.tb-btn {
  width: 32px;
  height: 30px;
  border: none;
  border-radius: 6px;
  background: transparent;
  font-size: 13px;
  color: #646a73;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.12s ease;

  &:hover { background: #e8eaed; color: #1f2329; }
  &.active { background: #3370FF; color: #fff; }
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.save-status {
  font-size: 12px;
  color: #8f959e;
  min-width: 48px;
  text-align: right;
  &.unsaved { color: #ff8f1f; }
  &.saving { color: #3370FF; }
}

.save-btn {
  width: auto;
  padding: 0 12px;
  font-size: 12px;
  font-weight: 500;
  background: #3370FF;
  color: #fff;
  &:hover { background: #2b5fd9; }
}

// --- 编辑区 ---
.editor-area {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.editor-container {
  flex: 1;
  overflow-y: auto;
  padding: 32px 0;
}

:deep(.tiptap-body) {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 48px;
  min-height: 400px;
  font-size: 15px;
  line-height: 1.8;
  color: #1f2329;
  outline: none;

  p { margin: 0 0 8px; }

  h1 { font-size: 24px; font-weight: 700; margin: 24px 0 12px; }
  h2 { font-size: 20px; font-weight: 600; margin: 20px 0 10px; }
  h3 { font-size: 17px; font-weight: 600; margin: 16px 0 8px; }

  ul, ol { padding-left: 24px; margin: 8px 0; }
  li { margin-bottom: 4px; }

  blockquote {
    border-left: 3px solid #3370FF;
    padding: 8px 16px;
    margin: 12px 0;
    background: #f5f6f8;
    border-radius: 4px;
    color: #646a73;
  }

  pre {
    background: #1e1e2f;
    color: #c9cdd4;
    padding: 16px;
    border-radius: 8px;
    overflow-x: auto;
    font-size: 13px;
    line-height: 1.6;
    code { background: none; color: inherit; padding: 0; }
  }

  code {
    background: #f0f1f3;
    color: #e06060;
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 13px;
  }

  table {
    border-collapse: collapse;
    width: 100%;
    margin: 12px 0;
    th, td {
      border: 1px solid #e5e6eb;
      padding: 8px 12px;
      text-align: left;
    }
    th { background: #f5f6f8; font-weight: 600; }
  }

  img { max-width: 100%; border-radius: 6px; }

  a { color: #3370FF; text-decoration: underline; }

  mark { background: #fff2cc; padding: 1px 4px; border-radius: 2px; }

  ul[data-type="taskList"] {
    list-style: none;
    padding: 0;
    li {
      display: flex;
      align-items: flex-start;
      gap: 8px;
      label { margin-top: 2px; }
    }
  }

  p.is-editor-empty:first-child::before {
    content: attr(data-placeholder);
    color: #c9cdd4;
    pointer-events: none;
    float: left;
    height: 0;
  }
}

// --- 版本面板 ---
.version-panel {
  width: 220px;
  min-width: 220px;
  border-left: 1px solid #e5e6eb;
  background: #fafbfc;
  padding: 16px;
  overflow-y: auto;
}

.vp-title {
  font-size: 13px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 16px;
}

.vp-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.vp-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 6px 0;
}

.vp-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3370FF;
  margin-top: 5px;
  flex-shrink: 0;
}

.vp-version {
  font-size: 13px;
  color: #1f2329;
  font-weight: 500;
}

.vp-time {
  font-size: 11px;
  color: #8f959e;
}

.vp-empty {
  font-size: 12px;
  color: #c9cdd4;
  text-align: center;
  padding: 24px 0;
}
</style>
