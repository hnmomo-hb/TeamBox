<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import SpaceFolderSelector from '@/components/SpaceFolderSelector.vue'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const template = ref<any>(null)
const loading = ref(true)
const selectorVisible = ref(false)

onMounted(async () => {
  try { const r = await request.get(`/templates/${id}`); template.value = r.data.data } catch {} finally { loading.value = false }
})

function typeLabel(t: string) { return ({DOC:'文档',SHEET:'表格',TABLE:'应用表格',MINDMAP:'导图'} as Record<string,string>)[t]||t }
function typeColor(t: string) { return ({DOC:'#3370FF',SHEET:'#00B578',TABLE:'#FF8F1F',MINDMAP:'#7B61FF'} as Record<string,string>)[t]||'#3370FF' }
function typeEmoji(t: string) { return ({DOC:'📄',SHEET:'📊',TABLE:'🗂️',MINDMAP:'🧠'} as Record<string,string>)[t]||'📄' }

async function handleUseTemplate(result: {spaceId:number;parentId:number|null}) {
  try {
    const r = await request.post(`/templates/${id}/use`, { spaceId: result.spaceId, parentId: result.parentId })
    ElMessage.success('模板使用成功')
    router.push(`/spaces/${result.spaceId}`)
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '使用失败') }
}
</script>

<template>
  <div class="td-page" v-loading="loading">
    <div class="td-header">
      <el-button text @click="router.back()">← 返回</el-button>
    </div>
    <template v-if="template">
      <div class="td-body">
        <div class="td-main">
          <div class="td-preview" :style="{background:typeColor(template.type)+'0d'}">
            <div class="td-preview-icon">
              <span :style="{fontSize:'64px'}">{{ typeEmoji(template.type) }}</span>
            </div>
            <p class="td-preview-hint">{{ typeLabel(template.type) }}模板预览</p>
          </div>
        </div>
        <div class="td-side">
          <div class="td-cover" :style="{background:typeColor(template.type)+'15'}">
            <span style="font-size:48px">{{ typeEmoji(template.type) }}</span>
          </div>
          <h2 class="td-name">{{ template.name }}</h2>
          <el-tag size="small" :color="typeColor(template.type)" style="color:#fff;border:none">{{ typeLabel(template.type) }}</el-tag>
          <span style="margin-left:8px;font-size:12px;color:#8f959e">{{ template.category }} · {{ template.useCount || 0 }} 次使用</span>
          <p class="td-desc">{{ template.description }}</p>
          <div class="td-meta">
            <span>创建者：{{ template.creatorName || template.creatorId }}</span>
            <span>{{ template.createTime?.substring(0,10) }}</span>
          </div>
          <el-button type="primary" size="large" style="width:100%;margin-top:16px" @click="selectorVisible=true">使用此模板</el-button>
        </div>
      </div>
    </template>
    <SpaceFolderSelector v-if="selectorVisible" @confirm="handleUseTemplate" @close="selectorVisible=false" />
  </div>
</template>

<style scoped>
.td-page { max-width: 1100px; padding: 24px 32px; min-height: 400px; }
.td-header { margin-bottom: 16px; }
.td-body { display: flex; gap: 32px; }
.td-main { flex: 2; }
.td-side { flex: 1; min-width: 260px; }
.td-preview { display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 400px; border-radius: 12px; }
.td-preview-hint { margin-top: 16px; font-size: 14px; color: #8f959e; }
.td-cover { height: 160px; border-radius: 12px; display: flex; align-items: center; justify-content: center; margin-bottom: 16px; }
.td-name { font-size: 20px; font-weight: 600; margin-bottom: 10px; }
.td-desc { margin-top: 12px; font-size: 13px; color: #646a73; line-height: 1.7; }
.td-meta { margin-top: 12px; display: flex; flex-direction: column; gap: 4px; font-size: 12px; color: #8f959e; }
</style>
