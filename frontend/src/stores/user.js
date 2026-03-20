import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userId = ref(localStorage.getItem('userId') || null)
  const token = ref(localStorage.getItem('token') || null)
  const email = ref(localStorage.getItem('email') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const quotaTotal = ref(parseInt(localStorage.getItem('quotaTotal') || '10'))
  const quotaUsed = ref(parseInt(localStorage.getItem('quotaUsed') || '0'))
  
  const isLoggedIn = computed(() => !!userId.value)
  const quotaRemaining = computed(() => quotaTotal.value - quotaUsed.value)
  
  function setUserInfo(info) {
    userId.value = info.userId
    token.value = info.token
    email.value = info.email
    nickname.value = info.nickname || info.email
    quotaTotal.value = info.quotaTotal || 10
    quotaUsed.value = info.quotaUsed || 0
    
    localStorage.setItem('userId', info.userId)
    localStorage.setItem('token', info.token)
    localStorage.setItem('email', info.email)
    if (info.nickname) localStorage.setItem('nickname', info.nickname)
    if (info.quotaTotal) localStorage.setItem('quotaTotal', info.quotaTotal)
    if (info.quotaUsed) localStorage.setItem('quotaUsed', info.quotaUsed)
  }
  
  function logout() {
    userId.value = null
    token.value = null
    email.value = ''
    nickname.value = ''
    quotaTotal.value = 10
    quotaUsed.value = 0
    
    localStorage.removeItem('userId')
    localStorage.removeItem('token')
    localStorage.removeItem('email')
    localStorage.removeItem('nickname')
    localStorage.removeItem('quotaTotal')
    localStorage.removeItem('quotaUsed')
  }
  
  function updateQuota(quotaInfo) {
    quotaTotal.value = quotaInfo.quotaTotal
    quotaUsed.value = quotaInfo.quotaUsed
    localStorage.setItem('quotaTotal', quotaInfo.quotaTotal)
    localStorage.setItem('quotaUsed', quotaInfo.quotaUsed)
  }
  
  return {
    userId,
    token,
    email,
    nickname,
    quotaTotal,
    quotaUsed,
    isLoggedIn,
    quotaRemaining,
    setUserInfo,
    logout,
    updateQuota
  }
})
