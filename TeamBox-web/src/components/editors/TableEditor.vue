<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import type { FieldDefinition, RowData, ViewType } from '@/types/table'
import { getSchema, getRows, addRow, updateRow, deleteRow, addField, removeField } from '@/api/table'

const props = defineProps<{ resourceId: number }>()

const loading = ref(true)
const fields = ref<FieldDefinition[]>([])
const rows = ref<RowData[]>([])
const viewType = ref<ViewType>('table')
const kanbanGroupField = ref('f2')
const calendarDateField = ref('f5')
const adding = ref(false)

// Add field
const addFieldVisible = ref(false)
const addFieldForm = ref({ name: '', type: 'text', options: '' })

// Row detail
const detailRow = ref<RowData | null>(null)

async function load() {
  loading.value = true
  try {
    const [s, r] = await Promise.all([getSchema(props.resourceId), getRows(props.resourceId)])
    fields.value = s || []; rows.value = r || []
  } catch { fields.value = []; rows.value = [] } finally { loading.value = false }
}

// Cell helpers
function cellDisplay(row: RowData, f: FieldDefinition): any {
  return row.rowData[f.fieldId]
}

function cellInputType(f: FieldDefinition): string {
  if (f.type === 'number') return 'number'
  return 'text'
}

async function handleCellChange(row: RowData, fieldId: string, value: any) {
  const newData = { ...row.rowData, [fieldId]: value }
  try { await updateRow(props.resourceId, row.id, newData); row.rowData = newData; forceRefresh() }
  catch (e: any) { ElMessage.error('保存失败') }
}

async function handleCheckboxChange(row: RowData, fieldId: string, value: boolean) {
  const newData = { ...row.rowData, [fieldId]: value }
  try { await updateRow(props.resourceId, row.id, newData); row.rowData = newData; forceRefresh() } catch {}
}

function getSelectColor(val: string): string {
  const colors: Record<string,string> = {'待开始':'#8f959e','进行中':'#3370FF','已完成':'#00B578','高':'#F53F3F','中':'#FF8F1F','低':'#8f959e','Done':'#00B578','InProgress':'#3370FF','Todo':'#8f959e'}
  return colors[val] || '#3370FF'
}

// Add field
async function handleAddField() {
  if (!addFieldForm.value.name) { ElMessage.warning('请输入字段名'); return }
  const opts = addFieldForm.value.options ? addFieldForm.value.options.split(',').map(s => s.trim()).filter(Boolean) : undefined
  try { await addField(props.resourceId, { name: addFieldForm.value.name, type: addFieldForm.value.type, options: opts }); addFieldVisible.value = false; addFieldForm.value = { name: '', type: 'text', options: '' }; await load() }
  catch (e: any) { ElMessage.error('添加失败') }
}
async function handleRemoveField(fieldId: string, name: string) {
  try { await ElMessageBox.confirm(`删除${name}?`, '确认', { type: 'warning' }); await removeField(props.resourceId, fieldId); await load() } catch {}
}

// Add row dialog
const addRowVisible = ref(false)
const addRowForm = ref<Record<string,any>>({})

// Row CRUD
function openAddRowDialog() {
  const data: Record<string,any> = {}
  fields.value.forEach(f => {
    if (f.type === 'checkbox') data[f.fieldId] = false
    else if (f.type === 'select' && f.options?.length) data[f.fieldId] = f.options[0]
    else data[f.fieldId] = ''
  })
  addRowForm.value = data; addRowVisible.value = true
}
async function handleAddRow() {
  adding.value = true
  try {
    await addRow(props.resourceId, addRowForm.value)
    addRowVisible.value = false
    await load()
  } catch (e: any) { ElMessage.error('添加失败') } finally { adding.value = false }
}
async function handleDeleteRow(rowId: number) {
  try { await ElMessageBox.confirm('删除?', '确认', { type: 'warning' }); await deleteRow(props.resourceId, rowId); await load() } catch {}
}

// Force reactivity refresh after any mutation
function forceRefresh() {
  rows.value = [...rows.value]
}

// Kanban
const kanbanColumns = computed(() => {
  const gf = fields.value.find(f => f.fieldId === kanbanGroupField.value)
  if (!gf?.options) return []
  return gf.options.map(opt => ({
    label: opt, value: opt,
    cards: rows.value.filter(r => r.rowData[kanbanGroupField.value] === opt)
  }))
})
const kanbanTitleField = computed(() => fields.value.find(f => f.type === 'text')?.fieldId || fields.value[0]?.fieldId)

