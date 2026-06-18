import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { AppUser } from '../types'

const TOKEN_KEY = 'football_user_token'
const PROFILE_KEY = 'football_user_profile'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const profile = ref<AppUser | null>(loadProfile())

  const isAuthenticated = computed(() => !!token.value && !!profile.value)
  const membershipLevel = computed(() => profile.value?.membershipLevel ?? 'free')
  const isMember = computed(() => membershipLevel.value !== 'free')
  const isPremium = computed(() => membershipLevel.value === 'premium')

  function loadProfile(): AppUser | null {
    const raw = localStorage.getItem(PROFILE_KEY)
    if (!raw) return null
    try {
      return JSON.parse(raw) as AppUser
    } catch {
      return null
    }
  }

  function setSession(newToken: string, newProfile: AppUser) {
    token.value = newToken
    profile.value = newProfile
    localStorage.setItem(TOKEN_KEY, newToken)
    localStorage.setItem(PROFILE_KEY, JSON.stringify(newProfile))
  }

  function refreshProfile(newProfile: AppUser) {
    profile.value = newProfile
    localStorage.setItem(PROFILE_KEY, JSON.stringify(newProfile))
  }

  function clear() {
    token.value = null
    profile.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(PROFILE_KEY)
  }

  function logout() {
    clear()
  }

  return {
    token,
    profile,
    isAuthenticated,
    membershipLevel,
    isMember,
    isPremium,
    setSession,
    refreshProfile,
    clear,
    logout
  }
})