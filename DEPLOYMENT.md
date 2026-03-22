# CrossAI 跨境电商 AI 助手 - Docker 部署文档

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
- **部署**: Docker + Docker Compose

---

## 🚀 快速部署流程

### 前置条件检查

```bash
# 1. 检查 Docker
docker --version  # 需要 Docker 20.10+

# 2. 检查 Docker Compose
docker compose version  # 需要 Docker Compose 2.x+
```

### 步骤 1: 克隆项目

```bash
cd /path/to/your/workspace
git clone <your-repo-url> crossai
cd crossai
```

### 步骤 2: 配置环境变量

**文件**: `.env` (在项目根目录创建)

```bash
# AI API 配置 (必填)
AI_API_KEY=your-deepseek-api-key-here
AI_BASE_URL=https://api.deepseek.com
AI_MODEL=deepseek-chat

# JWT 密钥 (必填，至少32个字符)
JWT_SECRET=your-jwt-secret-key-must-be-at-least-256-bits-long

# 数据库配置 (可选，默认使用 docker-compose 中的配置)
DB_HOST=mysql
DB_PORT=3306
DB_USERNAME=crossai
DB_PASSWORD=crossai123456

# Redis 配置 (可选)
REDIS_HOST=redis
REDIS_PORT=6379

# 微信支付配置 (可选，如需支付功能)
WECHAT_APPID=
WECHAT_MCHID=
WECHAT_NOTIFY_URL=
```

