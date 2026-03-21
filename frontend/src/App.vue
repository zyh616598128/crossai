<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1 class="logo" @click="$router.push('/')">CrossAI</h1>
          
          <!-- 移动端菜单按钮 -->
          <div class="mobile-menu-btn" @click="mobileMenuOpen = !mobileMenuOpen">
            <el-icon :size="24"><Menu v-if="!mobileMenuOpen" /><Close v-else /></el-icon>
          </div>
          
          <!-- 桌面端菜单 -->
          <el-menu 
            mode="horizontal" 
            :router="true" 
            :default-active="$route.path"
            class="desktop-menu"
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/generate">Listing 生成</el-menu-item>
            <el-menu-item index="/optimize">Listing 优化</el-menu-item>
            <el-menu-item index="/translate">翻译</el-menu-item>
            <el-menu-item index="/history">历史记录</el-menu-item>
          </el-menu>
          
          <div class="user-info">
            <span v-if="userStore.isLoggedIn" class="quota-info">
              <el-tag size="small" type="success">额度：{{ userStore.quotaRemaining }}/{{ userStore.quotaTotal }}</el-tag>
              <el-button size="small" @click="$router.push('/profile')">
                <el-icon><User /></el-icon>
              </el-button>
            </span>
            <el-button v-else size="small" type="warning" @click="$router.push('/login')">登录</el-button>
          </div>
        </div>
        
        <!-- 移动端下拉菜单 -->
        <el-collapse-transition>
          <div v-show="mobileMenuOpen" class="mobile-menu">
            <el-menu mode="vertical" :router="true" :default-active="$route.path" @select="mobileMenuOpen = false">
              <el-menu-item index="/">首页</el-menu-item>
              <el-menu-item index="/generate">Listing 生成</el-menu-item>
              <el-menu-item index="/optimize">Listing 优化</el-menu-item>
              <el-menu-item index="/translate">翻译</el-menu-item>
              <el-menu-item index="/history">历史记录</el-menu-item>
              <el-menu-item v-if="userStore.isLoggedIn" index="/profile">个人中心</el-menu-item>
              <el-menu-item v-if="!userStore.isLoggedIn" index="/login">登录</el-menu-item>
            </el-menu>
          </div>
        </el-collapse-transition>
      </el-header>
      
      <el-main>
        <router-view />
      </el-main>
      
      <el-footer>
        <p>© 2026 CrossAI - 跨境电商 AI 助手</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { onMounted, ref } from 'vue'
import { Menu, Close, User } from '@element-plus/icons-vue'

const userStore = useUserStore()
const mobileMenuOpen = ref(false)

// 页面加载时恢复登录状态
onMounted(() => {
  userStore.restoreFromStorage()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  min-height: 100vh;
}

.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 15px;
  height: auto;
  min-height: 60px;
  display: flex;
  flex-direction: column;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px 0;
}

.logo {
  font-size: 22px;
  font-weight: bold;
  cursor: pointer;
  margin: 0;
  color: white;
  white-space: nowrap;
}

.desktop-menu {
  flex: 1;
  background: transparent;
  border: none;
  display: flex;
}

.desktop-menu .el-menu-item {
  color: white;
  font-size: 14px;
  padding: 0 15px;
}

.desktop-menu .el-menu-item:hover, 
.desktop-menu .el-menu-item.is-active {
  background: rgba(255,255,255,0.2);
}

.mobile-menu-btn {
  display: none;
  cursor: pointer;
  color: white;
  padding: 5px;
}

.mobile-menu {
  width: 100%;
  border-top: 1px solid rgba(255,255,255,0.2);
}

.mobile-menu .el-menu {
  background: rgba(255,255,255,0.1);
  border: none;
}

.mobile-menu .el-menu-item {
  color: white;
}

.mobile-menu .el-menu-item:hover,
.mobile-menu .el-menu-item.is-active {
  background: rgba(255,255,255,0.2);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.quota-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.el-main {
  min-height: calc(100vh - 120px);
  padding: 15px;
  background: #f5f7fa;
}

.el-footer {
  text-align: center;
  color: #909399;
  font-size: 13px;
  padding: 15px;
  background: white;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .desktop-menu {
    display: none;
  }
  
  .mobile-menu-btn {
    display: block;
  }
  
  .logo {
    font-size: 20px;
  }
  
  .user-info {
    margin-left: auto;
  }
  
  .quota-info span {
    display: none;
  }
  
  .el-main {
    padding: 10px;
  }
}
</style>
