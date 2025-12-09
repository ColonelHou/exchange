#!/bin/bash

# ========================================
# 中心化交易所系统 - 启动脚本
# ========================================

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/exchange-backend"
FRONTEND_DIR="$PROJECT_DIR/exchange-frontend"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查依赖
check_dependencies() {
    log_info "检查依赖..."

    if ! command -v java &> /dev/null; then
        log_error "Java 未安装，请先安装 Java 21+"
        exit 1
    fi

    if ! command -v npm &> /dev/null; then
        log_error "npm 未安装，请先安装 Node.js"
        exit 1
    fi

    log_success "依赖检查通过"
}

# 启动后端服务
start_backend() {
    log_info "启动后端服务..."

    if [ ! -d "$BACKEND_DIR" ]; then
        log_error "后端目录不存在: $BACKEND_DIR"
        exit 1
    fi

    cd "$BACKEND_DIR"

    # 检查是否已经在运行
    if [ -f ".pid" ]; then
        pid=$(cat .pid)
        if ps -p "$pid" > /dev/null 2>&1; then
            log_warning "后端服务已在运行 (PID: $pid)"
            return
        fi
    fi

    # 后台启动 Spring Boot 应用
    nohup mvn spring-boot:run > /tmp/exchange-backend.log 2>&1 &
    backend_pid=$!
    echo $backend_pid > .pid

    log_info "后端启动中... (PID: $backend_pid)"

    # 等待服务启动
    sleep 5

    if curl -s http://localhost:8080/api/auth/check-email &> /dev/null; then
        log_success "后端服务已启动 (http://localhost:8080)"
    else
        log_warning "后端服务启动中，请稍候..."
        sleep 5
    fi
}

# 启动前端服务
start_frontend() {
    log_info "启动前端服务..."

    if [ ! -d "$FRONTEND_DIR" ]; then
        log_error "前端目录不存在: $FRONTEND_DIR"
        exit 1
    fi

    cd "$FRONTEND_DIR"

    # 检查依赖是否已安装
    if [ ! -d "node_modules" ]; then
        log_info "安装前端依赖..."
        npm install
    fi

    # 检查是否已经在运行
    if [ -f ".pid" ]; then
        pid=$(cat .pid)
        if ps -p "$pid" > /dev/null 2>&1; then
            log_warning "前端服务已在运行 (PID: $pid)"
            return
        fi
    fi

    # 后台启动开发服务器
    nohup npm run dev > /tmp/exchange-frontend.log 2>&1 &
    frontend_pid=$!
    echo $frontend_pid > .pid

    log_info "前端启动中... (PID: $frontend_pid)"

    # 等待服务启动
    sleep 3

    if curl -s http://localhost:5173 &> /dev/null; then
        log_success "前端服务已启动 (http://localhost:5173)"
    else
        log_warning "前端服务启动中，请稍候..."
        sleep 3
    fi
}

# 主函数
main() {
    echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║  中心化交易所系统 - 启动脚本          ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
    echo ""

    check_dependencies
    echo ""

    log_info "开始启动服务..."
    echo ""

    start_backend
    echo ""

    start_frontend
    echo ""

    log_success "所有服务启动完成！"
    echo ""
    echo -e "${GREEN}访问地址:${NC}"
    echo "  后端 API: http://localhost:8080/api"
    echo "  前端应用: http://localhost:5173"
    echo ""
    echo -e "${YELLOW}提示:${NC}"
    echo "  - 查看后端日志: tail -f /tmp/exchange-backend.log"
    echo "  - 查看前端日志: tail -f /tmp/exchange-frontend.log"
    echo "  - 停止服务: ./stop.sh"
    echo ""
}

# 执行主函数
main
