<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useSpaceStore, type SpaceInfo, type SpaceCreateData } from '@/stores/space'
import UserSearch from '@/components/UserSearch.vue'

const router = useRouter()
const spaceStore = useSpaceStore()

const activeTab = ref('my')
const publicSpaces = ref<SpaceInfo[]>([])

const createVisible = ref(false)
const creating = ref(false)
const formRef = ref()
const form = ref<SpaceCreateData & { memberIds: number[] }>({
  name: '', description: '', visibility: 0, memberIds: []
})

const rules = {
  name: [{ required: true, message: '请输入空间名称', trigger: 'blur' }],
}

const visTips: Record<number, string> = {
  0: '仅你自己可以访问',
  1: '选择后，这些成员可以访问此空间',
  2: '公司内所有人都能看到并加入此空间',
}

onMounted(() => {
  spaceStore.fetchSpaces()
})

function getIconColor(id: number): string { return ['#3370FF','#00B578','#FF8F1F','#7B61FF'][(id-1)%4] }
function getInitial(name: string): string { return name.charAt(0) }

function enterSpace(space: SpaceInfo) {
  spaceStore.setCurrentSpace(space); router.push(`/spaces/${space.id}`)
}

async function deleteSpace(spaceId: number, e: Event) {
  e.stopPropagation()
  try {
    await ElMessageBox.confirm('确定删除此空间？所有资源和数据将被永久删除！', '删除空间', {
      type: 'error', confirmButtonText: '确定删除', confirmButtonClass: 'el-button--danger'
    })
    await request.delete(`/spaces/${spaceId}`)
    ElMessage.success('空间已删除')
    spaceStore.fetchSpaces()
  } catch { /* cancelled */ }
}

async function handleCreate() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (form.value.visibility === 1 && form.value.memberIds.length === 0) {
    ElMessage.warning('指定成员模式请至少邀请一位成员'); return
  }
  creating.value = true
  try {
    await request.post('/spaces', form.value)
    ElMessage.success('空间创建成功')
    createVisible.value = false
    form.value = { name: '', description: '', visibility: 0, memberIds: [] }
    spaceStore.fetchSpaces()
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '创建失败') } finally { creating.value = false }
}

function openCreateDialog() {
  form.value = { name: '', description: '', visibility: 0, memberIds: [] }
  formRef.value?.resetFields(); createVisible.value = true
}

async function switchTab(tab: string) {
  activeTab.value = tab
  if (tab === 'public') {
    try {
      const res = await request.get('/spaces/public')
      publicSpaces.value = res.data.data || []
    } catch { publicSpaces.value = [] }
  }
}

async function joinSpace(spaceId: number) {
  try { await request.post(`/spaces/${spaceId}/join`); ElMessage.success('加入成功'); spaceStore.fetchSpaces(); switchTab('public') }
  catch { ElMessage.error('加入失败') }
}
</script>

