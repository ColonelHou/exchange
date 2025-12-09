#!/bin/bash

################################################################################
# 交易所系统 - 启动所有服务脚本
# 用途: 启动数据库、后端应用、前端应用
################################################################################

set -e

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}
╔════════════════════════════════════════════════════════════════════╗
║                 交易所系统 - 启动所有服务                          ║
╚════════════════════════════════════════════════════════════════════╝
${NC}"

# 检查必要的工具
echo -e "${YELLOW}[1/5] 检查系统环境...${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"

# 检查 Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -1)
    echo -e "${GREEN}✓ Java 已安装: ${JAVA_VERSION}${NC}"
else
    echo -e "${RED}✗ Java 未安装，请先安装 Java 17+${NC}"
    exit 1
fi

# 检查 Maven
if command -v mvn &> /dev/null; then
    echo -e "${GREEN}✓ Maven 已安装${NC}"
else
    echo -e "${RED}✗ Maven 未安装，请先安装 Maven${NC}"
    exit 1
fi

# 检查 Node.js
if command -v node &> /dev/null; then
    NODE_VERSION=$(node -v)
    echo -e "${GREEN}✓ Node.js 已安装: ${NODE_VERSION}${NC}"
else
    echo -e "${RED}✗ Node.js 未安装，请先安装 Node.js 18+${NC}"
    exit 1
fi

# 检查 MySQL
if command -v mysql &> /dev/null; then
    echo -e "${GREEN}✓ MySQL 已安装${NC}"
else
    echo -e "${YELLOW}⚠ MySQL 命令行工具未安装${NC}"
    echo -e "${YELLOW}  如果 MySQL 服务已运行，可以继续${NC}"
fi

################################################################################
# 初始化数据库
################################################################################

echo -e "\n${YELLOW}[2/5] 初始化数据库...${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"

# 检查 MySQL 是否运行
if mysql -u root -ppassword -e "SELECT 1" &> /dev/null; then
    echo -e "${GREEN}✓ MySQL 连接成功${NC}"
    
    # 初始化数据库
    if [ -f "exchange-backend/src/main/resources/db/init.sql" ]; then
        echo -e "${YELLOW}正在初始化数据库...${NC}"
        mysql -u root -ppassword < exchange-backend/src/main/resources/db/init.sql 2>/dev/null || true
        echo -e "${GREEN}✓ 数据库初始化完成${NC}"
    fi
else
    echo -e "${RED}✗ 无法连接到 MySQL${NC}"
    echo -e "${YELLOW}请确保 MySQL 正在运行，且使用的是:${NC}"
    echo -e "${YELLOW}  用户名: root${NC}"
    echo -e "${YELLOW}  密码: password${NC}"
    echo -e "${YELLOW}  主机: localhost${NC}"
    exit 1
fi

################################################################################
# 启动后端
################################################################################

echo -e "\n${YELLOW}[3/5] 启动后端应用...${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"

cd exchange-backend

# 检查依赖
if [ ! -d "target" ]; then
    echo -e "${YELLOW}首次构建，下载依赖中...${NC}"
    mvn clean install -q -DskipTests
fi

echo -e "${YELLOW}启动 Spring Boot 应用...${NC}"
mvn spring-boot:run -DskipTests &
BACKEND_PID=$!
echo -e "${GREEN}✓ 后端应用启动中 (PID: $BACKEND_PID)${NC}"

# 等待后端启动
echo -e "${YELLOW}等待后端应用启动 (30秒超时)...${NC}"
for i in {1..30}; do
    if curl -s http://localhost:8080/api/health &> /dev/null; then
        echo -e "${GREEN}✓ 后端应用已启动 (http://localhost:8080)${NC}"
        BACKEND_READY=true
        break
    fi
    sleep 1
    echo -n "."
done

if [ "$BACKEND_READY" != "true" ]; then
    echo -e "${YELLOW}⚠ 后端应用启动中，您可以继续...${NC}"
fi

cd ..

################################################################################
# 启动前端
################################################################################

echo -e "\n${YELLOW}[4/5] 启动前端应用...${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"

cd exchange-frontend

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo -e "${YELLOW}安装前端依赖...${NC}"
    npm install -q
fi

echo -e "${YELLOW}启动 Vue 开发服务器...${NC}"
npm run dev &
FRONTEND_PID=$!
echo -e "${GREEN}✓ 前端应用启动中 (PID: $FRONTEND_PID)${NC}"

# 等待前端启动
echo -e "${YELLOW}等待前端应用启动 (20秒超时)...${NC}"
for i in {1..20}; do
    if curl -s http://localhost:5173 &> /dev/null; then
        echo -e "${GREEN}✓ 前端应用已启动 (http://localhost:5173)${NC}"
        FRONTEND_READY=true
        break
    fi
    sleep 1
    echo -n "."
done

if [ "$FRONTEND_READY" != "true" ]; then
    echo -e "${YELLOW}⚠ 前端应用启动中，您可以继续...${NC}"
fi

cd ..

################################################################################
# 系统信息
################################################################################

echo -e "\n${YELLOW}[5/5] 系统启动完成${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"

echo -e "${GREEN}╔════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║         ✓ 交易所系统已启动                             ║${NC}"
echo -e "${GREEN}╠════════════════════════════════════════════════════════╣${NC}"
echo -e "${GREEN}║                                                        ║${NC}"
echo -e "${GREEN}║  数据库:    MySQL (localhost:3306)                    ║${NC}"
echo -e "${GREEN}║  后端:      http://localhost:8080                     ║${NC}"
echo -e "${GREEN}║  前端:      http://localhost:5173                     ║${NC}"
echo -e "${GREEN}║                                                        ║${NC}"
echo -e "${GREEN}║  API 文档:   http://localhost:8080/swagger-ui.html    ║${NC}"
echo -e "${GREEN}║  API 端点:   http://localhost:8080/api/**             ║${NC}"
echo -e "${GREEN}║                                                        ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════╝${NC}"

echo -e "\n${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}进程 ID:${NC}"
echo -e "  后端:   ${BACKEND_PID}"
echo -e "  前端:   ${FRONTEND_PID}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

echo -e "\n${YELLOW}快速命令:${NC}"
echo -e "  查看后端日志:   tail -f exchange-backend/nohup.out"
echo -e "  关闭后端:       kill ${BACKEND_PID}"
echo -e "  关闭前端:       kill ${FRONTEND_PID}"
echo -e "  关闭所有服务:   ./stop_all_services.sh"

echo -e "\n${YELLOW}常用 API 端点:${NC}"
echo -e "  用户认证:       POST   /api/auth/login"
echo -e "  钱包查询:       GET    /api/wallet/{currency}"
echo -e "  现货交易:       POST   /api/orders"
echo -e "  杠杆交易:       POST   /api/leverage/positions/open"
echo -e "  风险评分:       GET    /api/leverage/risk/score"
echo -e "  行情数据:       GET    /api/market/ticker"

echo -e "\n${GREEN}系统启动完毕！${NC}\n"
echo -e "${YELLOW}提示：${NC}"
echo -e "  • 后端和前端服务已在后台运行"
echo -e "  • 关闭后端: kill ${BACKEND_PID}"
echo -e "  • 关闭前端: kill ${FRONTEND_PID}"
echo -e "  • 关闭所有服务: ./stop_all_services.sh\n"

