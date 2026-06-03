<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { HotTable } from '@handsontable/vue3'
import { registerAllModules } from 'handsontable/registry'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { getSheetData, saveSheetData, getSheetVersions, importExcelApi } from '@/api/sheet'
import type { SheetVersion } from '@/types/sheet'
import 'handsontable/styles/handsontable.css'
import 'handsontable/styles/ht-theme-main.css'

registerAllModules()

const props = defineProps<{ resourceId: number }>()

const loading = ref(true)
const saving = ref(false)
const saveStatus = ref<'saved' | 'saving' | 'unsaved'>('saved')
const versionPanel = ref(false)
const versions = ref<SheetVersion[]>([])
const hotKey = ref(0)
const hotRef = ref<any>(null)

const emptyRow = () => ['', '', '', '', '', '', '', '', '', '', '', '']
const makeEmptyData = () => Array.from({ length: 20 }, () => emptyRow())

const settings = {
  data: makeEmptyData(),
  colHeaders: true,
  rowHeaders: true,
  height: 'auto',
  licenseKey: 'non-commercial-and-evaluation',
  stretchH: 'all' as const,
  contextMenu: true,
  manualColumnResize: true,
  manualRowResize: true,
  minRows: 20,
  minCols: 12,
  afterChange: (_c: any, _s: string) => { scheduleSave() },
}

let saveTimer: ReturnType<typeof setTimeout> | null = null

function scheduleSave() {
  saveStatus.value = 'unsaved'
  if (saveTimer) clearTimeout(saveTimer)
  saveTimer = setTimeout(() => handleSave(), 5000)
}

async function handleSave() {
  const hot = hotRef.value?.hotInstance
  if (!hot) return
  saveStatus.value = 'saving'
  saving.value = true
  try {
    const json = JSON.stringify({ data: hot.getData() })
    await saveSheetData(props.resourceId, json)
    saveStatus.value = 'saved'
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
    saveStatus.value = 'unsaved'
  } finally {
    saving.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    const doc = await getSheetData(props.resourceId)
    if (doc?.sheetJson) {
      const parsed = JSON.parse(doc.sheetJson)
      if (parsed.data?.length > 0) {
        settings.data = parsed.data
      } else {
        settings.data = makeEmptyData()
      }
    } else {
      settings.data = makeEmptyData()
    }
  } catch {
    settings.data = makeEmptyData()
  }
  hotKey.value++
  saveStatus.value = 'saved'
  loading.value = false
}

async function loadVersions() {
  try { versions.value = await getSheetVersions(props.resourceId) } catch { versions.value = [] }
}

async function handleImport() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx'
  input.onchange = async (e: any) => {
    const file = e.target?.files?.[0]
    if (!file) return
    loading.value = true
    try {
      const result = await importExcelApi(props.resourceId, file)
      if (result?.sheetJson) {
        const parsed = JSON.parse(result.sheetJson)
        if (parsed.data?.length > 0) {
          settings.data = parsed.data
          hotKey.value++
        }
      }
      ElMessage.success('导入成功')
      saveStatus.value = 'saved'
    } catch (err: any) {
      ElMessage.error(err.message || '导入失败')
    } finally {
      loading.value = false
    }
  }
  input.click()
}

async function handleExport() {
  try {
    const res = await request.get(`/sheets/${props.resourceId}/export`, { responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url; a.download = 'export.xlsx'
    document.body.appendChild(a); a.click(); document.body.removeChild(a)
    URL.revokeObjectURL(url)
  } catch { ElMessage.error('导出失败') }
}

function toggleVersionPanel() {
  versionPanel.value = !versionPanel.value
  if (versionPanel.value) loadVersions()
}

onMounted(() => { loadData() })
onUnmounted(() => { if (saveTimer) clearTimeout(saveTimer) })
watch(() => props.resourceId, () => { loadData() })
</script>

<template>
  <div class="sheet-editor" v-loading="loading">
    <!-- 工具栏 -->
    <div class="toolbar">
      <span class="tb-title">电子表格</span>
      <div class="toolbar-spacer"></div>
      <button class="tb-btn" title="导入Excel" @click="handleImport">📥 导入</button>
      <button class="tb-btn" title="导出Excel" @click="handleExport">📤 导出</button>
      <div class="toolbar-divider"></div>
      <span class="save-status" :class="saveStatus">{{
        { saved: '已保存', saving: '保存中...', unsaved: '未保存' }[saveStatus]
      }}</span>
      <button class="tb-btn save-btn" @click="handleSave" :disabled="saving">保存</button>
      <button class="tb-btn" title="版本历史" @click="toggleVersionPanel" :class="{ active: versionPanel }">📋</button>
    </div>

    <div class="sheet-area">
      <div class="sheet-container">
        <HotTable ref="hotRef" :key="hotKey" :settings="settings" />
      </div>

      <aside v-if="versionPanel" class="version-panel">
        <h4 class="vp-title">版本历史</h4>
        <div class="vp-list">
          <div v-for="v in versions" :key="v.id" class="vp-item">
            <span class="vp-dot"></span>
            <div>
              <p class="vp-version">v{{ v.versionNumber }}</p>
              <p class="vp-time">{{ v.createTime?.substring(0, 16).replace('T', ' ') }}</p>
            </div>
          </div>
        </div>
        <p v-if="versions.length === 0" class="vp-empty">暂无版本</p>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.sheet-editor { display: flex; flex-direction: column; height: 100%; background: #fff; }

.toolbar {
  display: flex; align-items: center; gap: 6px;
  padding: 8px 16px; background: #fafbfc;
  border-bottom: 1px solid #e5e6eb; flex-shrink: 0; min-height: 42px;
}
.tb-title { font-size: 13px; font-weight: 600; color: #1f2329; margin-right: 8px; }
.toolbar-spacer { flex: 1; }
.toolbar-divider { width: 1px; height: 20px; background: #e5e6eb; margin: 0 6px; }
.tb-btn {
  height: 30px; border: none; border-radius: 6px; background: transparent;
  font-size: 12px; color: #646a73; cursor: pointer;
  display: flex; align-items: center; gap: 4px; padding: 0 10px;
  transition: all 0.12s ease;
}
.tb-btn:hover { background: #e8eaed; color: #1f2329; }
.tb-btn.active { background: #3370FF; color: #fff; }
.save-status { font-size: 12px; color: #8f959e; min-width: 56px; text-align: right; }
.save-status.unsaved { color: #ff8f1f; }
.save-status.saving { color: #3370FF; }
.save-btn { background: #3370FF; color: #fff; font-weight: 500; }
.save-btn:hover { background: #2b5fd9; }

.sheet-area { flex: 1; display: flex; overflow: hidden; min-height: 0; }
.sheet-container { flex: 1; overflow: auto; min-height: 0; }

.version-panel {
  width: 220px; min-width: 220px; border-left: 1px solid #e5e6eb;
  background: #fafbfc; padding: 16px; overflow-y: auto;
}
.vp-title { font-size: 13px; font-weight: 600; color: #1f2329; margin-bottom: 16px; }
.vp-list { display: flex; flex-direction: column; gap: 4px; }
.vp-item { display: flex; align-items: flex-start; gap: 10px; padding: 6px 0; }
.vp-dot { width: 8px; height: 8px; border-radius: 50%; background: #3370FF; margin-top: 5px; flex-shrink: 0; }
.vp-version { font-size: 13px; color: #1f2329; font-weight: 500; }
.vp-time { font-size: 11px; color: #8f959e; }
.vp-empty { font-size: 12px; color: #c9cdd4; text-align: center; padding: 24px 0; }
</style>
