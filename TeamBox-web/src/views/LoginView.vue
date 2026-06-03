<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { UserFilled, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = ref({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form.value)
    router.replace('/spaces')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="login-bg">
      <div class="bg-shape bg-shape--1"></div>
      <div class="bg-shape bg-shape--2"></div>
      <div class="bg-shape bg-shape--3"></div>
    </div>

    <div class="login-card">
      <!-- Logo & 标题 -->
      <div class="login-header">
        <div class="logo-icon">
          <svg width="36" height="36" viewBox="0 0 36 36" fill="none">
            <rect width="36" height="36" rx="10" fill="#3370FF" />
            <path d="M10 12h16M10 18h12M10 24h14" stroke="#fff" stroke-width="2.4" stroke-linecap="round" />
          </svg>
        </div>
        <h1 class="app-title">TeamBox</h1>
        <p class="app-subtitle">企业协同知识工作台</p>
      </div>

      <!-- 表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        autocomplete="off"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            size="large"
            :prefix-icon="UserFilled"
            name="teambox-username"
            autocomplete="off"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            name="teambox-password"
            autocomplete="new-password"
          />
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <p class="login-footer">TeamBox v1.0 · 安全稳定的企业协同平台</p>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-page {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

// --- 背景渐变 + 几何装饰 ---
.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #eef2ff 0%, #f0f4ff 30%, #f5f6f8 70%, #fafbfc 100%);
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.4;
  pointer-events: none;

  &--1 {
    width: 420px;
    height: 420px;
    background: radial-gradient(circle, rgba(51, 112, 255, 0.1) 0%, transparent 70%);
    top: -120px;
    right: -80px;
  }

  &--2 {
    width: 300px;
    height: 300px;
    background: radial-gradient(circle, rgba(51, 112, 255, 0.08) 0%, transparent 70%);
    bottom: -60px;
    left: -60px;
  }

  &--3 {
    width: 200px;
    height: 200px;
    background: radial-gradient(circle, rgba(51, 112, 255, 0.06) 0%, transparent 70%);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%) translate(200px, -120px);
  }
}

// --- 登录卡片 ---
.login-card {
  position: relative;
  width: 400px;
  padding: 48px 40px 36px;
  background: #fff;
  border-radius: 16px;
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.06),
    0 1px 4px rgba(0, 0, 0, 0.04);
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.logo-icon {
  display: inline-flex;
  margin-bottom: 16px;
}

.app-title {
  font-size: 26px;
  font-weight: 700;
  color: #1f2329;
  letter-spacing: -0.5px;
  margin-bottom: 6px;
}

.app-subtitle {
  font-size: 14px;
  color: #8f959e;
  font-weight: 400;
}

// --- 表单 ---
.login-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  :deep(.el-input__wrapper) {
    padding: 2px 14px;
    height: 44px;
  }

  :deep(.el-input__prefix) {
    margin-right: 8px;
    color: #c0c4cc;
  }
}

.form-actions {
  margin-top: 28px;
  margin-bottom: 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 4px;
}

.login-footer {
  text-align: center;
  font-size: 12px;
  color: #c9cdd4;
  margin-top: 24px;
}
</style>
