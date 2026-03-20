<template>
  <div class="generate-page">
    <el-card>
      <h2>Listing 生成</h2>
      <p class="desc">输入产品关键词，AI 自动生成高转化 Listing</p>
      
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品关键词">
          <el-input 
            v-model="form.keywords" 
            type="textarea"
            :rows="3"
            placeholder="例如：wireless earbuds, bluetooth 5.0, noise cancelling"
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="平台">
              <el-select v-model="form.platform" style="width: 100%">
                <el-option label="Amazon" value="amazon" />
                <el-option label="eBay" value="ebay" />
                <el-option label="TikTok Shop" value="tiktok" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="语言">
              <el-select v-model="form.language" style="width: 100%">
                <el-option label="英语" value="en" />
                <el-option label="日语" value="ja" />
                <el-option label="德语" value="de" />
                <el-option label="法语" value="fr" />
                <el-option label="西班牙语" value="es" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="语气">
              <el-select v-model="form.tone" style="width: 100%">
                <el-option label="专业" value="professional" />
                <el-option label="亲切" value="friendly" />
                <el-option label="高端" value="luxury" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <el-button type="primary" @click="handleGenerate" :loading="loading" size="large">
            生成 Listing
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-divider />
      
      <div v-if="result" class="result">
        <h3>生成结果</h3>
        
        <el-form label-width="100px">
          <el-form-item label="标题">
            <el-input v-model="result.title" type="textarea" :rows="2" readonly />
          </el-form-item>
          
          <el-form-item label="五点描述">
            <div v-for="(point, index) in result.bulletPoints" :key="index" class="bullet-point">
              <span class="point-label">{{ index + 1 }}.</span>
              <span>{{ point }}</span>
            </div>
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
import { generateListing } from '@/api/listing'
import { useUserStore } from '@/stores/user'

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
    
    // 更新额度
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
}

.generate-page h2 {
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
