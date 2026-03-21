<template>
  <div class="home">
    <el-card class="welcome-card">
      <h1 class="main-title">欢迎使用 CrossAI</h1>
      <p class="subtitle">跨境电商 AI 助手 - 30 秒生成高转化 Listing</p>
      
      <el-row :gutter="15" class="feature-cards">
        <el-col :xs="24" :sm="6" :md="6">
          <el-card shadow="hover" class="feature-card" @click="$router.push('/generate')">
            <div class="icon-wrapper">
              <el-icon :size="50"><Edit /></el-icon>
            </div>
            <h3>Listing 生成</h3>
            <p>输入关键词，AI 自动生成标题和五点描述</p>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6" :md="6">
          <el-card shadow="hover" class="feature-card" @click="$router.push('/optimize')">
            <div class="icon-wrapper">
              <el-icon :size="50"><MagicStick /></el-icon>
            </div>
            <h3>Listing 优化</h3>
            <p>一键优化现有 Listing，提升转化率</p>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6" :md="6">
          <el-card shadow="hover" class="feature-card" @click="$router.push('/translate')">
            <div class="icon-wrapper">
              <el-icon :size="50"><Translate /></el-icon>
            </div>
            <h3>多语言翻译</h3>
            <p>电商语境翻译，支持中英/日/德/法/西</p>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6" :md="6">
          <el-card shadow="hover" class="feature-card" @click="$router.push('/chinese-support')">
            <div class="icon-wrapper">
              <el-icon :size="50"><UserFilled /></el-icon>
            </div>
            <h3>中文支持</h3>
            <p>专为中国卖家定制的中文AI功能</p>
          </el-card>
        </el-col>
      </el-row>
      
      <div class="cta-section" v-if="!userStore.isLoggedIn">
        <el-button type="primary" size="large" @click="$router.push('/register')" class="cta-btn">
          免费注册，立即体验
        </el-button>
        <p class="note">新用户赠送 10 次免费额度</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { Edit, MagicStick, Translate, UserFilled } from '@element-plus/icons-vue'
const userStore = useUserStore()
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-card {
  text-align: center;
  padding: 30px 20px;
  border-radius: 12px;
}

.main-title {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
  font-weight: 600;
}

.subtitle {
  font-size: 16px;
  color: #909399;
  margin-bottom: 30px;
}

.feature-cards {
  margin-bottom: 30px;
}

.feature-card {
  cursor: pointer;
  transition: all 0.3s;
  padding: 25px 15px;
  height: 100%;
  border-radius: 10px;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
}

.icon-wrapper {
  width: 80px;
  height: 80px;
  margin: 0 auto 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  color: white;
}

.feature-card h3 {
  margin: 15px 0 10px;
  color: #303133;
  font-size: 18px;
}

.feature-card p {
  color: #909399;
  font-size: 14px;
  line-height: 1.5;
}

.cta-section {
  margin-top: 30px;
}

.cta-btn {
  padding: 15px 40px;
  font-size: 16px;
  border-radius: 25px;
}

.note {
  margin-top: 15px;
  color: #909399;
  font-size: 13px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .welcome-card {
    padding: 20px 15px;
  }
  
  .main-title {
    font-size: 24px;
  }
  
  .subtitle {
    font-size: 14px;
  }
  
  .feature-card {
    margin-bottom: 15px;
    padding: 20px 15px;
  }
  
  .icon-wrapper {
    width: 60px;
    height: 60px;
  }
  
  .icon-wrapper .el-icon {
    font-size: 35px !important;
  }
  
  .feature-card h3 {
    font-size: 16px;
  }
  
  .feature-card p {
    font-size: 13px;
  }
  
  .cta-btn {
    padding: 12px 30px;
    font-size: 15px;
    width: 100%;
  }
}
</style>
