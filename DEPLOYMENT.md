# CrossAI 跨境电商 AI 助手 - 完整部署文档

## 📋 项目概述

**CrossAI** 是一款面向跨境电商卖家的 AI 工具，帮助卖家快速生成和优化 Listing，支持多语言翻译。

### 核心功能
- ✅ Listing 生成 - 输入关键词，AI 自动生成标题和五点描述
- ✅ Listing 优化 - 一键优化现有 Listing，提升转化率
- ✅ 多语言翻译 - 电商语境翻译，支持英/日/德/法/西
- ✅ 用户系统 - JWT 认证，额度管理
- ✅ 历史记录 - 查看和管理生成的 Listing

### 技术栈
- **后端**: Spring Boot 3.2.3 + Spring AI 1.0.0-M5 + MySQL 8.0 + Redis 7.x
- **前端**: Vue 3.4 + Element Plus + Vite + Pinia
- **AI**: DeepSeek API (deepseek-chat)
- **部署**: 内网穿透 (Cloudflare Tunnel)

---

## 🚀 快速部署流程

### 前置条件检查

```bash
# 1. 检查 Java
java -version  # 需要 JDK 17+

# 2. 检查 Node.js
node -v  # 需要 Node.js 20+

# 3. 检查 Maven
mvn -version  # 需要 Maven 3.6+

# 4. 检查 MySQL
mysql --version  # 需要 MySQL 8.0+

# 5. 检查 Redis
redis-cli --version  # 需要 Redis 7.x
```

### 步骤 1: 数据库准备

```bash
# 创建数据库和用户
sudo mysql -u root << EOF
CREATE DATABASE IF NOT EXISTS crossai DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'crossai'@'localhost' IDENTIFIED WITH mysql_native_password BY 'crossai123';
GRANT ALL PRIVILEGES ON crossai.* TO 'crossai'@'localhost';
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '';
FLUSH PRIVILEGES;
EOF

# 验证连接
mysql -u crossai -pcrossai123 -e "SHOW DATABASES;"
```

### 步骤 2: 配置后端

**文件**: `backend/src/main/resources/application-dev.yml`

```yaml
# 开发环境配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/crossai?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 
  
  data:
    redis:
      host: localhost
      port: 6379

spring.ai.openai.api-key: sk-90c3a7fae6654cad8f290eb04503c448
spring.ai.openai.base-url: https://api.deepseek.com

jwt.secret: crossai-production-secret-key-2026-must-be-at-least-256-bits-long
logging.level.com.crossai: DEBUG
```

**文件**: `backend/src/main/resources/application.yml` (主配置)

```yaml
server:
  port: 8080

spring:
  application:
    name: crossai-backend
  
  datasource:
    url: jdbc:mysql://localhost:3306/crossai?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
  
  data:
    redis:
      host: localhost
      port: 6379
  
  ai:
    openai:
      api-key: sk-90c3a7fae6654cad8f290eb04503c448
      base-url: https://api.deepseek.com
      chat:
        options:
          model: deepseek-chat
          temperature: 0.7

jwt:
  secret: crossai-production-secret-key-2026-must-be-at-least-256-bits-long
  expiration: 86400000

quota:
  free:
    monthly: 10
```

### 步骤 3: 配置前端

**文件**: `frontend/vite.config.js`

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    host: '0.0.0.0',
    allowedHosts: true,  // 移动端访问必需
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

**文件**: `frontend/src/stores/user.js` (Pinia Store)

