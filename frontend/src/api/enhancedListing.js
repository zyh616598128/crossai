import request from './request'

// 增强版 Listing 生成（支持中文优化）
export function generateListingEnhanced(data) {
  return request({
    url: '/listing/generate-enhanced',
    method: 'post',
    data
  })
}

// 获取支持的语言列表
export function getSupportedLanguages() {
  return request({
    url: '/listing/supported-languages',
    method: 'get'
  })
}

// 获取中文特殊功能说明
export function getChineseFeatures() {
  return request({
    url: '/listing/chinese-features',
    method: 'get'
  })
}