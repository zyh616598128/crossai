<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1 class="logo" @click="$router.push('/')">CrossAI</h1>
          <el-menu mode="horizontal" :router="true" :default-active="$route.path">
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/generate">Listing 生成</el-menu-item>
            <el-menu-item index="/optimize">Listing 优化</el-menu-item>
            <el-menu-item index="/translate">翻译</el-menu-item>
            <el-menu-item index="/history">历史记录</el-menu-item>
          </el-menu>
          <div class="user-info">
            <span v-if="userStore.isLoggedIn">
              额度：{{ userStore.quotaRemaining }}/{{ userStore.quotaTotal }}
              <el-button size="small" @click="$router.push('/profile')">个人中心</el-button>
            </span>
            <el-button v-else size="small" @click="$router.push('/login')">登录</el-button>
          </div>
        </div>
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
const userStore = useUserStore()
</script>

<style>
#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  min-height: 100vh;
}

.el-header {
  background: #409EFF;
  color: white;
  padding: 0 20px;
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
  gap: 20px;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
  margin: 0;
}

.el-menu {
  flex: 1;
  background: transparent;
  border: none;
}

.el-menu-item {
  color: white;
}

.el-menu-item:hover, .el-menu-item.is-active {
  background: rgba(255,255,255,0.2);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.el-main {
  min-height: calc(100vh - 120px);
  padding: 20px;
  background: #f5f7fa;
}

.el-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>
