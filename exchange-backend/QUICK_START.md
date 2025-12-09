# 登录功能快速入门指南

## 修复摘要

已修复的问题：
- ✓ UserMapper 方法名称和表名错误
- ✓ UserAccountMapper 和 UserAssetMapper 表名错误
- ✓ 缺少测试用户数据

## 测试用户

| 邮箱 | 密码 |
|------|------|
| user1@exchange.local | password123 |
| user2@exchange.local | password123 |
| test@exchange.local | password123 |

## 快速测试

### 1. 初始化数据库
```bash
mysql -u root -p exchange < src/main/resources/db/init.sql
```

### 2. 编译项目
```bash
mvn clean compile
```

### 3. 启动应用
```bash
mvn spring-boot:run
```

### 4. 登录测试
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@exchange.local","password":"password123"}'
```

## 修复文件

1. **UserMapper.java** - 添加 insert, updateById, selectById; 修复表名
2. **UserAccountMapper.java** - 修复表名 (user_account → user_accounts)
3. **UserAssetMapper.java** - 修复表名 (user_asset → assets)
4. **UserService.java** - 添加 findByPhone 方法
5. **init.sql** - 添加测试用户数据

## API 端点

### 登录
```
POST /auth/login
Content-Type: application/json

{
  "email": "user1@exchange.local",
  "password": "password123"
}
```

响应 (成功):
```json
{
  "code": 0,
  "message": "Login successful",
  "data": {
    "user": {...},
    "accessToken": "...",
    "refreshToken": "...",
    "expiresIn": 86400000
  }
}
```

### 注册
```
POST /auth/register
Content-Type: application/json

{
  "email": "newuser@example.com",
  "password": "password123",
  "confirmPassword": "password123",
  "nickname": "New User"
}
```

### 刷新 Token
```
POST /auth/refresh
Content-Type: application/json

{
  "refresh_token": "..."
}
```

### 验证 Token
```
POST /auth/validate
Authorization: Bearer <accessToken>
```

## 关键修复

### UserMapper 新增方法
```java
User selectByEmail(String email);      // 通过邮箱查找用户
User selectById(Long id);              // 通过ID查找用户
User selectByPhone(String phone);      // 通过手机号查找用户
int insert(User user);                 // 插入用户（支持自增ID）
int updateById(User user);             // 更新用户
```

### 表名更正
- user → users
- user_account → user_accounts
- user_asset → assets

### 测试数据
```sql
INSERT INTO users (id, email, phone, password_hash, nickname, status, created_at, updated_at)
VALUES
  (1, 'user1@exchange.local', '13800000001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'User One', 'ACTIVE', NOW(), NOW()),
  (2, 'user2@exchange.local', '13800000002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'User Two', 'ACTIVE', NOW(), NOW()),
  (3, 'test@exchange.local', '13800000003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'Test User', 'ACTIVE', NOW(), NOW());
```

## 预期结果

修复后，登录功能应该能够：
- ✓ 通过邮箱查找用户
- ✓ 验证用户密码（BCrypt）
- ✓ 生成 JWT Token
- ✓ 支持用户注册
- ✓ 支持 Token 刷新和验证

## 故障排除

### 编译错误
- 确保 Mapper 方法名称正确
- 检查 import 语句

### 数据库错误
- 检查 init.sql 是否正确执行
- 验证表名是否正确（users, user_accounts, assets）

### 登录失败
- 确认用户数据已被插入
- 检查密码是否为 password123
- 查看后端日志获取详细错误信息

## 详细文档

查看 `LOGIN_FIX_REPORT.md` 获取完整的修复详情。