> **注意**: 
> - `AI_API_KEY` 需要从 [DeepSeek](https://platform.deepseek.com/) 获取
> - `JWT_SECRET` 必须至少32个字符，用于生产环境请使用强随机字符串

### 步骤 3: 启动服务

```bash
# 1. 构建并启动所有服务
docker compose up -d --build

# 2. 查看启动日志
docker compose logs -f

# 3. 等待服务启动完成 (约 60-90 秒)
# 当看到 "Started CrossaiApplication" 和 "nginx started" 时表示启动成功

# 4. 停止服务
docker compose down

# 5. 停止并删除数据卷 (慎用)
docker compose down -v
```

### 步骤 4: 验证服务

```bash
# 1. 检查容器状态
docker compose ps

# 2. 检查本地服务
curl -s http://localhost/ | head -3  # 前端
curl -s http://localhost:8080/actuator/health  # 后端健康检查

# 3. 测试 API
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123","nickname":"测试用户"}'
```

---

## 🔧 服务架构

```
┌─────────────────────────────────────────────────────────────┐
│                        Docker Network                        │
│                                                              │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐      │
│  │   Frontend  │────│   Backend   │────│    MySQL    │      │
│  │   (Nginx)   │    │  (Spring)   │    │   (8.0)     │      │
│  │   :80       │    │   :8080     │    │   :3306     │      │
│  └─────────────┘    └──────┬──────┘    └─────────────┘      │
│                            │                                 │
│                            ▼                                 │
│                     ┌─────────────┐                          │
│                     │    Redis    │                          │
│                     │   (7-alpine)│                          │
│                     │   :6379     │                          │
│                     └─────────────┘                          │
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 配置文件说明

### docker-compose.yml

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: crossai-mysql
    environment:
      MYSQL_ROOT_PASSWORD: crossai123456
      MYSQL_DATABASE: crossai
      MYSQL_USER: crossai
      MYSQL_PASSWORD: crossai123456
    ports:
      - "3306:3306"  # 如需外部访问，保留此端口映射
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7-alpine
    container_name: crossai-redis
    ports:
      - "6379:6379"  # 如需外部访问，保留此端口映射
    volumes:
      - redis_data:/data
    command: redis-server --appendonly yes

  backend:
    build: ./backend
    container_name: crossai-backend
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: mysql
      REDIS_HOST: redis
      AI_API_KEY: ${AI_API_KEY}
      JWT_SECRET: ${JWT_SECRET}
    ports:
      - "8080:8080"  # 如需外部访问后端，保留此端口映射
    depends_on:
      - mysql
      - redis

  frontend:
    build: ./frontend
    container_name: crossai-frontend
    ports:
      - "80:80"      # 默认 HTTP 端口
      # - "443:443"  # 如需 HTTPS，取消注释
    depends_on:
      - backend
```

### 前端 Nginx 配置

**文件**: `frontend/nginx.conf`

```nginx
server {
    listen 80;
    server_name 0.0.0.0;
    
    root /usr/share/nginx/html;
    index index.html;
    
    # 前端静态文件
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # API 代理到后端
    location /api {
        proxy_pass http://backend:8080;  # Docker 内网通信
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
    
    # 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;
}
```

---

## 🔧 常见问题解决

### 问题 1: 后端启动失败 - 数据库连接错误

**错误**: `Communications link failure`

**解决**:
```bash
# 等待 MySQL 完全启动
docker compose logs mysql -f

# 当看到 "ready for connections" 后，重启后端
docker compose restart backend
```

### 问题 2: 后端启动失败 - JWT 密钥太短

**错误**: `The specified key byte array is 216 bits which is not secure enough`

**解决**: 在 `.env` 文件中设置足够长的 JWT secret：
```bash
JWT_SECRET=your-jwt-secret-key-must-be-at-least-256-bits-long-for-production
```

### 问题 3: AI API 调用失败

**错误**: `401 Unauthorized` 或 `API key invalid`

**解决**:
```bash
# 1. 检查 .env 文件中的 API Key
# 2. 重新加载环境变量
docker compose down
docker compose up -d

# 3. 验证后端日志
docker compose logs backend -f
```

### 问题 4: 前端访问 502 错误

**错误**: `502 Bad Gateway`

**解决**:
```bash
# 检查后端是否启动
docker compose ps
docker compose logs backend

# 重启前端
docker compose restart frontend
```

### 问题 5: 数据持久化问题

**场景**: 容器重启后数据丢失

**解决**: 确保使用命名卷：
```bash
# 查看卷
docker volume ls

# 如果使用 docker compose down -v 会删除卷，请使用
docker compose down  # 保留数据卷
```

### 问题 6: 端口冲突

**错误**: `bind: address already in use`

**解决**: 修改 `docker-compose.yml` 中的端口映射：
```yaml
frontend:
  ports:
    - "3000:80"  # 将 80 改为 3000 或其他可用端口
```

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

- [ ] Docker 已安装 (20.10+)
- [ ] Docker Compose 已安装 (2.x+)
- [ ] `.env` 文件已配置
- [ ] AI API Key 已获取
- [ ] JWT Secret 已设置 (至少32字符)
- [ ] 端口 80 未被占用 (或被修改)
- [ ] `docker compose up -d` 执行成功
- [ ] 所有容器状态为 `healthy`
- [ ] http://localhost/ 可以访问前端
- [ ] 注册/登录功能正常
- [ ] AI 生成 Listing 功能正常
- [ ] 移动端布局正常

---

## 🌐 访问地址

```
本地访问: http://localhost/
后端API: http://localhost:8080/api
```

### 生产环境配置

如需使用域名访问，可配置 Nginx 反向代理或使用云服务器：

```nginx
# /etc/nginx/sites-available/crossai
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        proxy_pass http://localhost:80;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 配置 HTTPS (可选)

使用 Let's Encrypt 免费证书：

```bash
# 安装 certbot
sudo apt install certbot python3-certbot-nginx

# 申请证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo systemctl enable certbot.timer
```

---

## 💡 常用命令

```bash
# 查看所有容器状态
docker compose ps

# 查看日志
docker compose logs -f
docker compose logs backend -f
docker compose logs frontend -f

# 重启服务
docker compose restart
docker compose restart backend

# 进入容器
docker exec -it crossai-backend sh
docker exec -it crossai-mysql mysql -u crossai -p

# 备份数据库
docker exec crossai-mysqldump -u root -pcrossai123456 crossai > backup.sql

# 恢复数据库
docker exec -i crossai-mysql mysql -u root -pcrossai123456 crossai < backup.sql

# 清理未使用的镜像和卷
docker system prune -a
docker volume prune
```

---

## 📞 支持

- **项目位置**: `/home/admin/openclaw/workspace/crossai/`
- **后端日志**: `docker compose logs backend`
- **前端日志**: `docker compose logs frontend`
- **数据库**: `docker compose logs mysql`

---

**文档版本**: 2.0  
**最后更新**: 2026-03-22  
**适用版本**: CrossAI MVP v1.0
