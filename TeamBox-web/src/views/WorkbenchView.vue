<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const data = ref<any>({})
const loading = ref(true)

function greeting() {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'; if (h < 12) return '上午好'; if (h < 18) return '下午好'; return '晚上好'
}
function today() { const d = new Date(); return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日 星期${'日一二三四五六'[d.getDay()]}` }
function typeEmo(t: string) { return ({DOC:'📄',SHEET:'📊',TABLE:'🗂️',MINDMAP:'🧠'} as any)[t]||'📄' }
function typeName(t: string) { return ({DOC:'文档',SHEET:'表格',TABLE:'应用表格',MINDMAP:'导图'} as any)[t]||t }
function timeAgo(t: string) {
  if (!t) return ''; const min = Math.floor((Date.now()-new Date(t).getTime())/60000)
  if (min<1) return '刚刚'; if (min<60) return `${min}分钟前`; const h=Math.floor(min/60); if (h<24) return `${h}小时前`; return `${Math.floor(h/24)}天前`
}

function goSpace(id: number) { router.push(`/spaces/${id}`) }
function goResource(r: any) { if (r.spaceId && r.id) router.push(`/spaces/${r.spaceId}?resourceId=${r.id}`) }
function goCreate(type: string) { if (type==='space') router.push('/spaces'); else router.push('/spaces') }

onMounted(async () => {
  try { data.value = await request.get('/workbench').then(r=>r.data.data) } catch {} finally { loading.value = false }
})
</script>

<template>
  <div class="wb" v-loading="loading">
    <!-- Welcome -->
    <div class="wb-hero">
      <div class="wb-hero-left">
        <h1>{{ greeting() }}，{{ userStore.nickname || userStore.username }}</h1>
        <p class="wb-date">{{ today() }}</p>
      </div>
    </div>

    <!-- Quick actions -->
    <div class="wb-actions">
      <div class="wa-card" @click="goCreate('doc')"><span class="wa-icon" style="background:#eef2ff;color:#3370FF">📄</span><span class="wa-label">新建文档</span></div>
      <div class="wa-card" @click="goCreate('sheet')"><span class="wa-icon" style="background:#e8f8f0;color:#00B578">📊</span><span class="wa-label">新建表格</span></div>
      <div class="wa-card" @click="goCreate('mindmap')"><span class="wa-icon" style="background:#f0eeff;color:#7B61FF">🧠</span><span class="wa-label">新建导图</span></div>
      <div class="wa-card" @click="goCreate('space')"><span class="wa-icon" style="background:#fff4e8;color:#FF8F1F">📁</span><span class="wa-label">新建空间</span></div>
    </div>

    <!-- Two column layout -->
    <div class="wb-body">
      <!-- Left: Recent -->
      <div class="wb-main">
        <div class="wb-section-header"><h3>最近编辑</h3><el-button text size="small" @click="router.push('/spaces')">查看全部</el-button></div>
        <div v-if="data.recentResources?.length" class="wb-grid">
          <div v-for="r in data.recentResources.slice(0,6)" :key="r.id" class="wb-card card" @click="goResource(r)">
            <div class="wbc-icon">{{ typeEmo(r.type) }}</div>
            <h4 class="wbc-title">{{ r.name }}</h4>
            <p class="wbc-desc">{{ r.typeName || typeName(r.type) }}</p>
            <div class="wbc-footer"><span>{{ r.spaceName }}</span><span>{{ timeAgo(r.updateTime) }}</span></div>
          </div>
        </div>
        <div v-else class="wb-empty-card card" @click="goCreate('doc')">
          <span style="font-size:40px">📝</span><p>创建你的第一个文档</p>
        </div>
      </div>

      <!-- Right: Spaces + Favorites + Notifs -->
      <div class="wb-side">
        <!-- Spaces -->
        <div class="wb-side-card">
          <div class="wb-section-header"><h3>我的空间</h3><el-button text size="small" @click="router.push('/spaces')">查看全部</el-button></div>
          <div v-if="data.mySpaces?.length" class="wb-list">
            <div v-for="s in data.mySpaces.slice(0,5)" :key="'s'+s.id" class="wb-item" @click="goSpace(s.id)">
              <span class="wbi-icon">📁</span><span class="wbi-name">{{ s.name }}</span><span class="wbi-meta">{{ s.memberCount }}人</span>
            </div>
          </div>
          <div v-else class="wb-hint" @click="goCreate('space')">创建第一个空间 →</div>
        </div>

        <!-- Favorites -->
        <div class="wb-side-card">
          <div class="wb-section-header"><h3>我的收藏</h3><el-button text size="small" @click="router.push('/favorites')">查看全部</el-button></div>
          <div v-if="data.favoriteResources?.length" class="wb-list">
            <div v-for="f in data.favoriteResources.slice(0,5)" :key="'f'+f.id" class="wb-item" @click="goResource(f)">
              <span class="wbi-icon">{{ typeEmo(f.type) }}</span><span class="wbi-name">{{ f.name }}</span><span class="wbi-meta">{{ typeName(f.type) }}</span>
            </div>
          </div>
          <div v-else class="wb-hint">在编辑器中点击 ⭐ 收藏资源</div>
        </div>

        <!-- Notifications preview -->
        <div class="wb-side-card">
          <div class="wb-section-header"><h3>最新通知</h3><span></span></div>
          <div v-if="data.notifications?.length" class="wb-list">
            <div v-for="n in data.notifications.slice(0,3)" :key="'n'+n.id" class="wb-item" :class="{unread:!n.isRead}" @click="n.resourceId && goSpace(n.resourceId)">
              <span class="wbi-dot" v-if="!n.isRead"></span>
              <span class="wbi-name">{{ n.content }}</span>
              <span class="wbi-meta">{{ timeAgo(n.createTime) }}</span>
            </div>
          </div>
          <div v-else class="wb-hint">暂无通知</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.wb { max-width:1200px; padding:28px 32px; }
.wb-hero { margin-bottom:24px; }
.wb-hero h1 { font-size:22px; font-weight:700; }
.wb-date { font-size:13px; color:#8f959e; margin-top:4px; }

.wb-actions { display:flex; gap:12px; margin-bottom:28px; }
.wa-card { flex:1; display:flex; flex-direction:column; align-items:center; gap:8px; padding:18px 12px; background:#fff; border-radius:16px; cursor:pointer; transition:all .2s; box-shadow:0 1px 3px rgba(0,0,0,.04); }
.wa-card:hover { transform:translateY(-2px); box-shadow:0 4px 12px rgba(0,0,0,.08); }
.wa-icon { width:44px;height:44px;border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:22px; }
.wa-label { font-size:13px;font-weight:500;color:#1f2329; }

.wb-body { display:flex; gap:24px; }
.wb-main { flex:2; min-width:0; }
.wb-side { flex:1; min-width:280px; display:flex;flex-direction:column;gap:16px; }

.wb-section-header { display:flex;align-items:center;justify-content:space-between;margin-bottom:10px; }
.wb-section-header h3 { font-size:15px;font-weight:600; }

.wb-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(220px,1fr)); gap:14px; }
.wb-card { padding:18px; cursor:pointer; min-height:160px; display:flex;flex-direction:column; }
.wbc-icon { font-size:26px; margin-bottom:10px; }
.wbc-title { font-size:14px;font-weight:600;margin-bottom:6px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap; }
.wbc-desc { font-size:12px;color:#8f959e;flex:1; }
.wbc-footer { display:flex;justify-content:space-between;font-size:11px;color:#c0c4cc;margin-top:10px; }

.wb-empty-card { display:flex;flex-direction:column;align-items:center;justify-content:center;padding:48px;cursor:pointer;color:#8f959e;font-size:13px;min-height:160px; }

.wb-side-card { background:#fff;border-radius:12px;padding:14px 16px;box-shadow:0 1px 3px rgba(0,0,0,.04); }
.wb-list { display:flex;flex-direction:column;gap:2px; }
.wb-item { display:flex;align-items:center;gap:10px;padding:8px 10px;border-radius:6px;cursor:pointer;font-size:13px;transition:background .12s; }
.wb-item:hover { background:#f5f6f8; }
.wb-item.unread { background:#f0f4ff; }
.wbi-icon { font-size:16px;flex-shrink:0; }
.wbi-dot { width:6px;height:6px;border-radius:50%;background:#3370FF;flex-shrink:0; }
.wbi-name { flex:1;overflow:hidden;white-space:nowrap;text-overflow:ellipsis; }
.wbi-meta { font-size:11px;color:#8f959e;flex-shrink:0; }
.wb-hint { font-size:12px;color:#c9cdd4;padding:16px 10px;text-align:center; }

@media (max-width:768px) {
  .wb-body { flex-direction:column; }
  .wb-actions { flex-wrap:wrap; }
  .wa-card { min-width:45%; }
}
</style>
