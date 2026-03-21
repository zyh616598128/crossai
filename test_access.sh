#!/bin/bash
# CrossAI 端口连通性测试
echo "🌐 测试 CrossAI 服务连通性..."
echo "公网IP: $(curl -s ifconfig.me)"
echo ""
echo "📡 测试前端端口 3000..."
curl -s -o /dev/null -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" http://localhost:3000/ && echo "✅ 前端端口正常" || echo "❌ 前端端口异常"

echo ""
echo "📡 测试后端端口 8080..."  
curl -s -o /dev/null -w "状态码: %{http_code}\n" http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d '{"email":"test@test.com","password":"test","nickname":"test"}' && echo "✅ 后端端口正常" || echo "❌ 后端端口异常"

echo ""
echo "🌍 外网访问测试（需要安全组配置完成）..."
echo "请在手机浏览器测试："
echo "前端: http://$(curl -s ifconfig.me):3000"
echo "后端: http://$(curl -s ifconfig.me):8080"