async function moveKanban(rowId: number, newValue: string) {
  const row = rows.value.find(r => r.id === rowId); if (!row) return
  row.rowData = { ...row.rowData, [kanbanGroupField.value]: newValue }
  try { await updateRow(props.resourceId, rowId, row.rowData); forceRefresh() } catch { await load() }
}

// Calendar
const calYear = ref(new Date().getFullYear())
const calMonth = ref(new Date().getMonth() + 1)
const calDays = computed(() => {
  const lastDay = new Date(calYear.value, calMonth.value, 0)
  const firstDow = new Date(calYear.value, calMonth.value-1, 1).getDay()
  const days: { date: number; isPadding: boolean; dateStr: string; cards: RowData[] }[] = []
  for (let i = 0; i < firstDow; i++) days.push({ date: 0, isPadding: true, dateStr: '', cards: [] })
  for (let d = 1; d <= lastDay.getDate(); d++) {
    const ds = `${calYear.value}-${String(calMonth.value).padStart(2,'0')}-${String(d).padStart(2,'0')}`
    days.push({ date: d, isPadding: false, dateStr: ds,
      cards: rows.value.filter(r => { const v = r.rowData[calendarDateField.value]; return v && String(v).startsWith(ds) })
    })
  }
  return days
})

const priorityColors: Record<string,string> = {'高':'#F53F3F','中':'#FF8F1F','低':'#8f959e','紧急':'#F53F3F'}

onMounted(load)
watch(() => props.resourceId, load)
</script>

