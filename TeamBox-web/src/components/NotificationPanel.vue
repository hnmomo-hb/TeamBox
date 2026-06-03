<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const emit = defineEmits<{ (e: 'close'): void }>()
const router = useRouter()

const notifs = ref<any[]>([])
const loading = ref(true)

onMounted(async () => {
  try { const r = await request.get('/notifications'); notifs.value = r.data.data || [] } catch {} finally { loading.value = false }
})

async function readAll() {
  for (const n of notifs.value) { if (!n.isRead) { try { await request.put(`/notifications/${n.id}/read`); n.isRead = 1 } catch {} } }
}

async function clickNotif(n: any) {
  if (!n.isRead) { try { await request.put(`/notifications/${n.id}/read`); n.isRead = 1 } catch {} }
  const map: Record<string, string> = { SPACE_INVITE: 'spaces', COMMENT: 'spaces', MENTION: 'spaces' }
  const prefix = map[n.type] || ''
  if (n.resourceId && prefix) router.push(`/${prefix}/${n.resourceId}`)
  emit('close')
}

function timeAgo(t: string) {
  if (!t) return ''
  const d = new Date(t).getTime(), now = Date.now()
  const min = Math.floor((now - d) / 60000)
  if (min < 1) return '刚刚'
  if (min < 60) return `${min}分钟前`
  const h = Math.floor(min / 60)
  if (h < 24) return `${h}小时前`
  return `${Math.floor(h/24)}天前`
}

function typeIcon(t: string) { return ({SPACE_INVITE:'📨',COMMENT:'💬',SHARE:'🔗',MENTION:'@',SYSTEM:'🔔'} as any)[t]||'🔔' }
</script>

<template>
  <div class="np-overlay" @click="emit('close')"></div>
  <div class="np-panel">
    <div class="np-header">
      <strong>通知</strong>
      <el-button text size="small" @click="readAll">全部已读</el-button>
    </div>
    <div class="np-list" v-loading="loading">
      <div v-for="n in notifs" :key="n.id" class="np-item" :class="{unread:!n.isRead}" @click="clickNotif(n)">
        <span class="np-icon">{{ typeIcon(n.type) }}</span>
        <div class="np-body">
          <p class="np-text">{{ n.content }}</p>
          <span class="np-time">{{ timeAgo(n.createTime) }}</span>
        </div>
        <span v-if="!n.isRead" class="np-dot"></span>
      </div>
      <div v-if="notifs.length===0" class="np-empty">暂无通知</div>
    </div>
  </div>
</template>

<style scoped>
.np-overlay { position: fixed; inset: 0; z-index: 998; }
.np-panel { position: fixed; left: 200px; top: 52px; width: 360px; max-height: 480px; background: #fff; border-radius: 12px; box-shadow: 0 8px 30px rgba(0,0,0,0.15); z-index: 999; display: flex; flex-direction: column; animation: np-in 0.15s ease; }
@keyframes np-in { from { opacity: 0; transform: scale(0.95) translateY(-8px); } to { opacity: 1; transform: scale(1) translateY(0); } }

.np-header { display: flex; align-items: center; justify-content: space-between; padding: 14px 16px 10px; border-bottom: 1px solid #f0f1f3; }
.np-list { flex: 1; overflow-y: auto; padding: 4px 0; }
.np-item { display: flex; align-items: flex-start; gap: 10px; padding: 10px 16px; cursor: pointer; transition: background 0.12s; }
.np-item:hover { background: #f5f6f8; }
.np-item.unread { background: #f0f4ff; }
.np-icon { font-size: 16px; margin-top: 1px; }
.np-body { flex: 1; overflow: hidden; }
.np-text { font-size: 13px; color: #1f2329; line-height: 1.5; }
.np-time { font-size: 11px; color: #8f959e; margin-top: 2px; display: block; }
.np-dot { width: 6px; height: 6px; border-radius: 50%; background: #3370FF; margin-top: 6px; flex-shrink: 0; }
.np-empty { padding: 40px 0; text-align: center; font-size: 13px; color: #c9cdd4; }
</style>
