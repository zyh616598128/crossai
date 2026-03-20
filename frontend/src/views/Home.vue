<template>
  <div class="home">
    <el-card class="welcome-card">
      <h1>欢迎使用 CrossAI</h1>
      <p class="subtitle">跨境电商 AI 助手 - 30 秒生成高转化 Listing</p>
      
      <el-row :gutter="20" class="feature-cards">
        <el-col :span="8">
          <el-card shadow="hover" @click="$router.push('/generate')">
            <el-icon :size="40"><Edit /></el-icon>
            <h3>Listing 生成</h3>
            <p>输入关键词，AI 自动生成标题和五点描述</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" @click="$router.push('/optimize')">
            <el-icon :size="40"><MagicStick /></el-icon>
            <h3>Listing 优化</h3>
            <p>一键优化现有 Listing，提升转化率</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" @click="$router.push('/translate')">
            <el-icon :size="40"><Translate /></el-icon>
            <h3>多语言翻译</h3>
            <p>电商语境翻译，支持英/日/德/法/西</p>
          </el-card>
        </el-col>
      </el-row>
      
      <div class="cta-section" v-if="!userStore.isLoggedIn">
        <el-button type="primary" size="large" @click="$router.push('/register')">
          免费注册，立即体验
        </el-button>
        <p class="note">新用户赠送 10 次免费额度</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-card {
  text-align: center;
  padding: 40px 20px;
}

.welcome-card h1 {
  font-size: 36px;
  color: #303133;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 18px;
  color: #909399;
  margin-bottom: 40px;
}

.feature-cards {
  margin-bottom: 40px;
}

.feature-cards .el-card {
  cursor: pointer;
  transition: transform 0.3s;
  padding: 30px 20px;
}

.feature-cards .el-card:hover {
  transform: translateY(-5px);
}

.feature-cards h3 {
  margin: 15px 0 10px;
  color: #303133;
}

.feature-cards p {
  color: #909399;
  font-size: 14px;
}

.cta-section {
  margin-top: 40px;
}

.cta-section .el-button {
  padding: 15px 40px;
  font-size: 18px;
}

.note {
  margin-top: 15px;
  color: #909399;
  font-size: 14px;
}
</style>
