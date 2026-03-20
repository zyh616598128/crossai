# CrossAI - 跨境电商 AI 助手

## 项目简介

CrossAI 是一款面向跨境电商卖家的 AI 工具，帮助卖家快速生成和优化 Listing，支持多语言翻译。

### 核心功能

- ✅ **Listing 生成** - 输入关键词，AI 自动生成标题和五点描述
- ✅ **Listing 优化** - 一键优化现有 Listing，提升转化率
- ✅ **多语言翻译** - 电商语境翻译，支持英/日/德/法/西
- ✅ **额度管理** - 免费试用 + 付费订阅
- ✅ **历史记录** - 查看和管理生成的 Listing

## 技术栈

### 后端
- Spring Boot 3.2.x
- Spring AI 1.0.x
- MySQL 8.0
- Redis 7.x
- JWT 认证

### 前端
- Vue 3.4.x
- Element Plus
- Vite
- Pinia

### 部署
- Docker & Docker Compose
- Nginx

## 快速开始

### 1. 环境要求

- JDK 17+
- Node.js 20+
- Docker & Docker Compose
- MySQL 8.0+
- Redis 7.x

### 2. 配置

```bash
# 复制环境变量文件
cp .env.example .env

# 编辑 .env 文件，填写 AI API Key 等配置
vim .env
```

### 3. Docker 启动（推荐）

```bash
# 构建并启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

访问 http://localhost 即可使用

### 4. 本地开发

#### 后端

```bash
cd backend

# 启动 MySQL 和 Redis（或用 Docker）
docker-compose up -d mysql redis

# 修改 application-dev.yml 配置

# 启动后端
mvn spring-boot:run
```

#### 前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

访问 http://localhost:3000

## 项目结构

```
crossai/
├── backend/              # Spring Boot 后端
│   ├── src/main/java/com/crossai/
│   │   ├── controller/   # API 控制器
│   │   ├── service/      # 业务逻辑
│   │   ├── model/        # 数据模型
│   │   ├── repository/   # 数据访问
│   │   ├── config/       # 配置类
│   │   └── common/       # 公共类
│   └── pom.xml
├── frontend/             # Vue3 前端
│   ├── src/
│   │   ├── views/        # 页面组件
│   │   ├── components/   # 公共组件
│   │   ├── api/          # API 调用
│   │   ├── stores/       # Pinia 状态
│   │   └── router/       # 路由
│   └── package.json
├── docker-compose.yml    # Docker 编排
└── README.md
```

## API 文档

### 认证

- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### Listing

- `POST /api/listing/generate` - 生成 Listing
- `POST /api/listing/optimize` - 优化 Listing
- `POST /api/listing/translate` - 翻译
- `GET /api/listing/history` - 历史记录

### 用户

- `GET /api/user/quota` - 查询额度

## 部署到生产环境

### 1. 服务器准备

- 阿里云 ECS（2 核 4G 起步）
- 域名备案
- SSL 证书（Let's Encrypt 免费）

### 2. 部署步骤

```bash
# 1. 安装 Docker
curl -fsSL https://get.docker.com | sh

# 2. 克隆项目
git clone <your-repo> crossai
cd crossai

# 3. 配置环境变量
cp .env.example .env
vim .env  # 修改配置

# 4. 启动服务
docker-compose up -d

# 5. 配置 Nginx（可选，如需 HTTPS）
```

### 3. 环境变量

生产环境务必修改以下配置：

- `JWT_SECRET` - JWT 密钥
- `AI_API_KEY` - AI API 密钥
- 微信支付相关配置

## 开发计划

### v1.0（当前版本）
- [x] Listing 生成
- [x] Listing 优化
- [x] 多语言翻译
- [x] 用户系统
- [x] 额度管理

### v1.1
- [ ] 关键词研究
- [ ] 批量生成
- [ ] 导出功能

### v2.0
- [ ] 评论分析
- [ ] 广告优化建议
- [ ] 竞品监控

## 成本估算

### 启动成本
- 域名：60 元/年
- 服务器：200 元/月（阿里云 2 核 4G）
- 数据库：100 元/月（RDS 基础版）
- AI API：1000-3000 元/月（按用量）

**合计：约 1500-3500 元/月**

### 盈亏平衡
- 客单价：199 元/月
- 平衡点：约 16 个付费用户

## License

MIT

## 联系方式

- 邮箱：support@crossai.com
- 微信：CrossAI-Support