```javascript
import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

export const useUserStore = defineStore('user', () => {
  const initValue = (key, defaultValue) => {
    try {
      const item = localStorage.getItem(key)
      return item ? (typeof defaultValue === 'number' ? parseInt(item) : item) : defaultValue
    } catch {
      return defaultValue
    }
  }
  
  const userId = ref(initValue('userId', null))
  const token = ref(initValue('token', null))
  const email = ref(initValue('email', ''))
  const nickname = ref(initValue('nickname', ''))
  const quotaTotal = ref(initValue('quotaTotal', 10))
  const quotaUsed = ref(initValue('quotaUsed', 0))
  
  const isLoggedIn = computed(() => !!userId.value)
  const quotaRemaining = computed(() => quotaTotal.value - quotaUsed.value)
  
  watch([userId, token, email, nickname, quotaTotal, quotaUsed], () => {
    if (userId.value) localStorage.setItem('userId', userId.value)
    else localStorage.removeItem('userId')
    
    if (token.value) localStorage.setItem('token', token.value)
    else localStorage.removeItem('token')
    
    if (email.value) localStorage.setItem('email', email.value)
    else localStorage.removeItem('email')
    
    if (nickname.value) localStorage.setItem('nickname', nickname.value)
    else localStorage.removeItem('nickname')
    
    localStorage.setItem('quotaTotal', quotaTotal.value)
    localStorage.setItem('quotaUsed', quotaUsed.value)
  }, { deep: true })
  
  function setUserInfo(info) {
    userId.value = info.userId
    token.value = info.token
    email.value = info.email
    nickname.value = info.nickname || info.email
    quotaTotal.value = info.quotaTotal || 10
    quotaUsed.value = info.quotaUsed || 0
  }
  
  function logout() {
    userId.value = null
    token.value = null
    email.value = ''
    nickname.value = ''
    quotaTotal.value = 10
    quotaUsed.value = 0
  }
  
  function updateQuota(quotaInfo) {
    quotaTotal.value = quotaInfo.quotaTotal
    quotaUsed.value = quotaInfo.quotaUsed
  }
  
  function restoreFromStorage() {
    userId.value = initValue('userId', null)
    token.value = initValue('token', null)
    email.value = initValue('email', '')
    nickname.value = initValue('nickname', '')
    quotaTotal.value = initValue('quotaTotal', 10)
    quotaUsed.value = initValue('quotaUsed', 0)
  }
  
  return {
    userId, token, email, nickname, quotaTotal, quotaUsed,
    isLoggedIn, quotaRemaining,
    setUserInfo, logout, updateQuota, restoreFromStorage
  }
})
```

**文件**: `frontend/src/App.vue` (添加状态恢复)

```javascript
<script setup>
import { useUserStore } from '@/stores/user'
import { onMounted } from 'vue'

const userStore = useUserStore()

onMounted(() => {
  userStore.restoreFromStorage()  // 页面加载时恢复登录状态
})
</script>
```

### 步骤 4: 启动服务

```bash
# 1. 启动后端
cd /path/to/crossai/backend
nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > /tmp/backend.log 2>&1 &

# 等待后端启动 (约 45 秒)
sleep 45
tail -10 /tmp/backend.log  # 应该显示 "Started CrossaiApplication"

# 2. 启动前端
cd /path/to/crossai/frontend
nohup npm run dev -- --host 0.0.0.0 > /tmp/frontend.log 2>&1 &

# 等待前端启动 (约 10 秒)
sleep 10
tail -10 /tmp/frontend.log  # 应该显示 "VITE v5.4.21 ready"
```

### 步骤 5: 配置内网穿透 (Cloudflare Tunnel)

```bash
# 1. 下载 Cloudflare Tunnel
curl -L --output /tmp/cloudflared.deb https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64
chmod +x /tmp/cloudflared.deb

# 2. 启动前端隧道
nohup /tmp/cloudflared.deb tunnel --url http://localhost:3000 > /tmp/cf-frontend.log 2>&1 &

# 3. 启动后端隧道
nohup /tmp/cloudflared.deb tunnel --url http://localhost:8080 > /tmp/cf-backend.log 2>&1 &

# 4. 等待并获取访问地址 (约 15 秒)
sleep 15
grep -aoE 'https://[a-zA-Z0-9-]+\.trycloudflare\.com' /tmp/cf-frontend.log /tmp/cf-backend.log
```

### 步骤 6: 验证服务

```bash
# 1. 检查本地服务
curl -s http://localhost:3000/ | head -3  # 前端
curl -s http://localhost:8080/  # 后端

# 2. 检查公网访问
curl -s --connect-timeout 5 https://your-frontend-domain.trycloudflare.com/ | head -3

# 3. 测试 API
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123","nickname":"测试用户"}'
```

---

## 🔧 常见问题解决

### 问题 1: 后端启动失败 - 数据库连接错误

**错误**: `Access denied for user 'root'@'localhost'`

**解决**:
```bash
sudo mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY ''; FLUSH PRIVILEGES;"
```

### 问题 2: 后端启动失败 - JWT 密钥太短

**错误**: `The specified key byte array is 216 bits which is not secure enough`

