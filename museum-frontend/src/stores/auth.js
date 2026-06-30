import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const realName = ref(localStorage.getItem('realName') || '')
  const staffId = ref(localStorage.getItem('staffId') || '')

  function setAuth(authData) {
    token.value = authData.token
    role.value = authData.role
    realName.value = authData.realName
    staffId.value = authData.staffId

    localStorage.setItem('token', authData.token)
    localStorage.setItem('role', authData.role)
    localStorage.setItem('realName', authData.realName)
    localStorage.setItem('staffId', authData.staffId)
  }

  function logout() {
    token.value = ''
    role.value = ''
    realName.value = ''
    staffId.value = ''
    localStorage.clear()
  }

  function isAdmin() {
    return role.value === 'museum_admin'
  }

  return { token, role, realName, staffId, setAuth, logout, isAdmin }
})
