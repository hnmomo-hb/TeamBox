<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useSpaceStore } from '@/stores/space'
import { getUnreadCount } from '@/api/notification'
import { HomeFilled, FolderOpened, Collection, Star, Plus, Bell, SwitchButton } from '@element-plus/icons-vue'
import NotificationPanel from './NotificationPanel.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const spaceStore = useSpaceStore()

const unreadCount = ref(0)
const showNotifPanel = ref(false)
const showCreateMenu = ref(false)
const showUserMenu = ref(false)

const menuItems = [
  { key: 'WorkbenchIndex', label: '工作台', icon: HomeFilled, path: '/workbench' },
  { key: 'SpacesList', label: '我的空间', icon: FolderOpened, path: '/spaces' },
  { key: 'TemplateCenter', label: '模板中心', icon: Collection, path: '/templates' },
  { key: 'FavoritesList', label: '我的收藏', icon: Star, path: '/favorites' },
]

function isActive(m: typeof menuItems[0]) {
  if (m.key) return route.name === m.key || route.name === 'TemplateDetail'
  return false
}

async function loadUnread() {
  try { unreadCount.value = await getUnreadCount() } catch { unreadCount.value = 0 }
}

function enterSpace(id: number) {
  const s = spaceStore.spaces.find(sp => sp.id === id)
  if (s) spaceStore.setCurrentSpace(s)
  router.push(`/spaces/${id}`)
}

function getInitial(n: string) { return n.charAt(0) }
function getColor(id: number) { return ['#3370FF','#00B578','#FF8F1F','#7B61FF'][(id-1)%4] }

async function handleCreate(type: string) {
  showCreateMenu.value = false
  if (type === 'space') { router.push('/spaces'); return }
  // Navigate to first space context, then user can right-click in tree
  if (spaceStore.spaces.length > 0) {
    router.push(`/spaces/${spaceStore.spaces[0].id}`)
  } else {
    router.push('/spaces')
  }
}

function handleLogout() { userStore.logout(); router.replace('/login') }

onMounted(async () => {
  if (spaceStore.spaces.length === 0) await spaceStore.fetchSpaces()
  loadUnread()
})
</script>

<template>
  <aside class="sidebar">
    <!-- Brand -->
    <div class="sb-brand" @click="router.push('/workbench')">
      <svg width="28" height="28" viewBox="0 0 36 36" fill="none"><rect width="36" height="36" rx="8" fill="#3370FF"/><path d="M10 12h16M10 18h12M10 24h14" stroke="#fff" stroke-width="2.2" stroke-linecap="round"/></svg>
      <span class="sb-brand-text">TeamBox</span>
    </div>

    <!-- Create button -->
    <div class="sb-create-wrap">
      <button class="sb-create-btn" @click="showCreateMenu=!showCreateMenu">
        <el-icon :size="16"><Plus /></el-icon> 新建
      </button>
      <div v-if="showCreateMenu" class="sb-create-menu" @click.stop>
        <div class="cmenu-item" @click="handleCreate('doc')">📄 新建文档</div>
        <div class="cmenu-item" @click="handleCreate('sheet')">📊 新建表格</div>
        <div class="cmenu-item" @click="handleCreate('mindmap')">🧠 新建导图</div>
        <div class="cmenu-divider"></div>
        <div class="cmenu-item" @click="handleCreate('space')">📁 新建空间</div>
      </div>
    </div>

    <!-- Nav -->
    <nav class="sb-nav">
      <div v-for="m in menuItems" :key="m.label" class="sb-nav-item" :class="{ active: isActive(m) }" @click="router.push(m.path)">
        <span class="sb-nav-indicator"></span>
        <el-icon :size="18"><component :is="m.icon" /></el-icon>
        <span class="sb-nav-label">{{ m.label }}</span>
      </div>
    </nav>

    <!-- Spaces quick access -->
    <div class="sb-spaces-header">
      <span>我的空间</span>
      <el-icon :size="14" style="cursor:pointer" @click="router.push('/spaces')"><Plus /></el-icon>
    </div>
    <div class="sb-spaces">
      <div v-for="s in spaceStore.spaces.slice(0,6)" :key="s.id" class="sb-space-item" :class="{ active: route.name==='SpaceDetail' && Number(route.params.id)===s.id }" @click="enterSpace(s.id)">
        <span class="sb-space-dot" :style="{background:getColor(s.id)}">{{ getInitial(s.name) }}</span>
        <span class="sb-space-name">{{ s.name }}</span>
      </div>
    </div>

    <!-- Bottom user -->
    <div class="sb-user">
      <div class="sb-user-info" @click="showUserMenu=!showUserMenu">
        <el-avatar :size="30" icon="UserFilled" />
        <span class="sb-user-name">{{ userStore.nickname || userStore.username }}</span>
      </div>
      <div class="sb-user-actions">
        <el-badge :value="unreadCount" :hidden="unreadCount===0" :max="99" class="sb-bell">
          <el-icon :size="18" style="cursor:pointer;color:#c9cdd4" @click="showNotifPanel=!showNotifPanel"><Bell /></el-icon>
        </el-badge>
        <el-icon :size="18" style="cursor:pointer;color:#c9cdd4" @click="handleLogout"><SwitchButton /></el-icon>
      </div>
    </div>

    <!-- Notification dropdown -->
    <Teleport to="body">
      <NotificationPanel v-if="showNotifPanel" @close="showNotifPanel=false" />
    </Teleport>
  </aside>
