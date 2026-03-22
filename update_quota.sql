-- 为 616598128@qq.com 用户补充额度
-- 将额度重置为 1000 次

USE crossai;

-- 检查用户是否存在
SELECT id, email, nickname, quota_total, quota_used, quota_total - quota_used AS quota_remaining 
FROM users 
WHERE email = '616598128@qq.com';

-- 如果用户存在，更新额度为 1000
UPDATE users 
SET quota_total = 1000, 
    quota_used = 0,
    updated_at = NOW()
WHERE email = '616598128@qq.com';

-- 验证更新结果
SELECT id, email, nickname, quota_total, quota_used, quota_total - quota_used AS quota_remaining 
FROM users 
WHERE email = '616598128@qq.com';
