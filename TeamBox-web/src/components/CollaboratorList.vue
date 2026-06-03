<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const props = defineProps<{ resourceId: number }>()
const users = ref<any[]>([])

onMounted(async () => {
  try {
    const r = await request.get(`/docs/${props.resourceId}/online-users`)
    users.value = r.data.data || []
  } catch { users.value = [] }
})
</script>

<template>
  <div class="cl-wrap" v-if="users.length > 0">
    <div v-for="u in users" :key="u.userId" class="cl-avatar" :title="u.nickname || u.username">
      <el-avatar :size="28" icon="UserFilled" />
      <span class="cl-dot"></span>
    </div>
    <span class="cl-count">+{{ users.length }}</span>
  </div>
  <div v-else class="cl-wrap" style="font-size:12px;color:#8f959e">仅你在线</div>
</template>

<style scoped>
.cl-wrap { display: flex; align-items: center; gap: 2px; }
.cl-avatar { position: relative; cursor: pointer; }
.cl-dot { position: absolute; bottom: 0; right: 0; width: 8px; height: 8px; border-radius: 50%; background: #00B578; border: 1.5px solid #fff; }
.cl-count { font-size: 11px; color: #8f959e; margin-left: 4px; }
</style>
