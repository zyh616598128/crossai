<template>
  <div class="chinese-support-page">
    <el-card class="support-card">
      <h2 class="page-title">🌟 中文功能支持</h2>
      <p class="subtitle">专为中国卖家打造的中文AI跨境电商助手</p>
      
      <el-row :gutter="20" class="feature-grid">
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><EditPen /></el-icon>
            </div>
            <h3>中文关键词理解</h3>
            <p>输入中文产品关键词，AI智能理解产品特性，自动生成高质量的英文Listing</p>
            <el-tag type="success" size="small">智能理解</el-tag>
          </div>
        </el-col>
        
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><Connection /></el-icon>
            </div>
            <h3>中英互译优化</h3>
            <p>支持中文与英/日/德/法/西等语言互译，专为电商语境优化</p>
            <el-tag type="warning" size="small">电商专用</el-tag>
          </div>
        </el-col>
        
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><UserFilled /></el-icon>
            </div>
            <h3>文化本土化</h3>
            <p>深度理解中美文化差异，用Native表达方式吸引海外消费者</p>
            <el-tag type="info" size="small">文化适应</el-tag>
          </div>
        </el-col>
        
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><Star /></el-icon>
            </div>
            <h3>专业术语处理</h3>
            <p>准确处理产品技术参数、规格等专业信息，确保翻译精确无误</p>
            <el-tag type="danger" size="small">精准翻译</el-tag>
          </div>
        </el-col>
        
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><TrendCharts /></el-icon>
            </div>
            <h3>转化率优化</h3>
            <p>针对欧美消费者习惯优化Listing结构和表达方式，提升转化率</p>
            <el-tag type="success" size="small">高转化</el-tag>
          </div>
        </el-col>
        
        <el-col :xs="24" :sm="12" :lg="8">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon :size="40"><MagicStick /></el-icon>
            </div>
            <h3>多平台适配</h3>
            <p>针对Amazon、eBay、TikTok Shop等不同平台规则优化内容</p>
            <el-tag type="primary" size="small">平台优化</el-tag>
          </div>
        </el-col>
      </el-row>
      
      <el-divider />
      
      <!-- 使用指南 -->
      <div class="usage-guide">
        <h3>📖 使用指南</h3>
        
        <el-collapse v-model="activeNames">
          <el-collapse-item title="🎯 Listing生成 - 中文关键词使用方法" name="listing">
            <div class="guide-content">
              <h4>操作步骤：</h4>
              <ol>
                <li>在生成页面选择语言为「中文」</li>
                <li>输入中文产品关键词，如：「无线蓝牙耳机 降噪 长续航」</li>
                <li>选择目标平台和语气风格</li>
                <li>点击生成，AI将理解中文含义并生成优质英文Listing</li>
              </ol>
              
              <h4>示例：</h4>
              <div class="example-box">
                <p><strong>中文关键词：</strong>无线蓝牙耳机 主动降噪 30小时续航 快充</p>
                <p><strong>生成效果：</strong>AI理解产品特性，生成突出降噪、续航优势的英文Listing</p>
              </div>
              
              <el-alert
                title="💡 提示：中文处理需要更多算力，消耗额度相对较高，请注意使用"
                type="warning"
                show-icon
                :closable="false"
              />
            </div>
          </el-collapse-item>
          
          <el-collapse-item title="🌐 翻译功能 - 中英互译使用方法" name="translate">
            <div class="guide-content">
              <h4>操作步骤：</h4>
              <ol>
                <li>在翻译页面选择源语言为「中文」，目标语言为需要的语言</li>
                <li>或选择源语言为其他语言，目标语言为「中文」</li>
                <li>输入要翻译的内容</li>
                <li>选择合适的语境（Listing/产品描述/客服回复）</li>
                <li>点击翻译获得专业的电商语境翻译结果</li>
              </ol>
              
              <h4>翻译优势：</h4>
              <ul>
                <li><strong>Listing语境：</strong>针对商品描述优化，突出卖点</li>
                <li><strong>产品描述：</strong>详细准确的专业翻译</li>
                <li><strong>客服回复：</strong>符合客服场景的自然表达</li>
                <li><strong>通用翻译：</strong>日常商务沟通用语</li>
              </ul>
            </div>
          </el-collapse-item>
          
          <el-collapse-item title="⚠️ 注意事项和限制" name="limits">
            <div class="guide-content">
              <el-alert
                title="额度消耗说明"
                type="info"
                description="中文理解和生成需要处理更多tokens，消耗额度约为英文的1.5倍"
                show-icon
                :closable="false"
              />
              
              <el-alert
                style="margin-top: 15px"
                title="精确度保证"
                type="success"
                description="我们会确保技术参数、数字、规格等关键信息的翻译准确性"
                show-icon
                :closable="false"
              />
              
              <el-alert
                style="margin-top: 15px"
                title="持续优化"
                type="warning"
                description="中文AI功能正在持续优化中，如有问题请及时反馈"
                show-icon
                :closable="false"
              />
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
      
      <!-- 快速开始 -->
      <div class="quick-start">
        <h3>🚀 快速开始</h3>
        <div class="start-buttons">
          <el-button type="primary" size="large" @click="goToGenerate">
            <el-icon><Edit /></el-icon>
            尝试中文Listing生成
          </el-button>
          <el-button type="success" size="large" @click="goToTranslate">
            <el-icon><Translate /></el-icon>
            体验中英互译
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { 
  EditPen, Connection, UserFilled, Star, TrendCharts, MagicStick,
  Edit, Translate 
} from '@element-plus/icons-vue'

