# 数据库连接测试步骤

如果仍然无法连接数据库，请按以下步骤排查：

## 1. 检查Docker容器状态
```bash
cd D:\back
docker-compose ps
```
应该看到 `db` 和 `phpmyadmin` 容器都在运行。

## 2. 检查数据库是否可访问
```bash
# 测试MySQL连接（需要安装mysql客户端）
mysql -h localhost -P 3307 -u root -ppassword -e "SHOW DATABASES;"
```

或者使用phpMyAdmin：
- 访问 http://localhost:9000
- 用户名: root
- 密码: password
- 检查 `selabdb` 数据库是否存在

## 3. 如果数据库不存在，手动创建
```sql
CREATE DATABASE IF NOT EXISTS selabdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 4. 检查防火墙
确保3307端口没有被防火墙阻止。

## 5. 如果使用Docker Desktop，确保Docker正在运行

## 6. 查看数据库日志
```bash
docker-compose logs db
```

## 常见问题解决

### 问题1: Public Key Retrieval is not allowed
**已解决**: 已在连接URL中添加 `allowPublicKeyRetrieval=true`

### 问题2: 连接超时
- 检查Docker容器是否运行: `docker ps`
- 检查端口是否被占用: `netstat -an | findstr 3307`
- 尝试重启容器: `docker-compose restart db`

### 问题3: 数据库不存在
- 手动创建数据库（见步骤3）
- 或修改配置使用已存在的数据库

