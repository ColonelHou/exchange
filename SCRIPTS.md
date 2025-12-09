# 一键启动/停止脚本使用指南

本项目提供了完整的自动化脚本来管理服务的启动、停止和监控。

## 快速开始

### 首次初始化

在首次使用前，需要初始化项目环境：

```bash
# 使脚本可执行
chmod +x init.sh start.sh stop.sh restart.sh status.sh

# 执行初始化
./init.sh
```

这个脚本将:
- ✅ 检查所有依赖 (Java, Maven, Node.js)
- ✅ 初始化 MySQL 数据库
- ✅ 编译后端项目
- ✅ 安装前端依赖
- ✅ 设置所有脚本的执行权限

### 启动服务

```bash
./start.sh
```

这将同时启动:
- **后端服务**: Spring Boot 应用 (http://localhost:8080)
- **前端服务**: Vue 3 开发服务器 (http://localhost:5173)

**输出示例:**
```
[INFO] 启动后端服务...
[SUCCESS] 后端服务已启动 (http://localhost:8080)

[INFO] 启动前端服务...
[SUCCESS] 前端服务已启动 (http://localhost:5173)

[SUCCESS] 所有服务启动完成！
```

### 停止服务

```bash
./stop.sh
```

这将停止所有运行的服务并清理占用的端口。

### 重启服务

```bash
./restart.sh
```

相当于执行 `./stop.sh && ./start.sh`

### 检查服务状态

```bash
./status.sh
```

这将显示:
- 后端服务运行状态
- 前端服务运行状态
- 数据库连接状态
- 最新日志输出
- 有用的命令提示

**输出示例:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
后端服务状态
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[SUCCESS] 后端服务运行中 (PID: 12345)
  地址: http://localhost:8080
  API: http://localhost:8080/api
[SUCCESS] 后端服务健康
```

---

## 脚本详细说明

### 1. init.sh - 项目初始化

**用途**: 第一次设置项目环境

**执行步骤**:
1. 检查 Java、Maven、Node.js 是否已安装
2. 检查并连接 MySQL 数据库
3. 执行数据库初始化脚本
4. 编译后端项目 (mvn clean install)
5. 安装前端依赖 (npm install)
6. 设置所有脚本的执行权限

**注意事项**:
- 需要 Java 21+、Maven、Node.js 14+
- 需要 MySQL 5.7+ 正在运行
- 首次运行可能需要 5-10 分钟

---

### 2. start.sh - 启动服务

**用途**: 启动后端和前端开发服务

**执行步骤**:
1. 验证依赖已安装
2. 启动后端 Spring Boot 应用
   - 命令: `mvn spring-boot:run`
   - 端口: 8080
   - 日志: `/tmp/exchange-backend.log`
3. 等待后端服务就绪
4. 启动前端开发服务器
   - 命令: `npm run dev`
   - 端口: 5173
   - 日志: `/tmp/exchange-frontend.log`
5. 验证两个服务都已启动

**PID 管理**:
- 后端 PID 存储在: `exchange-backend/.pid`
- 前端 PID 存储在: `exchange-frontend/.pid`

**故障排查**:
```bash
# 查看后端日志
tail -f /tmp/exchange-backend.log

# 查看前端日志
tail -f /tmp/exchange-frontend.log

# 手动检查端口占用
lsof -i :8080  # 后端
lsof -i :5173  # 前端
```

---

### 3. stop.sh - 停止服务

**用途**: 优雅地停止所有运行的服务

**执行步骤**:
1. 读取后端进程 ID
2. 发送 SIGTERM 信号
3. 等待 2 秒
4. 如果仍在运行，发送 SIGKILL 信号
5. 删除 PID 文件
6. 对前端重复上述步骤
7. 杀死占用 8080 和 5173 端口的任何进程

**输出示例**:
```
[INFO] 停止后端服务...
[SUCCESS] 后端服务已停止 (PID: 12345)

[INFO] 停止前端服务...
[SUCCESS] 前端服务已停止 (PID: 12346)
```

---

### 4. restart.sh - 重启服务

**用途**: 重启所有服务（停止后立即启动）

**执行步骤**:
1. 调用 `./stop.sh`
2. 等待 3 秒
3. 调用 `./start.sh`

---

### 5. status.sh - 检查状态

**用途**: 检查所有服务的运行状态和健康情况

**检查项**:
1. **后端服务**
   - PID 是否有效
   - 进程是否运行
   - HTTP 健康检查
2. **前端服务**
   - PID 是否有效
   - 进程是否运行
   - HTTP 健康检查
3. **数据库**
   - MySQL 连接测试
   - 检查 exchange 数据库
4. **日志**
   - 显示最新 5 行后端日志
   - 显示最新 5 行前端日志

**输出示例**:
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
后端服务状态
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[SUCCESS] 后端服务运行中 (PID: 12345)
  地址: http://localhost:8080
  API: http://localhost:8080/api
[SUCCESS] 后端服务健康

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
前端服务状态
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[SUCCESS] 前端服务运行中 (PID: 12346)
  地址: http://localhost:5173
[SUCCESS] 前端服务健康
```

---

## 配置和环境变量

### 默认配置

| 项目 | 值 |
|------|-----|
| 后端地址 | http://localhost:8080 |
| 后端 API | http://localhost:8080/api |
| 前端地址 | http://localhost:5173 |
| MySQL 主机 | localhost:3306 |
| MySQL 用户 | root |
| MySQL 密码 | password |
| MySQL 数据库 | exchange |

### 修改配置

#### 后端配置 (application.yml)

```yaml
# exchange-backend/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/exchange
    username: root
    password: password
  jpa:
    hibernate:
      ddl-auto: update
```

#### 前端配置 (vite.config.ts)

```typescript
// exchange-frontend/vite.config.ts
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

---

## 日志管理

### 查看实时日志

```bash
# 后端日志
tail -f /tmp/exchange-backend.log

# 前端日志
tail -f /tmp/exchange-frontend.log

# 同时查看两个日志
tail -f /tmp/exchange-backend.log &
tail -f /tmp/exchange-frontend.log
```

### 清理日志

```bash
# 清理后端日志
> /tmp/exchange-backend.log

# 清理前端日志
> /tmp/exchange-frontend.log
```

---

## 常见问题

### 问: 启动脚本失败，说找不到 Java？

**答**: 确保 Java 21+ 已安装并在 PATH 中：
```bash
java -version  # 应该输出 Java 版本
echo $JAVA_HOME  # 应该输出 Java 安装路径
```

### 问: 端口 8080 或 5173 已被占用？

**答**:
```bash
# 查看占用端口的进程
lsof -i :8080
lsof -i :5173

# 杀死进程（replace PID with actual process ID）
kill -9 <PID>

# 或使用 stop.sh 脚本自动清理
./stop.sh
```

### 问: 数据库连接失败？

**答**:
```bash
# 检查 MySQL 是否运行
mysql -h localhost -u root -ppassword

# 如果失败，启动 MySQL（macOS）
brew services start mysql

# 或手动执行初始化脚本
mysql -h localhost -u root -ppassword < exchange-backend/src/main/resources/db/init.sql
```

### 问: 如何修改默认端口？

**后端** (application.yml):
```yaml
server:
  port: 9090
```

**前端** (vite.config.ts):
```typescript
server: {
  port: 3000
}
```

### 问: 如何在生产环境部署？

对于生产环境：

**后端**:
```bash
# 构建 JAR 文件
cd exchange-backend
mvn clean package

# 运行 JAR
java -jar target/exchange-app.jar
```

**前端**:
```bash
# 构建生产版本
cd exchange-frontend
npm run build

# 部署 dist 目录到 Web 服务器 (Nginx、Apache 等)
```

---

## 性能优化

### 后端性能调优

修改 `start.sh` 中的 JVM 参数：

```bash
# 增加堆内存
nohup mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx2g -Xms2g" > /tmp/exchange-backend.log 2>&1 &
```

### 前端性能优化

```bash
# 生产构建
npm run build

# 查看构建分析
npm run build -- --analyze
```

---

## Docker 部署（可选）

### 后端 Dockerfile

```dockerfile
FROM openjdk:21-slim
WORKDIR /app
COPY target/exchange-app.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

### 构建和运行

```bash
# 构建镜像
docker build -t exchange-backend .

# 运行容器
docker run -p 8080:8080 exchange-backend
```

---

## 支持和反馈

如有问题，请：
1. 检查日志文件
2. 运行 `./status.sh` 获取诊断信息
3. 查看 README.md 获取更多信息
4. 提交 Issue 或 Pull Request

---

**祝你使用愉快! 🚀**
