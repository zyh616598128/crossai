#!/bin/bash
# CrossAI 防火墙配置脚本
echo "配置 CrossAI 服务端口访问..."

# 检查并配置 iptables
echo "检查 iptables..."
if command -v iptables &> /dev/null; then
    echo "配置 iptables 规则..."
    iptables -I INPUT -p tcp --dport 3000 -j ACCEPT
    iptables -I INPUT -p tcp --dport 8080 -j ACCEPT
    iptables-save > /etc/iptables/rules.v4 2>/dev/null || iptables-save
    echo "✅ iptables 规则已添加"
else
    echo "⚠️  iptables 未安装"
fi

# 检查并配置 firewalld
echo "检查 firewalld..."
if command -v firewall-cmd &> /dev/null; then
    echo "配置 firewalld 规则..."
    firewall-cmd --permanent --add-port=3000/tcp
    firewall-cmd --permanent --add-port=8080/tcp
    firewall-cmd --reload
    echo "✅ firewalld 规则已添加"
else
    echo "⚠️  firewalld 未安装"
fi

# 检查并配置 ufw
echo "检查 ufw..."
if command -v ufw &> /dev/null; then
    echo "配置 ufw 规则..."
    ufw allow 3000/tcp
    ufw allow 8080/tcp
    ufw reload
    echo "✅ ufw 规则已添加"
else
    echo "⚠️  ufw 未安装"
fi

echo "检查服务监听状态..."
netstat -tlnp | grep -E ":3000|:8080"
echo ""
echo "🌐 访问地址："
echo "前端: http://$(curl -s ifconfig.me):3000"
echo "后端: http://$(curl -s ifconfig.me):8080"
echo ""
echo "配置完成！请在云控制台安全组中开放相应端口。"