import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'
import type { LoginRequest } from '@/types/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')

  const isLoggedIn = computed(() => !!token.value)

  async function login(form: LoginRequest) {
    const res = await loginApi(form)
    token.value = res.token
    username.value = res.username
    nickname.value = res.nickname
    avatar.value = res.avatar || ''

    localStorage.setItem('token', res.token)
    localStorage.setItem('username', res.username)
    localStorage.setItem('nickname', res.nickname)
    localStorage.setItem('avatar', res.avatar || '')
  }

  function logout() {
    token.value = ''
    username.value = ''
    nickname.value = ''
    avatar.value = ''
    localStorage.clear()
  }

  return { token, username, nickname, avatar, isLoggedIn, login, logout }
})
