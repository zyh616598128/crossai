<template>
  <div class="optimize-page">
    <el-card>
      <h2>Listing 优化</h2>
      <p class="desc">输入现有 Listing，AI 帮你优化提升转化率</p>
      
      <el-form :model="form" label-width="100px">
        <el-form-item label="原始标题">
          <el-input v-model="form.originalListing.title" placeholder="输入现有标题" />
        </el-form-item>
        
        <el-form-item label="原始五点">
          <el-input 
            v-model="form.originalListing.bulletPointsText" 
            type="textarea"
            :rows="5"
            placeholder="输入现有五点描述，每行一条"
          />
        </el-form-item>
        
        <el-form-item label="优化方向">
          <el-radio-group v-model="form.optimizeType">
            <el-radio label="conversion">提升转化率</el-radio>
            <el-radio label="seo">优化 SEO</el-radio>
            <el-radio label="readability">提升可读性</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="目标关键词">
          <el-input 
            v-model="form.targetKeywords" 
            placeholder="可选，输入想优化的关键词，用逗号分隔"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleOptimize" :loading="loading" size="large">
            开始优化
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-divider />
      
      <div v-if="result" class="result">
        <h3>优化结果</h3>
        
        <el-form label-width="100px">
          <el-form-item label="优化后标题">
            <el-input v-model="result.title" type="textarea" :rows="2" readonly />
          </el-form-item>
          
          <el-form-item label="优化后五点">
            <div v-for="(point, index) in result.bulletPoints" :key="index" class="bullet-point">
              <span class="point-label">{{ index + 1 }}.</span>
              <span>{{ point }}</span>
            </div>
          </el-form-item>
          
          <el-form-item label="优化点">
            <el-tag v-for="(change, index) in result.changes" :key="index" style="margin-right: 10px">
              {{ change }}
            </el-tag>
          </el-form-item>
        </el-form>
        
        <div class="actions">
          <el-button @click="handleCopy">复制</el-button>
          <el-button type="success">保存</el-button>
        </div>
        
        <div class="quota-info">
          本次消耗：{{ result.tokenUsed }} tokens | 剩余额度：{{ result.quotaRemaining }}
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { optimizeListing } from '@/api/listing'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const result = ref(null)

const form = reactive({
  originalListing: {
    title: '',
    bulletPointsText: ''
  },
  optimizeType: 'conversion',
  targetKeywords: ''
})

const handleOptimize = async () => {
  if (!form.originalListing.title && !form.originalListing.bulletPointsText) {
    ElMessage.warning('请输入至少标题或五点描述')
    return
  }
  
  loading.value = true
  try {
    const payload = {
      originalListing: {
        title: form.originalListing.title,
        bulletPoints: form.originalListing.bulletPointsText.split('\n').filter(l => l.trim())
      },
      optimizeType: form.optimizeType,
      targetKeywords: form.targetKeywords
    }
    
    const res = await optimizeListing(payload)
    result.value = res.data
    ElMessage.success('优化成功')
    
    userStore.updateQuota({
      quotaTotal: userStore.quotaTotal,
      quotaUsed: userStore.quotaUsed + Math.ceil(res.data.tokenUsed / 1000)
    })
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  form.originalListing.title = ''
  form.originalListing.bulletPointsText = ''
  form.optimizeType = 'conversion'
  form.targetKeywords = ''
  result.value = null
}

const handleCopy = () => {
  if (!result.value) return
  
  const text = `标题：${result.value.title}\n\n五点描述：\n${result.value.bulletPoints.map((p, i) => `${i+1}. ${p}`).join('\n')}`
  navigator.clipboard.writeText(text)
  ElMessage.success('复制成功')
}
</script>

<style scoped>
.optimize-page {
  max-width: 900px;
  margin: 0 auto;
}

.optimize-page h2 {
  margin-bottom: 10px;
}

.desc {
  color: #909399;
  margin-bottom: 30px;
}

.result {
  margin-top: 30px;
}

.result h3 {
  margin-bottom: 20px;
}

.bullet-point {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.point-label {
  font-weight: bold;
  color: #409EFF;
}

.actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}

.quota-info {
  margin-top: 20px;
  padding: 10px;
  background: #f0f9eb;
  color: #67c23a;
  border-radius: 4px;
  text-align: right;
  font-size: 14px;
}
</style>
