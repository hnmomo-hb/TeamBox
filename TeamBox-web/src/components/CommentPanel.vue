<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const props = defineProps<{ resourceId: number }>()
const userStore = useUserStore()

const comments = ref<any[]>([])
const newComment = ref('')
const replyToId = ref<number | null>(null)
const replyContent = ref('')
const loading = ref(false)
const currentUserId = computed(() => userStore.token ? 1 : 0)

async function load() {
  loading.value = true
  try { const r = await request.get(`/docs/${props.resourceId}/comments`); comments.value = r.data.data || [] } catch {} finally { loading.value = false }
}

async function handleAddComment(parentId?: number) {
  const content = parentId ? replyContent.value : newComment.value
  if (!content.trim()) return
  try {
    await request.post(`/docs/${props.resourceId}/comments`, { content, parentId: parentId || null })
    if (parentId) { replyToId.value = null; replyContent.value = '' } else { newComment.value = '' }
    await load()
    ElMessage.success('批注已添加')
  } catch (e: any) { ElMessage.error(e.response?.data?.message || '添加失败') }
}

async function toggleResolve(id: number) {
  try { await request.put(`/comments/${id}/resolve`); await load() } catch {}
}

function getThreads() {
  return comments.value.filter((c: any) => !c.parentId)
}

function getReplies(parentId: number) {
  return comments.value.filter((c: any) => c.parentId === parentId)
}

function timeAgo(t: string) {
  if (!t) return ''
  const min = Math.floor((Date.now() - new Date(t).getTime()) / 60000)
  if (min < 1) return '刚刚'; if (min < 60) return `${min}分钟前`
  const h = Math.floor(min / 60); if (h < 24) return `${h}小时前`; return `${Math.floor(h/24)}天前`
}

onMounted(load)
</script>

<template>
  <div class="cp-panel">
    <div class="cp-header"><strong>批注</strong> <span class="cp-count">{{ comments.filter((c:any)=>!c.resolved).length }}</span></div>

    <!-- New comment -->
    <div class="cp-input">
      <el-input v-model="newComment" placeholder="添加批注..." size="small" @keyup.enter="handleAddComment()">
        <template #append><el-button @click="handleAddComment()" :disabled="!newComment.trim()">发送</el-button></template>
      </el-input>
    </div>

    <!-- Threads -->
    <div class="cp-list" v-loading="loading">
      <div v-for="t in getThreads()" :key="t.id" class="cp-thread" :class="{ resolved: t.resolved }">
        <div class="cp-comment">
          <el-avatar :size="24" icon="UserFilled" />
          <div class="cp-body">
            <div class="cp-meta"><span class="cp-author">{{ t.userId === 1 ? 'admin' : 'user'+t.userId }}</span><span class="cp-time">{{ timeAgo(t.createdAt) }}</span></div>
            <p class="cp-text">{{ t.content }}</p>
            <div class="cp-actions">
              <el-button text size="small" @click="replyToId = replyToId===t.id ? null : t.id">回复</el-button>
              <el-button text size="small" @click="toggleResolve(t.id)">{{ t.resolved ? '重新打开' : '解决' }}</el-button>
            </div>
          </div>
        </div>

        <!-- Replies -->
        <div v-for="r in getReplies(t.id)" :key="r.id" class="cp-reply">
          <el-avatar :size="20" icon="UserFilled" />
          <div class="cp-body">
            <div class="cp-meta"><span class="cp-author">user{{ r.userId }}</span><span class="cp-time">{{ timeAgo(r.createdAt) }}</span></div>
            <p class="cp-text">{{ r.content }}</p>
          </div>
        </div>

        <!-- Reply input -->
        <div v-if="replyToId === t.id" class="cp-reply-input">
          <el-input v-model="replyContent" placeholder="输入回复..." size="small" @keyup.enter="handleAddComment(t.id)">
            <template #append><el-button @click="handleAddComment(t.id)">回复</el-button></template>
          </el-input>
        </div>
      </div>
      <div v-if="comments.length===0" class="cp-empty">暂无批注</div>
    </div>
  </div>
</template>

<style scoped>
.cp-panel { height: 100%; display: flex; flex-direction: column; background: #fff; border-left: 1px solid #e5e6eb; width: 280px; }
.cp-header { padding: 14px 16px; display: flex; align-items: center; gap: 8px; border-bottom: 1px solid #f0f1f3; font-size: 14px; }
.cp-count { background: #3370FF; color: #fff; font-size: 11px; border-radius: 10px; padding: 1px 7px; }
.cp-input { padding: 10px 12px; border-bottom: 1px solid #f0f1f3; }
.cp-list { flex: 1; overflow-y: auto; padding: 8px 0; }
.cp-thread { padding: 4px 12px; border-bottom: 1px solid #f5f6f8; }
.cp-thread.resolved { opacity: 0.5; }
.cp-comment, .cp-reply { display: flex; gap: 8px; padding: 6px 0; }
.cp-body { flex: 1; overflow: hidden; }
.cp-meta { display: flex; align-items: center; gap: 8px; margin-bottom: 2px; }
.cp-author { font-size: 12px; font-weight: 600; }
.cp-time { font-size: 11px; color: #8f959e; }
.cp-text { font-size: 13px; line-height: 1.5; }
.cp-actions { display: flex; gap: 4px; margin-top: 4px; }
.cp-reply { margin-left: 32px; }
.cp-reply-input { margin-left: 32px; padding: 4px 0 8px; }
.cp-empty { padding: 40px 0; text-align: center; font-size: 13px; color: #c9cdd4; }
</style>
