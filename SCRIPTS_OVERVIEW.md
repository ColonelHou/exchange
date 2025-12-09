# 一键启动/停止脚本概览

## 📦 脚本清单

本项目包含 5 个主要脚本和 3 个文档，用于管理和启动中心化交易所系统。

### 脚本文件

| 脚本 | 大小 | 用途 | 执行时间 |
|------|------|------|---------|
| `init.sh` | 6.0 KB | 首次项目初始化 | 5-10 分钟 |
| `start.sh` | 4.0 KB | 启动前后端服务 | 30-60 秒 |
| `stop.sh` | 3.1 KB | 停止所有服务 | 5-10 秒 |
| `restart.sh` | 0.8 KB | 重启服务 | 1-2 分钟 |
| `status.sh` | 6.0 KB | 检查服务状态 | 5 秒 |

### 文档文件

| 文档 | 内容 |
|------|------|
| `SCRIPTS.md` | 详细的脚本使用指南和配置说明 |
| `QUICK_START.md` | 5 分钟快速开始指南 |
| `SCRIPTS_OVERVIEW.md` | 本文件 - 脚本总览 |

---

## 🎯 脚本工作流

```
初始化（第一次）
    ↓
   ./init.sh
    ↓
检查依赖 → 初始化数据库 → 编译后端 → 安装前端
    ↓
后续操作
    ↓
    ├── ./start.sh      → 启动服务
    ├── ./stop.sh       → 停止服务
    ├── ./restart.sh    → 重启服务
    └── ./status.sh     → 检查状态
```

---

## 📋 脚本详细说明

### 1️⃣ init.sh - 项目初始化

**何时使用**: 首次使用项目时，只需执行一次

**执行命令**:
```bash
./init.sh
```

**做什么**:
1. 检查系统依赖
   - Java 21+
   - Maven 3.6+
   - Node.js 14+
   - MySQL 5.7+

2. 初始化数据库
   - 连接 MySQL
   - 创建 exchange 数据库
   - 执行初始化脚本

3. 编译后端
   ```bash
   mvn clean install -DskipTests
   ```

4. 安装前端依赖
   ```bash
   npm install
   ```

5. 设置脚本权限
   ```bash
   chmod +x *.sh
   ```

**预期输出**:
```
[INFO] 检查系统依赖...
[SUCCESS] ✓ Java 已安装: openjdk version "21"
[SUCCESS] ✓ Maven 已安装
[SUCCESS] ✓ Node.js 已安装: v18.0.0
[SUCCESS] 初始化数据库完成
[INFO] 编译后端项目...
[SUCCESS] 后端项目编译完成
[INFO] 初始化前端项目...
[SUCCESS] 前端项目初始化完成

╔════════════════════════════════════════╗
║  初始化完成！                          ║
╚════════════════════════════════════════╝
```

**故障处理**:
- 如果 MySQL 未运行，会显示警告并提示手动执行
- 如果缺少依赖，会列出并退出

---

### 2️⃣ start.sh - 启动服务

**何时使用**: 日常开发时启动服务

**执行命令**:
```bash
./start.sh
```

**做什么**:
1. 检查依赖（Java、npm）
2. 启动后端服务
   - 路径: `exchange-backend`
   - 命令: `mvn spring-boot:run`
   - 端口: 8080
   - 日志: `/tmp/exchange-backend.log`

3. 启动前端服务
   - 路径: `exchange-frontend`
   - 命令: `npm run dev`
   - 端口: 5173
   - 日志: `/tmp/exchange-frontend.log`

4. 验证两个服务都已启动
5. 显示访问地址

**PID 管理**:
- 后端 PID: `exchange-backend/.pid`
- 前端 PID: `exchange-frontend/.pid`

