import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api } from '../utils/api'

export interface AdminProfile {
  id: number
  username: string
  nickname: string
}

interface LoginResponse {
  token: string
  tokenType: string
  expiresInSeconds: number
  profile: AdminProfile
}

const TOKEN_KEY = 'football_admin_token'
const PROFILE_KEY = 'football_admin_profile'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const profile = ref<AdminProfile | null>(readProfile())
  const isAuthenticated = computed(() => Boolean(token.value))

  async function login(username: string, password: string) {
    const data = await api.post<LoginResponse>('/admin/auth/login', { username, password })
    token.value = data.token
    profile.value = data.profile
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(PROFILE_KEY, JSON.stringify(data.profile))
  }

  async function loadProfile() {
    if (!token.value) return
    profile.value = await api.get<AdminProfile>('/admin/auth/profile')
    localStorage.setItem(PROFILE_KEY, JSON.stringify(profile.value))
  }

  function logout() {
    token.value = ''
    profile.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(PROFILE_KEY)
  }

  return { token, profile, isAuthenticated, login, loadProfile, logout }
})

function readProfile() {
  const raw = localStorage.getItem(PROFILE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as AdminProfile
  } catch {
    return null
  }
}

