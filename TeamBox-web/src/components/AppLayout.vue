<script setup lang="ts">
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import Sidebar from './Sidebar.vue'

const route = useRoute()
const isInSpace = () => route.name === 'SpaceDetail'
const isFullPage = () => isInSpace()
</script>

<template>
  <div class="app-layout">
    <Sidebar />
    <main class="main-area">
      <div v-if="isFullPage()" class="top-bar">
        <el-button text :icon="ArrowLeft" @click="$router.push('/spaces')">返回空间列表</el-button>
      </div>
      <div class="main-content" :class="{ 'no-padding': isInSpace() }">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<style scoped>
.app-layout { display: flex; width: 100%; height: 100%; }
.main-area { flex: 1; display: flex; flex-direction: column; height: 100%; overflow: hidden; }
.top-bar { height: 44px; min-height: 44px; display: flex; align-items: center; padding: 0 16px; background: #fff; border-bottom: 1px solid #e5e6eb; gap: 12px; }
.main-content { flex: 1; overflow: auto; background: #f5f6f8; padding: 24px 32px; }
.main-content.no-padding { padding: 0; }
</style>
