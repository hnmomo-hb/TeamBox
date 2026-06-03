<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(true)
const favorites = ref<any[]>([])

function typeLabel(t: string) { return ({DOC:'文档',SHEET:'表格',TABLE:'应用表格',MINDMAP:'导图'} as Record<string,string>)[t]||t }
function typeEmoji(t: string) { return ({DOC:'📄',SHEET:'📊',TABLE:'🗂️',MINDMAP:'🧠'} as Record<string,string>)[t]||'📄' }

async function load() {
  loading.value = true
  try {
    const r = await request.get('/favorites')
    favorites.value = r.data.data || []
  } catch { favorites.value = [] } finally { loading.value = false }
}

async function removeFavorite(resourceId: number) {
  await request.delete(`/favorites/${resourceId}`)
  favorites.value = favorites.value.filter(f => f.resourceId !== resourceId && f.id !== resourceId)
}

function goResource(item: any) {
  if (item.spaceId && item.id) router.push(`/spaces/${item.spaceId}?resourceId=${item.id}`)
}

onMounted(load)
</script>

<template>
  <div class="fv-page" v-loading="loading">
    <div class="fv-header">
      <h2 class="fv-title">⭐ 我的收藏</h2>
      <span class="fv-count">{{ favorites.length }} 个收藏</span>
    </div>
    <div v-if="favorites.length === 0" class="fv-empty">
      <p class="empty-title">还没有收藏</p>
      <p class="empty-desc">在资源操作栏点击星标即可收藏</p>
    </div>
    <div v-else class="fv-grid">
      <div v-for="f in favorites" :key="f.id" class="fv-card card">
        <div class="fv-card-top">
          <span class="fv-icon">{{ typeEmoji(f.type || f.resourceType) }}</span>
          <span class="fv-type">{{ typeLabel(f.type || f.resourceType) }}</span>
        </div>
        <h3 class="fv-name" @click="goResource(f)">{{ f.resourceName || f.name || '未命名' }}</h3>
        <div class="fv-actions">
          <span class="fv-space" @click="goResource(f)">{{ f.spaceName || '进入空间' }}</span>
          <el-button text size="small" type="danger" @click="removeFavorite(f.resourceId || f.id)">取消收藏</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fv-page { max-width: 900px; padding: 24px 32px; }
.fv-header { display: flex; align-items: baseline; gap: 12px; margin-bottom: 24px; }
.fv-title { font-size: 20px; font-weight: 600; }
.fv-count { font-size: 13px; color: #8f959e; }
.fv-empty { padding: 80px 0; text-align: center; }
.fv-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 16px; }
.fv-card { padding: 20px; }
.fv-card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.fv-icon { font-size: 20px; }
.fv-type { font-size: 12px; color: #8f959e; }
.fv-name { font-size: 15px; font-weight: 600; cursor: pointer; margin-bottom: 12px; }
.fv-name:hover { color: #3370FF; }
.fv-actions { display: flex; align-items: center; justify-content: space-between; }
.fv-space { font-size: 12px; color: #3370FF; cursor: pointer; }
</style>
