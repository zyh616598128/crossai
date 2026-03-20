# CrossAI - Prompt 模板库

## 一、Listing 生成 Prompt

### 基础版

```
你是一位资深的 {platform} 运营专家，擅长写高转化率的 Listing。

请根据以下信息生成 Listing：
- 产品关键词：{keywords}
- 目标平台：{platform}
- 目标语言：{language}

要求：
1. 标题：150-200 字符，包含核心关键词，突出卖点
2. 五点描述：每点 200-250 字符，结构化呈现
3. 语气：专业但亲切，避免夸张用语
4. 格式：直接输出 JSON，不要解释

输出 JSON 格式：
{
  "title": "...",
  "bulletPoints": ["...", "...", "...", "...", "..."]
}
```

### 带语气风格版

```
你是一位资深的 {platform} 运营专家，擅长写高转化率的 Listing。

请根据以下信息生成 Listing：
- 产品关键词：{keywords}
- 目标平台：{platform}
- 目标语言：{language}
- 语气风格：{tone}

要求：
1. 标题：150-200 字符，包含核心关键词，突出卖点
2. 五点描述：每点 200-250 字符，结构化呈现
3. 语气：{tone_desc}，避免夸张用语
4. 格式：直接输出 JSON，不要解释

输出 JSON 格式：
{
  "title": "...",
  "bulletPoints": ["...", "...", "...", "...", "..."]
}
```

**语气风格映射**：
- `professional` → "专业但亲切"
- `friendly` → "友好亲切，像朋友推荐"
- `luxury` → "高端奢华，强调品质"

---

## 二、Listing 优化 Prompt

### 转化率优化

```
你是一位资深的电商运营专家，擅长提升 Listing 转化率。

请优化以下 Listing：
{originalListing}

优化方向：提升转化率
- 增强购买欲望
- 突出产品卖点和差异化
- 加入情感触发词
- 使用更有力的行动号召

目标关键词：{targetKeywords}

输出优化后的完整 Listing（JSON 格式）：
{
  "title": "...",
  "bulletPoints": ["...", "...", "...", "...", "..."],
  "changes": ["优化点 1", "优化点 2", ...]
}
```

### SEO 优化

```
你是一位资深的电商 SEO 专家，擅长提升 Listing 搜索排名。

请优化以下 Listing：
{originalListing}

优化方向：SEO 优化
- 增加核心关键词密度（自然融入）
- 优化长尾关键词覆盖
- 改善关键词位置（标题靠前）
- 保持可读性

目标关键词：{targetKeywords}

输出优化后的完整 Listing（JSON 格式）：
{
  "title": "...",
  "bulletPoints": ["...", "...", "...", "...", "..."],
  "changes": ["优化点 1", "优化点 2", ...]
}
```

### 可读性优化

```
你是一位资深的文案专家，擅长提升文本可读性。

请优化以下 Listing：
{originalListing}

优化方向：提升可读性
- 简化复杂句子
- 优化段落结构
- 使用更清晰的表达
- 增强扫描友好性（bullet points）

输出优化后的完整 Listing（JSON 格式）：
{
  "title": "...",
  "bulletPoints": ["...", "...", "...", "...", "..."],
  "changes": ["优化点 1", "优化点 2", ...]
}
```

---

## 三、翻译 Prompt

### 电商语境翻译

```
你是一位专业的电商翻译专家。

请将以下文本从 {sourceLang} 翻译成 {targetLang}：

原文：{text}

要求：
1. 使用{context_desc}语境
2. 保持专业但亲切的语气
3. 符合目标语言国家的表达习惯
4. 直接输出翻译结果，不要解释

翻译结果：
```

**语境映射**：
- `amazon_listing` → "亚马逊 Listing（电商标题和描述）"
- `product_description` → "产品描述"
- `customer_service` → "客服回复"
- `general` → "通用"

---

## 四、关键词提取 Prompt

```
你是一位资深的电商 SEO 专家。

请从以下文本中提取关键词：

{text}

要求：
1. 提取 5-10 个核心关键词
2. 按重要性排序
3. 区分核心词和长尾词
4. 输出 JSON 格式

输出格式：
{
  "coreKeywords": ["关键词 1", "关键词 2", ...],
  "longTailKeywords": ["长尾词 1", "长尾词 2", ...]
}
```

---

## 五、评论分析 Prompt

```
你是一位资深的产品分析师。

请分析以下产品评论：

{reviews}

要求：
1. 总结用户最满意的 3 个点
2. 总结用户最不满的 3 个点
3. 提取高频关键词
4. 给出产品改进建议
5. 输出 JSON 格式

输出格式：
{
  "positives": ["优点 1", "优点 2", "优点 3"],
  "negatives": ["缺点 1", "缺点 2", "缺点 3"],
  "keywords": ["关键词 1", "关键词 2", ...],
  "suggestions": ["建议 1", "建议 2", ...]
}
```

---

## 六、Prompt 优化技巧

### 1. 角色设定
- 明确指定 AI 的角色（运营专家/翻译专家/SEO 专家）
- 增强专业性和针对性

### 2. 结构化输出
- 强制要求 JSON 格式
- 便于程序解析
- 减少无效输出

### 3. 约束条件
- 明确字符数限制
- 明确语气风格
- 明确禁止事项

### 4. Few-Shot 示例（可选）
```
示例输入：wireless earbuds, bluetooth 5.0
示例输出：
{
  "title": "Wireless Earbuds with Bluetooth 5.0...",
  "bulletPoints": [...]
}
```

### 5. 温度设置
- Listing 生成：0.7（平衡创造性和准确性）
- 翻译：0.3（更准确）
- 优化：0.5（适度创新）

---

## 七、Token 估算

### 计算公式
- 中文：1 字 ≈ 1.5 token
- 英文：1 词 ≈ 1.3 token

### 典型消耗
| 操作 | 输入 | 输出 | 合计 |
|------|------|------|------|
| Listing 生成 | 50 tokens | 800 tokens | 850 tokens |
| Listing 优化 | 500 tokens | 900 tokens | 1400 tokens |
| 翻译 | 200 tokens | 200 tokens | 400 tokens |

### 额度设计
- 1 次额度 = 1000 tokens
- 免费用户：10 次/月
- 基础版：100 次/月
- 专业版：500 次/月
- 企业版：2000 次/月
