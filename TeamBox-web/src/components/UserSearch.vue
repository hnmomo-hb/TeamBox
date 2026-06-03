<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import request from '@/utils/request'

const props = defineProps<{ modelValue: number[] }>()
const emit = defineEmits<{ (e: 'update:modelValue', v: number[]): void }>()

const options = ref<{id:number;username:string;nickname:string;avatar:string}[]>([])
const loading = ref(false)
const selectedUsers = ref<{id:number;username:string;nickname:string;avatar:string}[]>([])

async function searchUsers(query: string) {
  if (!query || query.length < 1) { options.value = []; return }
  loading.value = true
  try {
    const res = await request.get(`/users/search?keyword=${encodeURIComponent(query)}`)
    options.value = res.data.data || []
  } catch { options.value = [] } finally { loading.value = false }
}

function handleSelect(item: any) {
  if (!props.modelValue.includes(item.id)) {
    emit('update:modelValue', [...props.modelValue, item.id])
    selectedUsers.value.push(item)
    options.value = []
  }
}

function removeUser(id: number) {
  emit('update:modelValue', props.modelValue.filter(i => i !== id))
  selectedUsers.value = selectedUsers.value.filter(u => u.id !== id)
}

async function loadSelected() {
  if (props.modelValue.length === 0) { selectedUsers.value = []; return }
  const existingIds = selectedUsers.value.map(u => u.id)
  const missing = props.modelValue.filter(id => !existingIds.includes(id))
  if (missing.length === 0) return
  for (const id of missing) {
    try {
      const res = await request.get(`/users/search?keyword=${id}`)
      const found = (res.data.data || []).find((u:any) => u.id === id)
      if (found) selectedUsers.value.push(found)
    } catch {}
  }
}

onMounted(() => loadSelected())
watch(() => props.modelValue, loadSelected)
</script>

<template>
  <div class="user-search">
    <!-- Selected tags -->
    <div v-if="selectedUsers.length > 0" class="us-tags">
      <el-tag
        v-for="u in selectedUsers" :key="u.id" closable size="small"
        @close="removeUser(u.id)" type="info"
      >
        {{ u.nickname || u.username }}
      </el-tag>
    </div>

    <el-select
      value=""
      filterable
      remote
      reserve-keyword
      placeholder="输入用户名搜索成员"
      :remote-method="searchUsers"
      :loading="loading"
      popper-class="user-search-dropdown"
      @change="handleSelect"
    >
      <el-option
        v-for="item in options"
        :key="item.id"
        :label="`${item.nickname || item.username} (@${item.username})`"
        :value="item"
        :disabled="modelValue.includes(item.id)"
      >
        <div class="us-option">
          <el-avatar :size="24" icon="UserFilled" />
          <span class="us-name">{{ item.nickname || item.username }}</span>
          <span class="us-uname">@{{ item.username }}</span>
        </div>
      </el-option>
    </el-select>
  </div>
</template>

<style>
.user-search-dropdown .el-select-dropdown__item { height: auto; padding: 6px 12px; }
</style>

<style scoped>
.user-search { width: 100%; }
.us-option { display: flex; align-items: center; gap: 8px; }
.us-name { font-size: 13px; }
.us-uname { font-size: 11px; color: #8f959e; margin-left: auto; }
.us-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
</style>
