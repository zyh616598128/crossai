# CrossAI - API 文档

## 基础信息

- Base URL: `http://localhost:8080/api`
- 认证方式：JWT Token + X-User-Id Header
- 数据格式：JSON

## 认证

### 用户注册

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "nickname": "卖家昵称"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": 1001,
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "user@example.com",
    "nickname": "卖家昵称"
  }
}
```

### 用户登录

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": 1001,
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "user@example.com",
    "nickname": "卖家昵称",
    "subscriptionStatus": 1,
    "quotaTotal": 10,
    "quotaUsed": 0
  }
}
```

---

## Listing 相关

### 生成 Listing

```http
POST /api/listing/generate
Content-Type: application/json
Authorization: Bearer {token}
X-User-Id: 1001

{
  "keywords": "wireless earbuds, bluetooth 5.0, noise cancelling",
  "platform": "amazon",
  "language": "en",
  "tone": "professional"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "listingId": 5001,
    "title": "Wireless Earbuds with Bluetooth 5.0 and Active Noise Cancelling...",
    "bulletPoints": [
      "Advanced Bluetooth 5.0 Technology: Latest Bluetooth 5.0 chip provides...",
      "Active Noise Cancelling: Intelligent noise reduction technology...",
      "...",
      "...",
      "..."
    ],
    "tokenUsed": 850,
    "quotaRemaining": 99
  }
}
```

### 优化 Listing

```http
POST /api/listing/optimize
Content-Type: application/json
Authorization: Bearer {token}
X-User-Id: 1001

{
  "originalListing": {
    "title": "Wireless Earbuds Bluetooth Headphones",
    "bulletPoints": ["Good sound quality", "Long battery life", "..."]
  },
  "optimizeType": "conversion",
  "targetKeywords": "noise cancelling, waterproof"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "listingId": 5002,
    "title": "Wireless Earbuds with Advanced Noise Cancelling and IPX7 Waterproof...",
    "bulletPoints": [...],
    "changes": [
      "增强了防水卖点描述",
      "优化了关键词密度",
      "加入了情感触发词"
    ],
    "tokenUsed": 1200,
    "quotaRemaining": 98
  }
}
```

### 翻译

```http
POST /api/listing/translate
Content-Type: application/json
Authorization: Bearer {token}
X-User-Id: 1001

{
  "text": "无线蓝牙耳机，超长续航 30 小时，IPX7 防水",
  "sourceLang": "zh",
  "targetLang": "en",
  "context": "amazon_listing"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "translatedText": "Wireless Bluetooth Earbuds with 30H Playtime and IPX7 Waterproof",
    "tokenUsed": 300,
    "quotaRemaining": 97
  }
}
```

### 获取历史记录

```http
GET /api/listing/history?platform=amazon
Authorization: Bearer {token}
X-User-Id: 1001
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "id": 5001,
      "userId": 1001,
      "title": "Wireless Earbuds with Bluetooth 5.0...",
      "platform": "amazon",
      "language": "en",
      "optimizeType": "generate",
      "tokenUsed": 850,
      "createdAt": "2026-03-20T10:30:00"
    },
    ...
  ]
}
```

---

## 用户相关

### 获取额度信息

```http
GET /api/user/quota
Authorization: Bearer {token}
X-User-Id: 1001
```

**响应**：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "quotaTotal": 100,
    "quotaUsed": 3,
    "quotaRemaining": 97,
    "subscriptionStatus": 2,
    "subscriptionExpire": "2026-04-20T10:30:00"
  }
}
```

---

## 错误码

| 错误码 | 说明 |
|--------|------|
| 0 | 成功 |
| 1 | 通用错误 |
| 1001 | 额度不足 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 错误响应示例

```json
{
  "code": 1001,
  "message": "额度已用完，请续费",
  "data": null
}
```

```json
{
  "code": 1,
  "message": "用户不存在",
  "data": null
}
```

---

## 请求头说明

| Header | 必填 | 说明 |
|--------|------|------|
| Authorization | 是 | Bearer {token} |
| X-User-Id | 是 | 用户 ID |
| Content-Type | 是 | application/json |

---

## 限流说明

- 免费用户：10 次/月
- 基础版：100 次/月
- 专业版：500 次/月
- 企业版：2000 次/月

**额度计算**：
- 1000 tokens = 1 次额度
- 不足 1000 tokens 按 1000 tokens 计算

---

## 调用示例（JavaScript）

```javascript
const API_BASE = '/api';
const token = localStorage.getItem('token');
const userId = localStorage.getItem('userId');

async function generateListing(keywords) {
  const response = await fetch(`${API_BASE}/listing/generate`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
      'X-User-Id': userId
    },
    body: JSON.stringify({
      keywords: keywords,
      platform: 'amazon',
      language: 'en'
    })
  });
  
  const result = await response.json();
  if (result.code !== 0) {
    throw new Error(result.message);
  }
  
  return result.data;
}

// 使用
generateListing('wireless earbuds')
  .then(data => console.log(data))
  .catch(err => console.error(err));
```