<template>
  <div class="te" v-loading="loading">
    <!-- Toolbar -->
    <div class="te-tb">
      <span class="te-tb-title">应用表格</span>
      <span class="te-tb-switch">
        <span :class="{active:viewType==='table'}" @click="viewType='table'">表格</span>
        <span :class="{active:viewType==='kanban'}" @click="viewType='kanban'">看板</span>
        <span :class="{active:viewType==='calendar'}" @click="viewType='calendar'">日历</span>
      </span>
      <div class="te-tb-spacer"></div>
      <el-button size="small" :icon="Plus" @click="addFieldVisible=true">添加字段</el-button>
      <el-button size="small" :icon="Plus" @click="openAddRowDialog">添加行</el-button>
    </div>

    <!-- TABLE -->
    <div v-if="viewType==='table'" class="te-table-wrap">
      <div class="te-table-scroll">
        <table>
          <thead><tr>
            <th class="th-id">#</th>
            <th v-for="f in fields" :key="f.fieldId">
              <div class="th-cell">{{ f.name }} <span class="th-type">{{ ({text:'Aa',number:'#',select:'☰',date:'📅',checkbox:'☑',progress:'%'} as any)[f.type]||'?' }}</span>
              <el-icon class="th-del" :size="12" @click="handleRemoveField(f.fieldId,f.name)"><Delete /></el-icon></div>
            </th>
            <th class="th-act"></th>
          </tr></thead>
          <tbody><tr v-for="row in rows" :key="row.id">
            <td class="td-id" @click="detailRow=row" style="cursor:pointer">{{ row.id }}</td>
            <td v-for="f in fields" :key="f.fieldId" @dblclick="detailRow=row">
              <el-select v-if="f.type==='select'" :model-value="cellDisplay(row,f)" size="small" clearable @change="(v:any)=>handleCellChange(row,f.fieldId,v)" style="width:100%">
                <el-option v-for="o in (f.options||[])" :key="o" :label="o" :value="o" />
              </el-select>
              <el-checkbox v-else-if="f.type==='checkbox'" :model-value="!!cellDisplay(row,f)" @change="(v:any)=>handleCheckboxChange(row,f.fieldId,v)" />
              <el-date-picker v-else-if="f.type==='date'" :model-value="cellDisplay(row,f)" size="small" type="date" @update:model-value="(v:any)=>handleCellChange(row,f.fieldId,v)" style="width:100%" />
              <div v-else-if="f.type==='progress'" style="display:flex;align-items:center;gap:6px">
                <el-progress :percentage="Number(cellDisplay(row,f))||0" :stroke-width="8" style="flex:1" />
              </div>
              <input v-else class="cell-inp" :value="cellDisplay(row,f)||''" :type="cellInputType(f)" @blur="(e:any)=>handleCellChange(row,f.fieldId,e.target.value)" />
            </td>
            <td class="td-act"><el-button :icon="Delete" text size="small" @click="handleDeleteRow(row.id)" /></td>
          </tr></tbody>
        </table>
      </div>
    </div>

    <!-- KANBAN -->
    <div v-else-if="viewType==='kanban'" class="te-kanban">
      <div class="kb-sel"><span>分组字段:</span>
        <el-select v-model="kanbanGroupField" size="small" style="width:140px">
          <el-option v-for="f in fields.filter(x=>x.type==='select')" :key="f.fieldId" :label="f.name" :value="f.fieldId" />
        </el-select>
      </div>
      <div class="kb-board">
        <div v-for="col in kanbanColumns" :key="col.value" class="kb-col">
          <div class="kb-col-hd"><span class="kb-dot" :style="{background:getSelectColor(col.label)}"></span>{{ col.label }}<span class="kb-n">{{ col.cards.length }}</span></div>
          <div class="kb-cards">
            <div v-for="card in col.cards" :key="card.id" class="kb-card" draggable="true" @dragstart="(e:DragEvent)=>e.dataTransfer?.setData('rowId',String(card.id))" @dblclick="detailRow=card">
              <p class="kb-ctitle">{{ card.rowData[kanbanTitleField]||'未命名' }}</p>
              <div class="kb-cmeta">
                <span v-if="card.rowData['f4']" class="kb-person">👤 {{ card.rowData['f4'] }}</span>
                <span v-if="card.rowData['f5']" class="kb-date" :style="{color: new Date(card.rowData['f5'])<new Date()?'#F53F3F':'#8f959e'}">📅 {{ card.rowData['f5']?.substring(0,10) }}</span>
              </div>
              <span v-if="card.rowData['f3']" class="kb-pri" :style="{background:(priorityColors[card.rowData['f3']]||'#8f959e')}">{{ card.rowData['f3'] }}</span>
            </div>
          </div>
          <div class="kb-drop" @dragover.prevent @drop="(e:DragEvent)=>{const id=Number(e.dataTransfer?.getData('rowId'));if(id)moveKanban(id,col.value)}">拖放至此</div>
        </div>
      </div>
    </div>

    <!-- CALENDAR -->
    <div v-else-if="viewType==='calendar'" class="te-cal">
      <div class="cal-hd">
        <el-button text @click="calMonth--;if(calMonth<1){calMonth=12;calYear--}">◀</el-button>
        <strong>{{ calYear }}年{{ calMonth }}月</strong>
        <el-button text @click="calMonth++;if(calMonth>12){calMonth=1;calYear++}">▶</el-button>
        <span style="margin-left:12px">日期字段:</span>
        <el-select v-model="calendarDateField" size="small" style="width:140px">
          <el-option v-for="f in fields.filter(x=>x.type==='date')" :key="f.fieldId" :label="f.name" :value="f.fieldId" />
        </el-select>
      </div>
      <div class="cal-grid">
        <div class="cal-wd" v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</div>
        <div v-for="day in calDays" :key="day.date+'-'+day.isPadding" class="cal-day" :class="{muted:day.isPadding}">
          <span class="cal-dn" v-if="!day.isPadding">{{ day.date }}</span>
          <div class="cal-evs">
            <div v-for="c in day.cards" :key="c.id" class="cal-ev" :style="{background:(priorityColors[c.rowData['f3']]||'#3370FF')}" @click="detailRow=c" :title="c.rowData[kanbanTitleField]">
              {{ (c.rowData[kanbanTitleField]||'').slice(0,6) }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Add row dialog -->
    <el-dialog v-model="addRowVisible" title="添加行" width="500px">
      <el-form label-position="top">
        <div class="add-row-fields">
          <div v-for="f in fields" :key="f.fieldId" class="add-row-field">
            <label>{{ f.name }}</label>
            <el-select v-if="f.type==='select'" v-model="addRowForm[f.fieldId]" size="small" style="width:100%">
              <el-option v-for="o in (f.options||[])" :key="o" :label="o" :value="o" />
            </el-select>
            <el-checkbox v-else-if="f.type==='checkbox'" v-model="addRowForm[f.fieldId]" />
            <el-date-picker v-else-if="f.type==='date'" v-model="addRowForm[f.fieldId]" size="small" type="date" style="width:100%" />
            <el-input v-else v-model="addRowForm[f.fieldId]" size="small" :type="f.type==='number'?'number':'text'" />
          </div>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="addRowVisible=false">取消</el-button>
        <el-button type="primary" :loading="adding" @click="handleAddRow">确定添加</el-button>
      </template>
    </el-dialog>

    <!-- Add field dialog -->
    <el-dialog v-model="addFieldVisible" title="添加字段" width="400px">
      <el-form label-position="top">
        <el-form-item label="字段名称"><el-input v-model="addFieldForm.name" placeholder="字段名" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="addFieldForm.type" style="width:100%">
            <el-option label="文本" value="text" /><el-option label="数字" value="number" />
            <el-option label="选择" value="select" /><el-option label="日期" value="date" />
            <el-option label="勾选框" value="checkbox" /><el-option label="进度" value="progress" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="addFieldForm.type==='select'" label="选项(逗号分隔)">
          <el-input v-model="addFieldForm.options" placeholder="选项1, 选项2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addFieldVisible=false">取消</el-button>
        <el-button type="primary" @click="handleAddField">确定</el-button>
      </template>
    </el-dialog>

    <!-- Row detail -->
    <el-dialog :model-value="detailRow !== null" title="记录详情" width="560px" @update:model-value="(v:boolean) => { if(!v) detailRow=null }">
      <template v-if="detailRow">
        <div class="rd-fields">
          <div v-for="f in fields" :key="f.fieldId" class="rd-field">
            <label>{{ f.name }}</label>
            <!-- SELECT -->
            <el-select v-if="f.type==='select'" :model-value="detailRow.rowData[f.fieldId]" size="small" @change="(v:any)=>handleCellChange(detailRow!,f.fieldId,v)" style="width:100%">
              <el-option v-for="o in (f.options||[])" :key="o" :label="o" :value="o" />
            </el-select>
            <!-- CHECKBOX -->
            <el-checkbox v-else-if="f.type==='checkbox'" :model-value="!!detailRow.rowData[f.fieldId]" @change="(v:any)=>handleCheckboxChange(detailRow!,f.fieldId,v)" />
            <!-- DATE -->
            <el-date-picker v-else-if="f.type==='date'" :model-value="detailRow.rowData[f.fieldId]" size="small" type="date" @update:model-value="(v:any)=>handleCellChange(detailRow!,f.fieldId,v)" style="width:100%" />
            <!-- DEFAULT -->
            <el-input v-else :model-value="detailRow.rowData[f.fieldId]||''" size="small" @blur="(e:any)=>handleCellChange(detailRow!,f.fieldId,e.target.value)" />
          </div>
        </div>
        <div class="rd-meta">ID: {{ detailRow.id }} | 创建: {{ detailRow.createTime?.substring(0,16)||'-' }} | 更新: {{ detailRow.updateTime?.substring(0,16)||'-' }}</div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.te { display: flex; flex-direction: column; height: 100%; background: #fff; }
.te-tb { display: flex; align-items: center; gap: 8px; padding: 8px 16px; background: #fafbfc; border-bottom: 1px solid #e5e6eb; flex-shrink: 0; }
.te-tb-title { font-size: 14px; font-weight: 600; color: #1f2329; }
.te-tb-switch { display: flex; gap: 2px; background: #f0f1f3; border-radius: 6px; padding: 2px; margin-left: 8px; }
.te-tb-switch span { padding: 4px 14px; border-radius: 5px; font-size: 12px; color: #646a73; cursor: pointer; }
.te-tb-switch span.active { background: #fff; color: #1f2329; box-shadow: 0 1px 2px rgba(0,0,0,0.06); }
.te-tb-spacer { flex: 1; }

/* TABLE */
.te-table-wrap { flex: 1; overflow: hidden; }
.te-table-scroll { height: 100%; overflow: auto; }
table { width: 100%; border-collapse: collapse; font-size: 13px; }
th, td { border: 1px solid #e5e6eb; padding: 4px 8px; white-space: nowrap; }
th { background: #f5f6f8; font-weight: 600; position: sticky; top: 0; z-index: 1; }
td { min-width: 100px; }
.th-id { width: 44px; text-align: center; }
.th-cell { display: flex; align-items: center; gap: 4px; justify-content: space-between; }
.th-type { font-size: 10px; color: #8f959e; }
.th-del { cursor: pointer; opacity: 0; color: #e06060; } .th-cell:hover .th-del { opacity: 1; }
.td-id { text-align: center; color: #c9cdd4; font-size: 12px; }
.td-act { width: 36px; text-align: center; }
.cell-inp { border: none; outline: none; width: 100%; font-size: 13px; padding: 4px 2px; background: transparent; }
.cell-inp:focus { background: #f0f4ff; border-radius: 3px; }
tr:hover td { background: #f9fafb; }

/* KANBAN */
.te-kanban { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.kb-sel { padding: 8px 16px; display: flex; align-items: center; gap: 8px; font-size: 13px; color: #646a73; flex-shrink: 0; }
.kb-board { flex: 1; display: flex; gap: 10px; padding: 0 12px 12px; overflow-x: auto; min-height: 0; }
.kb-col { flex: 1; min-width: 220px; max-width: 320px; background: #f0f1f3; border-radius: 10px; display: flex; flex-direction: column; max-height: 100%; }
.kb-col-hd { padding: 10px 12px 8px; display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 600; flex-shrink: 0; }
.kb-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.kb-n { margin-left: auto; font-size: 11px; color: #8f959e; background: #e5e6eb; border-radius: 10px; padding: 1px 8px; }
.kb-cards { flex: 1; overflow-y: auto; padding: 0 8px 4px; min-height: 0; }
.kb-card { background: #fff; border-radius: 8px; padding: 10px 12px; margin-bottom: 6px; box-shadow: 0 1px 2px rgba(0,0,0,0.04); cursor: grab; font-size: 13px; position: relative; transition: box-shadow 0.15s; }
.kb-card:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.kb-card:active { opacity: 0.6; }
.kb-ctitle { font-weight: 500; margin-bottom: 4px; padding-right: 40px; }
.kb-cmeta { display: flex; gap: 6px; font-size: 11px; color: #8f959e; flex-wrap: wrap; }
.kb-pri { position: absolute; top: 8px; right: 8px; font-size: 10px; color: #fff; padding: 1px 6px; border-radius: 3px; }
.kb-drop { margin: 0 8px 8px; border: 2px dashed #d3d5da; border-radius: 6px; padding: 12px; text-align: center; font-size: 11px; color: #c9cdd4; transition: border-color 0.15s; }
.kb-drop:hover { border-color: #3370FF; color: #3370FF; }

/* CALENDAR */
.te-cal { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.cal-hd { padding: 10px 16px; display: flex; align-items: center; gap: 8px; font-size: 14px; flex-shrink: 0; }
.cal-grid { flex: 1; display: grid; grid-template-columns: repeat(7, 1fr); overflow-y: auto; border-top: 1px solid #e5e6eb; }
.cal-wd { padding: 8px; text-align: center; font-size: 12px; font-weight: 600; color: #8f959e; border-bottom: 1px solid #e5e6eb; background: #fafbfc; }
.cal-day { min-height: 80px; border-bottom: 1px solid #f0f1f3; border-right: 1px solid #f0f1f3; padding: 4px; font-size: 12px; }
.cal-day.muted { opacity: 0.3; }
.cal-dn { color: #8f959e; }
.cal-evs { margin-top: 2px; }
.cal-ev { color: #fff; border-radius: 3px; padding: 2px 4px; font-size: 10px; margin-bottom: 1px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; cursor: pointer; }

/* ADD ROW */
.add-row-fields { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; max-height: 50vh; overflow-y: auto; }
.add-row-field label { display: block; font-size: 12px; font-weight: 600; color: #646a73; margin-bottom: 4px; }

/* ROW DETAIL */
.rd-fields { display: flex; flex-direction: column; gap: 12px; max-height: 50vh; overflow-y: auto; }
.rd-field label { display: block; font-size: 12px; font-weight: 600; color: #646a73; margin-bottom: 4px; }
.rd-meta { margin-top: 16px; padding-top: 12px; border-top: 1px solid #e5e6eb; font-size: 12px; color: #c9cdd4; }
</style>
