-- 创建允许远程连接的用户
CREATE USER IF NOT EXISTS 'crossai'@'%' IDENTIFIED WITH mysql_native_password BY 'crossai123456';
GRANT ALL PRIVILEGES ON crossai.* TO 'crossai'@'%';
GRANT ALL PRIVILEGES ON *.* TO 'root'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;
