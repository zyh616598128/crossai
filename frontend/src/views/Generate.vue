<template>
  <div class="generate-page">
    <el-card class="form-card">
      <h2 class="page-title">Listing 生成</h2>
      <p class="desc">输入产品关键词，AI 自动生成高转化 Listing</p>
      
      <el-form :model="form" label-width="auto" size="large">
        <el-form-item label="产品关键词">
          <el-input 
            v-model="form.keywords" 
            type="textarea"
            :rows="4"
            placeholder="例如：wireless earbuds, bluetooth 5.0, noise cancelling"
          />
        </el-form-item>
        
        <el-row :gutter="15">
          <el-col :xs="24" :sm="8">
            <el-form-item label="平台">
              <el-select v-model="form.platform" style="width: 100%" placeholder="选择平台">
                <el-option label="Amazon" value="amazon" />
                <el-option label="eBay" value="ebay" />
                <el-option label="TikTok Shop" value="tiktok" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :xs="24" :sm="8">
            <el-form-item label="语言">
              <el-select v-model="form.language" style="width: 100%" placeholder="选择语言">
                <el-option label="中文" value="zh" />
                <el-option label="英语" value="en" />
                <el-option label="日语" value="ja" />
                <el-option label="德语" value="de" />
                <el-option label="法语" value="fr" />
                <el-option label="西班牙语" value="es" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :xs="24" :sm="8">
            <el-form-item label="语气">
              <el-select v-model="form.tone" style="width: 100%" placeholder="选择语气">
                <el-option label="专业" value="professional" />
                <el-option label="亲切" value="friendly" />
                <el-option label="高端" value="luxury" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item class="button-group">
          <el-button type="primary" @click="handleGenerate" :loading="loading" size="large" class="submit-btn">
            生成 Listing
          </el-button>
          <el-button @click="handleReset" size="large">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-divider />
      
      <div v-if="result" class="result">
        <h3 class="result-title">生成结果</h3>
        
        <el-form label-width="auto" size="large">
          <el-form-item label="标题">
            <el-input v-model="result.title" type="textarea" :rows="3" readonly class="result-textarea" />
          </el-form-item>
          
          <el-form-item label="五点描述">
            <div v-for="(point, index) in result.bulletPoints" :key="index" class="bullet-point">
              <span class="point-label">{{ index + 1 }}.</span>
              <span class="point-text">{{ point }}</span>
            </div>
          </el-form-item>
        </el-form>
        
        <div class="actions">
          <el-button @click="handleCopy" class="action-btn">
            <el-icon><CopyDocument /></el-icon>
            复制
          </el-button>
          <el-button type="success" class="action-btn">
            <el-icon><Check /></el-icon>
            保存
          </el-button>
        </div>
        
        <div class="quota-info">
          <el-tag type="success" size="small">本次消耗：{{ result.tokenUsed }} tokens</el-tag>
          <el-tag type="warning" size="small">剩余：{{ result.quotaRemaining }}</el-tag>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { generateListing } from '@/api/listing'
import { useUserStore } from '@/stores/user'
import { CopyDocument, Check } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const result = ref(null)

const form = reactive({
  keywords: '',
  platform: 'amazon',
  language: 'en',
  tone: 'professional'
})

const handleGenerate = async () => {
  if (!form.keywords) {
    ElMessage.warning('请输入产品关键词')
    return
  }
  
  loading.value = true
  try {
    const res = await generateListing(form)
    result.value = res.data
    ElMessage.success('生成成功')
    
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
  form.keywords = ''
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
.generate-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 10px;
}

.form-card {
  border-radius: 12px;
  padding: 25px 20px;
}

.page-title {
  margin-bottom: 10px;
  color: #303133;
  font-size: 24px;
  text-align: center;
}

.desc {
  color: #909399;
  margin-bottom: 30px;
  text-align: center;
  font-size: 14px;
}

.button-group {
  margin-top: 20px;
}

.submit-btn {
  min-width: 150px;
}

.result {
  margin-top: 30px;
}

.result-title {
  margin-bottom: 20px;
  color: #303133;
  font-size: 20px;
}

.result-textarea {
  background: #f5f7fa;
}

.bullet-point {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  padding: 15px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ebf0 100%);
  border-radius: 8px;
  line-height: 1.6;
}

.point-label {
  font-weight: bold;
  color: #409EFF;
  flex-shrink: 0;
}

.point-text {
  flex: 1;
}

.actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.action-btn {
  flex: 1;
  min-width: 120px;
}

.quota-info {
  margin-top: 20px;
  padding: 15px;
  background: linear-gradient(135deg, #f0f9eb 0%, #e6f7d9 100%);
  border-radius: 8px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: center;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .generate-page {
    padding: 5px;
  }
  
  .form-card {
    padding: 20px 15px;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .desc {
    font-size: 13px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 14px;
    margin-bottom: 8px;
  }
  
  :deep(.el-input__inner),
  :deep(.el-textarea__inner) {
    font-size: 15px;
  }
  
  .button-group {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  
  .submit-btn {
    width: 100%;
  }
  
  .bullet-point {
    padding: 12px;
    font-size: 14px;
  }
  
  .actions {
    flex-direction: column;
  }
  
  .action-btn {
    width: 100%;
  }
  
  .quota-info {
    justify-content: flex-start;
  }
}
</style>
