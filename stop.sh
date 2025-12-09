#!/bin/bash

# ========================================
# 中心化交易所系统 - 停止脚本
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
NC='\033[0m'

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

# 停止后端服务
stop_backend() {
    log_info "停止后端服务..."

    if [ -f "$BACKEND_DIR/.pid" ]; then
        pid=$(cat "$BACKEND_DIR/.pid")
        if ps -p "$pid" > /dev/null 2>&1; then
            kill $pid 2>/dev/null || true
            sleep 2
            if ps -p "$pid" > /dev/null 2>&1; then
                kill -9 $pid 2>/dev/null || true
            fi
            rm -f "$BACKEND_DIR/.pid"
            log_success "后端服务已停止 (PID: $pid)"
        else
            log_warning "后端服务未运行"
            rm -f "$BACKEND_DIR/.pid"
        fi
    else
        log_warning "后端服务未运行"
    fi
}

# 停止前端服务
stop_frontend() {
    log_info "停止前端服务..."

    if [ -f "$FRONTEND_DIR/.pid" ]; then
        pid=$(cat "$FRONTEND_DIR/.pid")
        if ps -p "$pid" > /dev/null 2>&1; then
            kill $pid 2>/dev/null || true
            sleep 2
            if ps -p "$pid" > /dev/null 2>&1; then
                kill -9 $pid 2>/dev/null || true
            fi
            rm -f "$FRONTEND_DIR/.pid"
            log_success "前端服务已停止 (PID: $pid)"
        else
            log_warning "前端服务未运行"
            rm -f "$FRONTEND_DIR/.pid"
        fi
    else
        log_warning "前端服务未运行"
    fi
}

# 杀死占用端口的进程
kill_port() {
    local port=$1
    if command -v lsof &> /dev/null; then
        if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
            local pid=$(lsof -Pi :$port -sTCP:LISTEN -t)
            log_info "杀死占用端口 $port 的进程 (PID: $pid)"
            kill -9 $pid 2>/dev/null || true
        fi
    fi
}

# 主函数
main() {
    echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║  中心化交易所系统 - 停止脚本          ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
    echo ""

    log_info "开始停止服务..."
    echo ""

    stop_backend
    echo ""

    stop_frontend
    echo ""

    # 尝试杀死可能占用端口的进程
    log_info "清理端口占用..."
    kill_port 8080
    kill_port 5173
    echo ""

    log_success "所有服务已停止！"
    echo ""
}

# 执行主函数
main
