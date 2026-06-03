<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { search } from '@/api/search'
import type { SearchResult } from '@/types/search'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const keyword = ref('')
const results = ref<SearchResult[]>([])
const showResults = ref(false)
const loading = ref(false)
let timer: any = null

function getIcon(type: string) {
  return {DOC:'📄',SHEET:'📊',TABLE:'🗂️',MINDMAP:'🧠',FOLDER:'📁'}[type]||'📄'
}

function doSearch() {
  if (!keyword.value.trim()) { results.value = []; showResults.value = false; return }
  loading.value = true
  search(keyword.value).then(r => { results.value = r || []; showResults.value = true }).finally(() => loading.value = false)
}

watch(keyword, () => {
  if (timer) clearTimeout(timer)
  timer = setTimeout(doSearch, 300)
})

function clickResult(item: SearchResult) {
  showResults.value = false; keyword.value = ''
  router.push(`/spaces/${item.spaceId}`)
  setTimeout(() => router.push(`/spaces/${item.spaceId}`), 100)
}

function onFocus() { if (keyword.value.trim()) showResults.value = true }
function onBlur() { setTimeout(() => showResults.value = false, 200) }
</script>

<template>
  <div class="global-search">
    <el-input
      v-model="keyword" placeholder="搜索资源..." :prefix-icon="Search"
      class="search-input" @focus="onFocus" @blur="onBlur"
      size="default"
    />
    <div v-if="showResults && results.length > 0" class="search-dropdown">
      <div v-for="r in results" :key="r.id" class="search-item" @mousedown.prevent="clickResult(r)">
        <span class="si-icon">{{ getIcon(r.type) }}</span>
        <div class="si-info">
          <span class="si-name">{{ r.name }}</span>
          <span class="si-space">{{ r.spaceName }}</span>
        </div>
        <span class="si-type">{{ {DOC:'文档',SHEET:'表格',TABLE:'应用表格',MINDMAP:'导图',FOLDER:'文件夹'}[r.type]||r.type }}</span>
      </div>
    </div>
    <div v-if="showResults && keyword && results.length === 0 && !loading" class="search-dropdown">
      <div class="search-empty">未找到结果</div>
    </div>
  </div>
</template>

<style scoped>
.global-search { position: relative; width: 320px; z-index: 100; }
.search-input :deep(.el-input__wrapper) {
  border-radius: 20px; background: #f0f1f3; border: none; box-shadow: none;
  transition: all 0.2s ease;
}
.search-input :deep(.el-input__wrapper:hover) { background: #e8eaed; }
.search-input :deep(.el-input.is-focus .el-input__wrapper) {
  background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.search-dropdown {
  position: absolute; top: 44px; left: 0; right: 0;
  background: #fff; border-radius: 12px; box-shadow: 0 8px 30px rgba(0,0,0,0.1);
  max-height: 360px; overflow-y: auto; padding: 8px;
}
.search-item {
  display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 8px;
  cursor: pointer; transition: background 0.12s;
}
.search-item:hover { background: #f0f1f3; }
.si-icon { font-size: 18px; flex-shrink: 0; }
.si-info { flex: 1; overflow: hidden; }
.si-name { display: block; font-size: 13px; font-weight: 500; color: #1f2329; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.si-space { font-size: 11px; color: #8f959e; }
.si-type { font-size: 11px; color: #c9cdd4; flex-shrink: 0; }
.search-empty { padding: 20px; text-align: center; font-size: 13px; color: #c9cdd4; }
</style>