**预期输出**:
```
╔════════════════════════════════════════╗
║  中心化交易所系统 - 启动脚本          ║
╚════════════════════════════════════════╝

[INFO] 检查依赖...
[SUCCESS] 依赖检查通过

[INFO] 开始启动服务...

[INFO] 启动后端服务...
[INFO] 后端启动中... (PID: 12345)
[SUCCESS] 后端服务已启动 (http://localhost:8080)

[INFO] 启动前端服务...
[INFO] 前端启动中... (PID: 12346)
[SUCCESS] 前端服务已启动 (http://localhost:5173)

[SUCCESS] 所有服务启动完成！

访问地址:
  后端 API: http://localhost:8080/api
  前端应用: http://localhost:5173

提示:
  - 查看后端日志: tail -f /tmp/exchange-backend.log
  - 查看前端日志: tail -f /tmp/exchange-frontend.log
  - 停止服务: ./stop.sh
```

**智能特性**:
- 检测进程是否已运行，避免重复启动
- 自动等待服务启动
- 显示服务 URL 便于访问

---

### 3️⃣ stop.sh - 停止服务

**何时使用**: 需要停止服务时

**执行命令**:
```bash
./stop.sh
```

**做什么**:
1. 读取后端 PID（如果存在）
2. 发送 SIGTERM 信号给后端进程
3. 等待 2 秒
4. 如果进程仍在运行，发送 SIGKILL
5. 删除 PID 文件
6. 对前端重复上述步骤
7. 清理占用的端口（8080 和 5173）

**清理过程**:
```
stop_backend()
  ├── Kill with SIGTERM
  ├── Wait 2 seconds
  ├── Kill -9 if still running
  └── Remove .pid file

stop_frontend()
  ├── Kill with SIGTERM
  ├── Wait 2 seconds
  ├── Kill -9 if still running
  └── Remove .pid file

kill_port(8080, 5173)
  └── Kill any process using these ports
```

**预期输出**:
```
╔════════════════════════════════════════╗
║  中心化交易所系统 - 停止脚本          ║
╚════════════════════════════════════════╝

[INFO] 开始停止服务...

[INFO] 停止后端服务...
[SUCCESS] 后端服务已停止 (PID: 12345)

[INFO] 停止前端服务...
[SUCCESS] 前端服务已停止 (PID: 12346)

[INFO] 清理端口占用...
[SUCCESS] 所有服务已停止！
```

**特点**:
- 优雅关闭：先发 SIGTERM，等待，再强制关闭
- 清理占用的端口，防止端口冲突
- 打印详细的停止过程

---

### 4️⃣ restart.sh - 重启服务

**何时使用**: 需要重启服务时

**执行命令**:
```bash
./restart.sh
```

**做什么**:
1. 调用 `./stop.sh`
2. 等待 3 秒
3. 调用 `./start.sh`

**预期输出**:
```
╔════════════════════════════════════════╗
║  中心化交易所系统 - 重启脚本          ║
╚════════════════════════════════════════╝

[INFO] 停止后端服务...
[SUCCESS] 后端服务已停止 (PID: 12345)

[INFO] 停止前端服务...
[SUCCESS] 前端服务已停止 (PID: 12346)

等待服务完全停止...

[INFO] 开始启动服务...
... (启动日志)
```

**等价于**:
```bash
./stop.sh && sleep 3 && ./start.sh
```

---

### 5️⃣ status.sh - 服务状态检查

**何时使用**: 检查服务运行状态、排查问题

**执行命令**:
```bash
./status.sh
```

**检查内容**:

#### 后端服务状态
- ✅ 进程是否运行
- ✅ HTTP 健康检查
- ✅ 显示地址和 API 端点

#### 前端服务状态
- ✅ 进程是否运行
- ✅ HTTP 健康检查
- ✅ 显示访问地址

#### 数据库状态
- ✅ MySQL 连接测试
- ✅ exchange 数据库存在性检查

#### 日志信息
- ✅ 最近 5 行后端日志
- ✅ 最近 5 行前端日志

#### 有用的命令提示
- ✅ 显示常用命令

**预期输出**:
```
╔════════════════════════════════════════╗
║  中心化交易所系统 - 状态检查          ║
╚════════════════════════════════════════╝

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

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
数据库状态
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[SUCCESS] 数据库连接正常
[SUCCESS] Exchange 数据库存在
```

---

## 🔄 脚本依赖关系

```
init.sh (首次)
    ↓ (检查依赖)
start.sh ←─┐
    ↓      │
running ←─┼─ restart.sh
    ↓      │
stop.sh ←─┘
    ↓
status.sh (可随时运行)
```

