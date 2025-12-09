# 快速开始指南

## 🚀 5 分钟快速启动

### 第一步：初始化项目（仅需一次）

```bash
cd /Users/data/exchange-system  # 进入项目目录
./init.sh                       # 初始化项目
```

**初始化将:**
- ✅ 检查 Java、Maven、Node.js 依赖
- ✅ 初始化 MySQL 数据库
- ✅ 编译后端项目
- ✅ 安装前端依赖

### 第二步：启动服务

```bash
./start.sh
```

**输出应该显示:**
```
[SUCCESS] 后端服务已启动 (http://localhost:8080)
[SUCCESS] 前端服务已启动 (http://localhost:5173)
[SUCCESS] 所有服务启动完成！
```

### 第三步：访问应用

打开浏览器访问：
- **前端应用**: http://localhost:5173
- **后端 API**: http://localhost:8080/api

---

## 📋 常用命令速查表

| 命令 | 说明 |
|------|------|
| `./init.sh` | 首次初始化项目（必须先执行）|
| `./start.sh` | 启动前后端服务 |
| `./stop.sh` | 停止所有服务 |
| `./restart.sh` | 重启服务 |
| `./status.sh` | 查看服务状态和日志 |

---

## 🔍 验证服务是否启动

### 方法 1：使用状态脚本

```bash
./status.sh
```

### 方法 2：手动检查

```bash
# 检查后端服务
curl http://localhost:8080/api/auth/check-email

# 检查前端服务
curl http://localhost:5173
```

### 方法 3：查看日志

```bash
# 查看后端日志
tail -f /tmp/exchange-backend.log

# 查看前端日志
tail -f /tmp/exchange-frontend.log
```

---

## 🧪 测试账户

初始化后可以：

1. **访问注册页面**: http://localhost:5173/register
2. **注册新账户**:
   - Email: test@example.com
   - Password: password123
   - Nickname: TestUser

3. **登录**: http://localhost:5173/login

---

## 📱 主要功能演示

### 1. 用户认证
- 访问 `/login` - 登录页面
- 访问 `/register` - 注册页面
- 使用 JWT Token 认证

### 2. 钱包管理
- 访问 `/wallet` - 查看钱包
- `/deposit` - 充值
- `/withdraw` - 提现

### 3. 现货交易
- 访问 `/trade` - 交易页面
- 查看订单簿
- 下单（买/卖）

### 4. 行情数据
- 访问 `/market` - 行情页面
- 查看 K 线图表
- 实时价格更新（WebSocket）

---

## 🐛 故障排查

### 问题 1：无法启动后端

**错误信息**: `Failed to start backend`

**解决步骤**:
```bash
# 1. 检查 Java 是否安装
java -version

# 2. 检查 MySQL 是否运行
mysql -u root -ppassword -e "SELECT 1"

# 3. 查看详细日志
tail -f /tmp/exchange-backend.log

# 4. 手动启动后端
cd exchange-backend
mvn spring-boot:run
```

### 问题 2：无法启动前端

**错误信息**: `Failed to start frontend`

**解决步骤**:
```bash
# 1. 检查 Node.js 是否安装
node --version
npm --version

# 2. 手动启动前端
cd exchange-frontend
npm install
npm run dev
```

### 问题 3：端口已被占用

**错误信息**: `Port 8080 already in use`

**解决步骤**:
```bash
# 查看占用端口的进程
lsof -i :8080

# 杀死进程
kill -9 <PID>

# 或使用 stop.sh 清理
./stop.sh
```

### 问题 4：数据库连接失败

**错误信息**: `Cannot connect to database`

**解决步骤**:
```bash
# 1. 启动 MySQL (macOS)
brew services start mysql

# 2. 检查连接
mysql -h localhost -u root -ppassword

# 3. 初始化数据库
mysql -h localhost -u root -ppassword < exchange-backend/src/main/resources/db/init.sql
```

---

## 📊 项目结构

```
exchange-system/
├── exchange-backend/          # Spring Boot 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/exchange/   # Java 源代码
│   │   │   └── resources/           # 配置和数据库脚本
│   │   └── test/
│   ├── pom.xml                      # Maven 配置
│   └── .pid                         # 进程 ID 文件
│
├── exchange-frontend/         # Vue 3 前端
│   ├── src/
│   │   ├── components/              # Vue 组件
│   │   ├── views/                   # 页面组件
│   │   ├── stores/                  # Pinia 状态管理
│   │   ├── api/                     # API 客户端
│   │   └── types/                   # TypeScript 类型
│   ├── package.json                 # npm 配置
│   ├── vite.config.ts               # Vite 配置
│   └── .pid                         # 进程 ID 文件
│
├── init.sh                    # 初始化脚本
├── start.sh                   # 启动脚本
├── stop.sh                    # 停止脚本
├── restart.sh                 # 重启脚本
├── status.sh                  # 状态脚本
├── SCRIPTS.md                 # 脚本详细文档
├── QUICK_START.md             # 快速开始（本文件）
└── README.md                  # 项目 README
```

---

## 🔧 配置文件说明

### 后端配置
**文件**: `exchange-backend/src/main/resources/application.yml`

主要配置：
```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/exchange
    username: root
    password: password
  jpa:
    hibernate:
      ddl-auto: update
```

### 前端配置
**文件**: `exchange-frontend/vite.config.ts`

主要配置：
```typescript
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080'
      }
    }
  }
})
```

### 数据库配置
**默认配置**:
- 主机: `localhost`
- 端口: `3306`
- 用户: `root`
- 密码: `password`
- 数据库: `exchange`

---

## 📈 性能相关

### 系统要求

| 组件 | 最低版本 | 推荐版本 |
|------|---------|---------|
| Java | 21 | 21+ |
| Maven | 3.6 | 3.9+ |
| Node.js | 14 | 18+ |
| npm | 6.0 | 8.0+ |
| MySQL | 5.7 | 8.0+ |

### 内存需求
- 后端: 512 MB (建议 1 GB+)
- 前端: 256 MB
- 数据库: 256 MB

---

## 📚 更多信息

详细文档请参考：
- **脚本使用**: 查看 `SCRIPTS.md`
- **项目文档**: 查看 `README.md`
- **后端 API**: 访问 `http://localhost:8080/api`
- **源代码**: 查看 `exchange-backend` 和 `exchange-frontend` 目录

---

## 🆘 获得帮助

遇到问题？

1. **检查日志**
   ```bash
   ./status.sh
   tail -f /tmp/exchange-backend.log
   tail -f /tmp/exchange-frontend.log
   ```

2. **查看文档**
   - SCRIPTS.md - 脚本详细说明
   - README.md - 项目文档
   - 源代码注释 - 代码级文档

3. **常见问题**
   - 见上面的"故障排查"部分

---

## ✨ 快速提示

### 开发技巧

```bash
# 只启动后端（不启动前端）
cd exchange-backend
mvn spring-boot:run

# 只启动前端（不启动后端）
cd exchange-frontend
npm run dev

# 后端构建 JAR 文件
cd exchange-backend
mvn clean package

# 前端构建生产版本
cd exchange-frontend
npm run build
```

### 调试技巧

```bash
# 实时查看后端日志并搜索错误
tail -f /tmp/exchange-backend.log | grep ERROR

# 检查特定端口的所有进程
lsof -i :8080

# 获取进程的详细信息
ps aux | grep java
```

---

**🎉 现在你已准备好使用中心化交易所系统了！**

```bash
./start.sh  # 启动
./stop.sh   # 停止
./status.sh # 查看状态
```

祝你使用愉快！ 🚀
