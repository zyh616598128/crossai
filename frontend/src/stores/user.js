import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 初始化时从 localStorage 读取
  const initValue = (key, defaultValue) => {
    try {
      const item = localStorage.getItem(key)
      return item ? (typeof defaultValue === 'number' ? parseInt(item) : item) : defaultValue
    } catch {
      return defaultValue
    }
  }
  
  const userId = ref(initValue('userId', null))
  const token = ref(initValue('token', null))
  const email = ref(initValue('email', ''))
  const nickname = ref(initValue('nickname', ''))
  const quotaTotal = ref(initValue('quotaTotal', 10))
  const quotaUsed = ref(initValue('quotaUsed', 0))
  
  const isLoggedIn = computed(() => !!userId.value)
  const quotaRemaining = computed(() => quotaTotal.value - quotaUsed.value)
  
  // 监听变化，自动同步到 localStorage
  watch([userId, token, email, nickname, quotaTotal, quotaUsed], () => {
    if (userId.value) localStorage.setItem('userId', userId.value)
    else localStorage.removeItem('userId')
    
    if (token.value) localStorage.setItem('token', token.value)
    else localStorage.removeItem('token')
    
    if (email.value) localStorage.setItem('email', email.value)
    else localStorage.removeItem('email')
    
    if (nickname.value) localStorage.setItem('nickname', nickname.value)
    else localStorage.removeItem('nickname')
    
    localStorage.setItem('quotaTotal', quotaTotal.value)
    localStorage.setItem('quotaUsed', quotaUsed.value)
  }, { deep: true })
  
  function setUserInfo(info) {
    userId.value = info.userId
    token.value = info.token
    email.value = info.email
    nickname.value = info.nickname || info.email
    quotaTotal.value = info.quotaTotal || 10
    quotaUsed.value = info.quotaUsed || 0
    
    // localStorage 由 watch 自动处理
  }
  
  function logout() {
    userId.value = null
    token.value = null
    email.value = ''
    nickname.value = ''
    quotaTotal.value = 10
    quotaUsed.value = 0
  }
  
  function updateQuota(quotaInfo) {
    quotaTotal.value = quotaInfo.quotaTotal
    quotaUsed.value = quotaInfo.quotaUsed
  }
  
  // 从 localStorage 恢复状态（页面刷新时调用）
  function restoreFromStorage() {
    userId.value = initValue('userId', null)
    token.value = initValue('token', null)
    email.value = initValue('email', '')
    nickname.value = initValue('nickname', '')
    quotaTotal.value = initValue('quotaTotal', 10)
    quotaUsed.value = initValue('quotaUsed', 0)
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
    updateQuota,
    restoreFromStorage
  }
})