**解决**: 确保 JWT secret 至少 32 字符：
```yaml
jwt.secret: crossai-production-secret-key-2026-must-be-at-least-256-bits-long
```

### 问题 3: 前端移动端访问被阻止

**错误**: `Blocked request. This host is not allowed`

**解决**: 在 `vite.config.js` 添加：
```javascript
server: {
  allowedHosts: true
}
```

### 问题 4: Cloudflare Tunnel 频繁断线

**现象**: 5-30 分钟断线一次，显示 502/530 错误

**解决**:
```bash
# 重启隧道
pkill -f cloudflared
sleep 2
nohup /tmp/cloudflared.deb tunnel --url http://localhost:3000 > /tmp/cf-frontend.log 2>&1 &
nohup /tmp/cloudflared.deb tunnel --url http://localhost:8080 > /tmp/cf-backend.log 2>&1 &
sleep 15
grep -aoE 'https://[a-zA-Z0-9-]+\.trycloudflare\.com' /tmp/cf-*.log
```

### 问题 5: 登录成功后仍然显示登录页

**原因**: Pinia store 状态未正确同步

**解决**: 确保 `user.js` 中有 `watch` 监听和 `restoreFromStorage()` 方法，并在 `App.vue` 的 `onMounted` 中调用。

---

## 📱 移动端优化要点

### 1. 响应式导航栏 (App.vue)
- 移动端显示汉堡菜单
- 桌面端显示横向菜单
- 使用 `@media (max-width: 768px)` 切换

### 2. 卡片布局 (Home.vue)
- 使用 Element Plus 响应式栅格
- `<el-col :xs="24" :sm="8" :md="8">`
- 移动端单列，桌面端三列

### 3. 表单优化 (Login.vue, Generate.vue)
- 移动端标签堆叠 (`label-width="auto"`)
- 按钮全宽显示
- 更大的触摸区域

### 4. 字体和间距
- 移动端减小字体大小
- 减小 padding/margin
- 使用相对单位

---

## 🧪 测试账号

```
邮箱：test@example.com
密码：test123
```

---

## 📊 部署检查清单

- [ ] JDK 17+ 已安装
- [ ] Node.js 20+ 已安装
- [ ] Maven 3.6+ 已安装
- [ ] MySQL 8.0 运行中
- [ ] Redis 7.x 运行中
- [ ] 数据库 `crossai` 已创建
- [ ] 数据库用户权限已配置
- [ ] `application-dev.yml` 配置正确
- [ ] `vite.config.js` 配置正确
- [ ] 后端服务启动成功 (端口 8080)
- [ ] 前端服务启动成功 (端口 3000)
- [ ] Cloudflare Tunnel 启动成功
- [ ] 公网可以访问前端
- [ ] 公网可以访问后端 API
- [ ] 注册/登录功能正常
- [ ] 移动端布局正常

---

## 🌐 访问地址格式

```
前端：https://[随机域名].trycloudflare.com
后端：https://[随机域名].trycloudflare.com
```

**注意**: Cloudflare 免费隧道每次重启会生成不同的随机域名。

---

## 💡 优化建议

### 生产环境部署

1. **配置云服务器安全组** (如果有权限)
   - 开放端口 3000 和 8080
   - 直接通过 `http://公网 IP:3000` 访问
   - 稳定，不会断线

2. **使用 Nginx 反向代理**
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       
       location / {
           proxy_pass http://localhost:3000;
       }
       
       location /api {
           proxy_pass http://localhost:8080;
       }
   }
   ```

3. **配置 HTTPS**
   - 使用 Let's Encrypt 免费证书
   - Nginx 配置 SSL

4. **使用 PM2 管理进程**
   ```bash
   npm install -g pm2
   pm2 start npm --name "crossai-frontend" -- run dev
   pm2 start java --name "crossai-backend" -- spring-boot:run
   ```

---

## 📞 支持

- **项目位置**: `/home/admin/openclaw/workspace/crossai/`
- **后端日志**: `/tmp/backend.log`
- **前端日志**: `/tmp/frontend.log`
- **隧道日志**: `/tmp/cf-frontend.log`, `/tmp/cf-backend.log`

---

**文档版本**: 1.0  
**最后更新**: 2026-03-21  
**适用版本**: CrossAI MVP v1.0
