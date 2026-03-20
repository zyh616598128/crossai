<template>
  <div class="history-page">
    <el-card>
      <h2>历史记录</h2>
      
      <div class="filters">
        <el-select v-model="platform" placeholder="选择平台" clearable @change="loadHistory">
          <el-option label="Amazon" value="amazon" />
          <el-option label="eBay" value="ebay" />
          <el-option label="TikTok Shop" value="tiktok" />
        </el-select>
      </div>
      
      <el-table :data="listings" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="300" show-overflow-tooltip />
        <el-table-column prop="platform" label="平台" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.platform }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="language" label="语言" width="80" />
        <el-table-column prop="optimizeType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeType(row.optimizeType)">
              {{ getTypeLabel(row.optimizeType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button size="small" @click="handleCopy(row)">复制</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 查看详情对话框 -->
    <el-dialog v-model="dialogVisible" title="Listing 详情" width="600px">
      <div v-if="currentListing">
        <el-form label-width="80px">
          <el-form-item label="标题">
            <div>{{ currentListing.title }}</div>
          </el-form-item>
          <el-form-item label="五点描述">
            <div v-for="(point, index) in parseBulletPoints(currentListing.bulletPoints)" :key="index">
              {{ index + 1 }}. {{ point }}
            </div>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getHistory } from '@/api/listing'

const loading = ref(false)
const listings = ref([])
const platform = ref('')
const dialogVisible = ref(false)
const currentListing = ref(null)

const loadHistory = async () => {
  loading.value = true
  try {
    const params = platform.value ? { platform: platform.value } : {}
    const res = await getHistory(params)
    listings.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getTypeLabel = (type) => {
  const map = {
    'generate': '生成',
    'optimize': '优化',
    'translate': '翻译'
  }
  return map[type] || type
}

const getTypeType = (type) => {
  const map = {
    'generate': 'success',
    'optimize': 'warning',
    'translate': 'info'
  }
  return map[type] || ''
}

const parseBulletPoints = (jsonStr) => {
  try {
    return JSON.parse(jsonStr)
  } catch {
    return []
  }
}

const handleView = (row) => {
  currentListing.value = row
  dialogVisible.value = true
}

const handleCopy = (row) => {
  const bulletPoints = parseBulletPoints(row.bulletPoints)
  const text = `标题：${row.title}\n\n五点描述：\n${bulletPoints.map((p, i) => `${i+1}. ${p}`).join('\n')}`
  navigator.clipboard.writeText(text)
  ElMessage.success('复制成功')
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.history-page {
  max-width: 1200px;
  margin: 0 auto;
}

.history-page h2 {
  margin-bottom: 20px;
}

.filters {
  margin-bottom: 20px;
}
</style>