</template>

<style scoped>
.sidebar { width: 240px; min-width: 240px; height: 100%; background: #1a1a2e; display: flex; flex-direction: column; user-select: none; position: relative; }

.sb-brand { display: flex; align-items: center; gap: 10px; padding: 18px 20px; cursor: pointer; height: 64px; }
.sb-brand-text { font-size: 18px; font-weight: 700; color: #fff; letter-spacing: -0.5px; }

.sb-create-wrap { position: relative; padding: 0 16px 12px; }
.sb-create-btn { width: 100%; height: 36px; border: none; border-radius: 8px; background: #3370FF; color: #fff; font-size: 13px; font-weight: 500; cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 6px; transition: all 0.15s; }
.sb-create-btn:hover { background: #2b5fd9; }

.sb-create-menu { position: absolute; top: 48px; left: 16px; z-index: 100; background: #fff; border-radius: 8px; box-shadow: 0 8px 24px rgba(0,0,0,0.15); padding: 6px; min-width: 160px; }
.cmenu-item { padding: 8px 12px; border-radius: 6px; font-size: 13px; color: #1f2329; cursor: pointer; transition: background 0.12s; }
.cmenu-item:hover { background: #f0f1f3; }
.cmenu-divider { height: 1px; background: #e5e6eb; margin: 4px 8px; }

.sb-nav { flex: 1; padding: 4px 12px; display: flex; flex-direction: column; gap: 2px; }
.sb-nav-item { display: flex; align-items: center; gap: 12px; padding: 0 12px; height: 40px; border-radius: 6px; color: #c9cdd4; font-size: 13px; cursor: pointer; transition: all 0.12s; position: relative; overflow: hidden; }
.sb-nav-item:hover { background: rgba(255,255,255,0.08); color: #fff; }
.sb-nav-item.active { background: rgba(255,255,255,0.15); color: #fff; }
.sb-nav-indicator { position: absolute; left: 0; top: 50%; transform: translateY(-50%); width: 3px; height: 20px; border-radius: 0 3px 3px 0; background: transparent; transition: background 0.15s; }
.sb-nav-item.active .sb-nav-indicator { background: #3370FF; }
.sb-nav-label { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.sb-spaces-header { display: flex; align-items: center; justify-content: space-between; padding: 12px 24px 6px; font-size: 11px; font-weight: 600; color: #5a5d66; text-transform: uppercase; letter-spacing: 0.5px; }
.sb-spaces { padding: 0 12px; max-height: 160px; overflow-y: auto; }
.sb-space-item { display: flex; align-items: center; gap: 10px; padding: 7px 12px; border-radius: 6px; color: #c9cdd4; font-size: 13px; cursor: pointer; transition: all 0.12s; }
.sb-space-item:hover { background: rgba(255,255,255,0.06); color: #fff; }
.sb-space-item.active { background: rgba(51,112,255,0.18); color: #fff; }
.sb-space-dot { width: 22px; height: 22px; border-radius: 5px; display: flex; align-items: center; justify-content: center; font-size: 10px; font-weight: 700; color: #fff; flex-shrink: 0; }
.sb-space-name { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.sb-user { display: flex; align-items: center; justify-content: space-between; padding: 12px 16px; border-top: 1px solid rgba(255,255,255,0.08); height: 56px; }
.sb-user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; flex: 1; overflow: hidden; }
.sb-user-name { font-size: 13px; color: #fff; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sb-user-actions { display: flex; align-items: center; gap: 8px; }
</style>