const router = useRouter()
const activeNames = ref(['listing'])

const goToGenerate = () => {
  router.push('/generate')
}

const goToTranslate = () => {
  router.push('/translate')
}
</script>

<style scoped>
.chinese-support-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 10px;
}

.support-card {
  border-radius: 12px;
  padding: 30px 25px;
}

.page-title {
  text-align: center;
  color: #303133;
  font-size: 28px;
  margin-bottom: 10px;
}

.subtitle {
  text-align: center;
  color: #909399;
  font-size: 16px;
  margin-bottom: 40px;
}

.feature-grid {
  margin-bottom: 40px;
}

.feature-item {
  text-align: center;
  padding: 25px 15px;
  height: 100%;
  border-radius: 10px;
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f2ff 100%);
  transition: all 0.3s;
}

.feature-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.15);
}

.feature-icon {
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

.feature-item h3 {
  margin: 15px 0 10px;
  color: #303133;
  font-size: 18px;
}

.feature-item p {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 15px;
}

.usage-guide {
  margin: 30px 0;
}

.usage-guide h3 {
  color: #303133;
  margin-bottom: 20px;
  font-size: 20px;
}

.guide-content {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.guide-content h4 {
  color: #409EFF;
  margin: 20px 0 10px;
  font-size: 16px;
}

.guide-content ol, .guide-content ul {
  padding-left: 20px;
  line-height: 1.8;
}

.guide-content li {
  margin-bottom: 8px;
  color: #606266;
}

.example-box {
  background: white;
  padding: 15px;
  border-radius: 6px;
  border-left: 4px solid #409EFF;
  margin: 15px 0;
}

.example-box p {
  margin: 5px 0;
  font-size: 14px;
}

.quick-start {
  text-align: center;
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #ebeef5;
}

.quick-start h3 {
  color: #303133;
  margin-bottom: 25px;
  font-size: 20px;
}

.start-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.start-buttons .el-button {
  padding: 15px 30px;
  font-size: 16px;
  border-radius: 25px;
  min-width: 200px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .support-card {
    padding: 20px 15px;
  }
  
  .page-title {
    font-size: 22px;
  }
  
  .subtitle {
    font-size: 14px;
  }
  
  .feature-item {
    margin-bottom: 15px;
    padding: 20px 15px;
  }
  
  .feature-icon {
    width: 60px;
    height: 60px;
  }
  
  .feature-icon .el-icon {
    font-size: 30px !important;
  }
  
  .feature-item h3 {
    font-size: 16px;
  }
  
  .feature-item p {
    font-size: 13px;
  }
  
  .guide-content {
    padding: 15px;
  }
  
  .start-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .start-buttons .el-button {
    width: 100%;
    max-width: 280px;
  }
}
</style>