<template>
  <div class="spaces-page" v-loading="spaceStore.loading">
    <div class="page-header">
      <div class="page-tabs">
        <span class="tab-item" :class="{ active: activeTab === 'my' }" @click="switchTab('my')">我的空间</span>
        <span class="tab-item" :class="{ active: activeTab === 'public' }" @click="switchTab('public')">公开空间</span>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">新建空间</el-button>
    </div>

    <!-- 我的空间 -->
    <template v-if="activeTab === 'my'">
      <div v-if="!spaceStore.loading && spaceStore.spaces.length === 0" class="empty-state">
        <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="#dee0e4" stroke-width="1" stroke-linecap="round">
          <rect x="3" y="3" width="18" height="18" rx="2" /><line x1="9" y1="9" x2="15" y2="9" /><line x1="12" y1="9" x2="12" y2="15" />
        </svg>
        <p class="empty-title">还没有空间</p>
        <p class="empty-desc">点击右上角「新建空间」创建</p>
      </div>
      <div v-else class="spaces-grid">
        <div v-for="space in spaceStore.spaces" :key="space.id" class="space-card card" @click="enterSpace(space)">
          <div class="card-icon" :style="{ background: getIconColor(space.id) }">
            <span class="card-icon-text">{{ getInitial(space.name) }}</span>
          </div>
          <el-button class="space-delete-btn" :icon="Delete" text size="small" @click="(e: Event) => deleteSpace(space.id, e)" title="删除空间" />
          <div class="card-body">
            <h3 class="card-title">{{ space.name }}</h3>
            <p class="card-desc">{{ space.description }}</p>
            <div class="card-meta">
              <span class="meta-item">{{ space.memberCount || 0 }} 人</span>
              <span v-if="space.visibility===2" class="meta-item" style="color:#3370FF">公开</span>
              <span v-else-if="space.visibility===1" class="meta-item" style="color:#FF8F1F">指定成员</span>
              <span v-else class="meta-item" style="color:#8f959e">私有</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 公开空间 -->
    <template v-if="activeTab === 'public'">
      <div v-if="publicSpaces.length === 0" class="empty-state">
        <p class="empty-title">没有公开空间</p>
        <p class="empty-desc">创建一个公开空间，让更多人协作</p>
      </div>
      <div v-else class="spaces-grid">
        <div v-for="space in publicSpaces" :key="space.id" class="space-card card" @click="enterSpace(space)">
          <div class="card-icon" :style="{ background: getIconColor(space.id) }">
            <span class="card-icon-text">{{ getInitial(space.name) }}</span>
          </div>
          <div class="card-body">
            <h3 class="card-title" style="cursor:pointer" @click="enterSpace(space)">{{ space.name }}</h3>
            <p class="card-desc">{{ space.description }}</p>
            <div class="card-meta">
              <span class="meta-item">{{ space.memberCount || 0 }} 人</span>
              <span class="meta-item" style="color:#3370FF">公开</span>
            </div>
            <div style="margin-top:12px">
              <el-button v-if="(space as any).isJoined" size="small" disabled>已加入</el-button>
              <el-button v-else type="primary" size="small" @click="joinSpace(space.id)">加入</el-button>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 创建空间弹窗 -->
    <el-dialog v-model="createVisible" title="新建空间" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="空间名称" prop="name">
          <el-input v-model="form.name" placeholder="输入空间名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="空间描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="简单描述用途" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="可见性">
          <el-radio-group v-model="form.visibility">
            <el-radio :value="0">私有</el-radio>
            <el-radio :value="1">指定成员</el-radio>
            <el-radio :value="2">公开</el-radio>
          </el-radio-group>
          <p style="font-size:12px;color:#8f959e;margin-top:6px">{{ visTips[form.visibility ?? 0] }}</p>
        </el-form-item>
        <el-form-item v-if="form.visibility === 1" label="邀请成员">
          <UserSearch v-model="form.memberIds" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.spaces-page { max-width: 1200px; min-height: 300px; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24px; }
.page-tabs { display: flex; gap: 4px; background: #f0f1f3; border-radius: 8px; padding: 3px; }
.tab-item {
  padding: 6px 18px; border-radius: 6px; font-size: 13px; font-weight: 500; color: #646a73; cursor: pointer; transition: all 0.15s;
  &:hover { color: #1f2329; }
  &.active { background: #fff; color: #1f2329; box-shadow: 0 1px 2px rgba(0,0,0,0.06); }
}
.empty-state { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0; text-align: center; }
.empty-title { margin-top: 16px; font-size: 16px; font-weight: 500; color: #8f959e; }
.empty-desc { margin-top: 6px; font-size: 13px; color: #c9cdd4; }
.spaces-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(272px, 1fr)); gap: 20px; }
.space-card { padding: 24px; cursor: pointer; position: relative; }
.space-delete-btn { position: absolute; top: 10px; right: 10px; color: #c9cdd4; opacity: 0; transition: opacity 0.15s; z-index: 1; }
.space-card:hover .space-delete-btn { opacity: 1; }
.space-delete-btn:hover { color: #F54D4D !important; }
.card-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; margin-bottom: 16px; }
.card-icon-text { font-size: 18px; font-weight: 700; color: #fff; }
.card-title { font-size: 15px; font-weight: 600; color: #1f2329; margin-bottom: 8px; }
.card-desc { font-size: 13px; color: #8f959e; line-height: 1.6; margin-bottom: 16px; min-height: 36px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.card-meta { display: flex; gap: 16px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 12px; color: #c0c4cc; }
</style>
