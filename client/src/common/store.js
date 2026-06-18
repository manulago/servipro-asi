/**
 * store.js - Global reactive state (Pinia store)
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUser, saveUser, getToken, saveToken, removeToken } from './auth'

export const useStore = defineStore('main', () => {
  const user = ref(getUser())
  const token = ref(getToken())

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.rol === 'ADMIN')
  // isProfessional: true only for PROFESIONAL role (not ADMIN - admin can hire services like a client)
  const isProfessional = computed(() => user.value?.rol === 'PROFESIONAL')

  function login(userData, jwtToken) {
    user.value = userData
    token.value = jwtToken
    saveUser(userData)
    saveToken(jwtToken)
  }

  function logout() {
    user.value = null
    token.value = null
    removeToken()
  }

  function updateUser(userData) {
    user.value = { ...user.value, ...userData }
    saveUser(user.value)
  }

  return { user, token, isAuthenticated, isAdmin, isProfessional, login, logout, updateUser }
})
