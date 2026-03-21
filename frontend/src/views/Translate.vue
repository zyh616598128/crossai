<template>
  <div class="translate-page">
    <el-card>
      <h2>多语言翻译</h2>
      <p class="desc">电商语境翻译，支持中英/日/德/法/西等语言互译</p>
      
      <el-form :model="form" label-width="100px">
        <el-form-item label="原文">
          <el-input 
            v-model="form.text" 
            type="textarea"
            :rows="4"
            placeholder="输入要翻译的内容"
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="源语言">
              <el-select v-model="form.sourceLang" style="width: 100%">
                <el-option label="中文" value="zh" />
                <el-option label="英语" value="en" />
                <el-option label="日语" value="ja" />
                <el-option label="德语" value="de" />
                <el-option label="法语" value="fr" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="目标语言">
              <el-select v-model="form.targetLang" style="width: 100%">
                <el-option label="中文" value="zh" />
                <el-option label="英语" value="en" />
                <el-option label="日语" value="ja" />
                <el-option label="德语" value="de" />
                <el-option label="法语" value="fr" />
                <el-option label="西班牙语" value="es" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="语境">
              <el-select v-model="form.context" style="width: 100%">
                <el-option label="Listing" value="amazon_listing" />
                <el-option label="产品描述" value="product_description" />
                <el-option label="客服回复" value="customer_service" />
                <el-option label="通用" value="general" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <el-button type="primary" @click="handleTranslate" :loading="loading" size="large">
            翻译
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-divider />
      
      <div v-if="result" class="result">
        <h3>翻译结果</h3>
        
        <el-input 
          v-model="result.translatedText" 
          type="textarea"
          :rows="4"
          readonly
          style="margin-bottom: 20px"
        />
        
        <div class="actions">
          <el-button @click="handleCopy">复制</el-button>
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
import { translate } from '@/api/listing'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const result = ref(null)

const form = reactive({
  text: '',
  sourceLang: 'zh',
  targetLang: 'en',
  context: 'amazon_listing'
})

const handleTranslate = async () => {
  if (!form.text) {
    ElMessage.warning('请输入要翻译的内容')
    return
  }
  
  loading.value = true
  try {
    const res = await translate(form)
    result.value = res.data
    ElMessage.success('翻译成功')
    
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
  form.text = ''
  result.value = null
}

const handleCopy = () => {
  if (!result.value) return
  navigator.clipboard.writeText(result.value.translatedText)
  ElMessage.success('复制成功')
}
</script>

<style scoped>
.translate-page {
  max-width: 900px;
  margin: 0 auto;
}

.translate-page h2 {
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
