<template>
  <div class="profile-page">
    <el-card>
      <h2>个人中心</h2>
      
      <el-descriptions title="用户信息" :column="1" border>
        <el-descriptions-item label="邮箱">{{ userStore.email }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ userStore.nickname }}</el-descriptions-item>
        <el-descriptions-item label="订阅状态">
          <el-tag :type="userStore.subscriptionStatus === 2 ? 'success' : 'warning'">
            {{ userStore.subscriptionStatus === 2 ? '付费会员' : '试用用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="剩余额度">
          <span style="font-size: 18px; color: #67c23a; font-weight: bold">
            {{ userStore.quotaRemaining }}
          </span> / {{ userStore.quotaTotal }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <div class="plans">
        <h3>订阅套餐</h3>
        
        <el-row :gutter="20">
          <el-col :span="8" v-for="plan in plans" :key="plan.id">
            <el-card shadow="hover" :class="{ 'current-plan': currentPlan === plan.id }">
              <h4>{{ plan.name }}</h4>
              <div class="price">¥{{ plan.price / 100 }}<span>/月</span></div>
              <ul>
                <li>月度额度：{{ plan.quota }} 次</li>
                <li>Listing 生成 ✓</li>
                <li>Listing 优化 ✓</li>
                <li>多语言翻译 ✓</li>
                <li v-if="plan.id === 'plan_monthly_299'">优先支持 ✓</li>
              </ul>
              <el-button 
                :type="currentPlan === plan.id ? 'success' : 'primary'" 
                style="width: 100%"
                :disabled="currentPlan === plan.id"
              >
                {{ currentPlan === plan.id ? '当前套餐' : '立即订阅' }}
              </el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <el-divider />
      
      <div class="actions">
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const plans = [
  { id: 'plan_monthly_99', name: '基础版', price: 9900, quota: 100 },
  { id: 'plan_monthly_199', name: '专业版', price: 19900, quota: 500 },
  { id: 'plan_monthly_299', name: '企业版', price: 29900, quota: 2000 }
]

const currentPlan = 'plan_monthly_99'  // TODO: 从后端获取

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.profile-page {
  max-width: 1000px;
  margin: 0 auto;
}

.profile-page h2 {
  margin-bottom: 20px;
}

.plans {
  margin-top: 30px;
}

.plans h3 {
  margin-bottom: 20px;
}

.plans .el-card {
  height: 100%;
  text-align: center;
}

.plans .el-card.current-plan {
  border-color: #67c23a;
  background: #f0f9eb;
}

.plans h4 {
  font-size: 20px;
  margin-bottom: 10px;
}

.price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 20px;
}

.price span {
  font-size: 14px;
  color: #909399;
}

.plans ul {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  text-align: left;
}

.plans ul li {
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.plans ul li:last-child {
  border-bottom: none;
}

.actions {
  margin-top: 30px;
  text-align: right;
}
</style>
