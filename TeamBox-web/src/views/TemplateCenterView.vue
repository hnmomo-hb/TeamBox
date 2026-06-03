<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useSpaceStore } from '@/stores/space'

const router = useRouter()
const spaceStore = useSpaceStore()

const tab = ref('public')
const category = ref('ALL')
const sort = ref('hot')
const searchKeyword = ref('')
const templates = ref<any[]>([])
const loading = ref(false)
const spaces = ref<any[]>([])
const selectedSpaceId = ref<number | null>(null)

const categories = [
  { key: 'ALL', label: '全部' },
  { key: 'MEETING', label: '会议纪要' },
  { key: 'WEEKLY', label: '周报' },
  { key: 'REQUIREMENT', label: '需求文档' },
  { key: 'PROJECT', label: '项目计划' },
  { key: 'OTHER', label: '其他' },
]

function typeLabel(t: string) { return ({DOC:'文档',SHEET:'表格',TABLE:'应用表格',MINDMAP:'导图'} as Record<string,string>)[t]||t }
function typeEmoji(t: string) { return ({DOC:'📄',SHEET:'📊',TABLE:'🗂️',MINDMAP:'🧠'} as Record<string,string>)[t]||'📄' }
function typeBg(t: string) { return ({DOC:'#eef2ff',SHEET:'#e8f8f0',TABLE:'#fff4e8',MINDMAP:'#f0eeff'} as Record<string,string>)[t]||'#f5f6f8' }

async function loadTemplates() {
  loading.value = true
  try {
    let params = `sort=${sort.value}`
    if (category.value !== 'ALL') params += `&category=${category.value}`
    if (tab.value === 'space' && selectedSpaceId.value) {
      const r = await request.get(`/templates/space/${selectedSpaceId.value}?${params}`)
      templates.value = r.data.data || []
    } else {
      const r = await request.get(`/templates/public?${params}`)
      templates.value = r.data.data || []
    }
  } catch { templates.value = [] } finally { loading.value = false }
}

async function switchTab(t: string) {
  tab.value = t
  if (t === 'space' && spaces.value.length === 0) {
    await spaceStore.fetchSpaces()
    spaces.value = spaceStore.spaces
    if (spaces.value.length > 0) selectedSpaceId.value = spaces.value[0].id
  }
  loadTemplates()
}

function goDetail(id: number) { router.push(`/templates/${id}`) }

onMounted(() => { loadTemplates() })
</script>

<template>
  <div class="tc-page" v-loading="loading">
    <div class="tc-hero">
      <h1 class="tc-title">模板中心</h1>
      <p class="tc-subtitle">选择一个模板快速开始</p>
    </div>

    <!-- Tabs -->
    <div class="tc-tabs">
      <span :class="{active:tab==='public'}" @click="switchTab('public')">公共模板</span>
      <span :class="{active:tab==='space'}" @click="switchTab('space')">空间模板</span>
      <div v-if="tab==='space'" style="margin-left:12px">
        <el-select v-model="selectedSpaceId" size="small" style="width:160px" @change="loadTemplates">
          <el-option v-for="s in spaces" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </div>
      <div class="tc-tabs-right">
        <el-button :type="sort==='hot'?'primary':'default'" size="small" @click="sort='hot';loadTemplates()">推荐</el-button>
        <el-button :type="sort==='new'?'primary':'default'" size="small" @click="sort='new';loadTemplates()">最新</el-button>
      </div>
    </div>

    <!-- Categories -->
    <div class="tc-cats">
      <span v-for="c in categories" :key="c.key" class="tc-cat" :class="{active:category===c.key}" @click="category=c.key;loadTemplates()">{{ c.label }}</span>
    </div>

    <!-- Cards -->
    <div v-if="templates.length===0" class="tc-empty">暂无模板 · 在编辑器中可将文档保存为模板</div>
    <div v-else class="tc-grid">
      <div v-for="t in templates" :key="t.id" class="tc-card card" @click="goDetail(t.id)">
        <div class="tc-cover" :style="{background:typeBg(t.type)}">
          <span class="tc-emoji">{{ typeEmoji(t.type) }}</span>
        </div>
        <div class="tc-card-body">
          <h3 class="tc-card-name">{{ t.name }}</h3>
          <span class="tc-card-cat">{{ categories.find(c=>c.key===t.category)?.label||t.category }}</span>
          <span class="tc-card-count">{{ t.useCount || 0 }} 次使用</span>
          <p class="tc-card-desc">{{ t.description }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.tc-page { max-width: 1200px; padding: 24px 32px; }
.tc-hero { margin-bottom: 24px; }
.tc-title { font-size: 26px; font-weight: 700; }
.tc-subtitle { font-size: 14px; color: #8f959e; margin-top: 6px; }

.tc-tabs { display: flex; align-items: center; gap: 4px; background: #f0f1f3; border-radius: 8px; padding: 3px; margin-bottom: 16px; }
.tc-tabs span { padding: 6px 18px; border-radius: 6px; font-size: 13px; font-weight: 500; color: #646a73; cursor: pointer; transition: all 0.15s; }
.tc-tabs span:hover { color: #1f2329; }
.tc-tabs span.active { background: #fff; color: #1f2329; box-shadow: 0 1px 2px rgba(0,0,0,0.06); }
.tc-tabs-right { margin-left: auto; display: flex; gap: 8px; }

.tc-cats { display: flex; gap: 8px; margin-bottom: 20px; flex-wrap: wrap; }
.tc-cat { padding: 5px 14px; border-radius: 6px; font-size: 13px; color: #646a73; cursor: pointer; background: #f5f6f8; transition: all 0.12s; }
.tc-cat:hover { background: #e8eaed; }
.tc-cat.active { background: #3370FF; color: #fff; }

.tc-empty { padding: 80px 0; text-align: center; font-size: 13px; color: #c9cdd4; }

.tc-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 20px; }
.tc-card { cursor: pointer; overflow: hidden; }
.tc-cover { height: 120px; display: flex; align-items: center; justify-content: center; }
.tc-emoji { font-size: 40px; }
.tc-card-body { padding: 16px; }
.tc-card-name { font-size: 14px; font-weight: 600; margin-bottom: 6px; }
.tc-card-cat { font-size: 11px; color: #3370FF; background: #eef2ff; padding: 2px 8px; border-radius: 4px; }
.tc-card-count { font-size: 11px; color: #c0c4cc; margin-left: 6px; }
.tc-card-desc { font-size: 12px; color: #8f959e; margin-top: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
