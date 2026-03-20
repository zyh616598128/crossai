#!/bin/bash

# CrossAI 快速启动脚本

set -e

echo "========================================="
echo "  CrossAI - 跨境电商 AI 助手"
echo "  快速启动脚本"
echo "========================================="
echo ""

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ 错误：未检测到 Docker，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ 错误：未检测到 Docker Compose，请先安装"
    exit 1
fi

echo "✅ Docker 和 Docker Compose 已安装"
echo ""

# 检查环境变量文件
if [ ! -f .env ]; then
    echo "⚠️  未找到 .env 文件，从 .env.example 复制..."
    cp .env.example .env
    echo "❗ 请编辑 .env 文件，填写 AI_API_KEY 等配置"
    echo ""
    read -p "按回车键继续..."
fi

# 启动服务
echo "🚀 正在启动服务..."
docker-compose up -d

echo ""
echo "⏳ 等待服务启动（约 30 秒）..."
sleep 30

# 检查服务状态
echo ""
echo "📊 服务状态："
docker-compose ps

echo ""
echo "========================================="
echo "  启动完成！"
echo "========================================="
echo ""
echo "🌐 访问地址：http://localhost"
echo "📝 查看日志：docker-compose logs -f"
echo "🛑 停止服务：docker-compose down"
echo ""
echo "⚠️  首次使用请注册账号，新用户赠送 10 次免费额度"
echo ""