---

## 💻 脚本中的环保变量

所有脚本都使用以下变量：

```bash
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/exchange-backend"
FRONTEND_DIR="$PROJECT_DIR/exchange-frontend"
```

这确保了脚本可以在任何位置执行。

---

## 🎨 颜色编码和符号

脚本输出使用颜色编码：

| 颜色 | 含义 | 符号 |
|------|------|------|
| 🔵 蓝色 | 信息消息 | [INFO] |
| 🟢 绿色 | 成功消息 | [SUCCESS] |
| 🟡 黄色 | 警告消息 | [WARNING] |
| 🔴 红色 | 错误消息 | [ERROR] |

---

## 📊 脚本性能

| 脚本 | 平均执行时间 | 网络依赖 |
|------|-------------|---------|
| init.sh | 5-10 分钟 | Maven 中央仓库、npm 官方源 |
| start.sh | 30-60 秒 | MySQL |
| stop.sh | 5-10 秒 | 无 |
| restart.sh | 1-2 分钟 | MySQL |
| status.sh | 5 秒 | MySQL（可选）|

---

## 🔒 安全特性

- ✅ 脚本使用绝对路径避免目录遍历
- ✅ 使用 `set -e` 防止错误传播
- ✅ PID 文件管理防止重复启动
- ✅ 进程信号处理（SIGTERM → SIGKILL）
- ✅ 日志写入临时目录隔离

---

## 🆘 故障处理

### 脚本无法执行

**问题**:
```bash
bash: ./start.sh: Permission denied
```

**解决**:
```bash
chmod +x start.sh stop.sh restart.sh status.sh init.sh
```

### 脚本找不到依赖

**问题**:
```
[ERROR] Java 未安装
```

**解决**:
```bash
# 检查 Java
java -version

# 安装 Java (macOS)
brew install openjdk@21
```

### 脚本中断

**恢复步骤**:
```bash
# 检查什么服务仍在运行
./status.sh

# 清理所有服务
./stop.sh

# 重新启动
./start.sh
```

---

## 📚 查看脚本源代码

所有脚本都有详细的注释，可以查看：

```bash
# 查看脚本内容
cat start.sh

# 使用编辑器打开
vim start.sh
nano start.sh
```

---

## 🌟 高级用法

### 后台运行脚本

```bash
# 启动并在后台运行
nohup ./start.sh > startup.log 2>&1 &

# 检查状态
./status.sh
```

### 定时启动

```bash
# 使用 cron 定时启动（每天早上 9 点）
0 9 * * * cd /Users/data && ./start.sh

# 查看 cron 任务
crontab -l
```

### 创建启动快捷方式

```bash
# 为脚本创建软链接到 /usr/local/bin
sudo ln -s /Users/data/start.sh /usr/local/bin/exchange-start
sudo ln -s /Users/data/stop.sh /usr/local/bin/exchange-stop

# 之后可以直接使用
exchange-start
exchange-stop
```

---

## 📖 相关文档

- **快速开始**: 查看 `QUICK_START.md`
- **详细指南**: 查看 `SCRIPTS.md`
- **项目文档**: 查看 `README.md`
- **源代码**: 查看 `exchange-backend` 和 `exchange-frontend`

---

## ✅ 脚本检查清单

在使用脚本前，确保：

- [ ] 脚本文件存在
- [ ] 脚本具有执行权限 (`chmod +x *.sh`)
- [ ] Java 已安装 (`java -version`)
- [ ] Maven 已安装 (`mvn -version`)
- [ ] Node.js 已安装 (`node -v && npm -v`)
- [ ] MySQL 正在运行
- [ ] 项目根目录下有 `exchange-backend` 和 `exchange-frontend`

---

## 🎯 总结

| 情景 | 使用脚本 |
|------|---------|
| 首次设置 | `./init.sh` |
| 日常启动 | `./start.sh` |
| 停止开发 | `./stop.sh` |
| 快速重启 | `./restart.sh` |
| 排查问题 | `./status.sh` |
| 查看文档 | `SCRIPTS.md` 或 `QUICK_START.md` |

**祝你使用愉快！** 🚀

---

*文档最后更新: 2025-12-03*
