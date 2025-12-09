#!/bin/bash

# ========================================
# 中心化交易所系统 - 状态检查脚本
# ========================================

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

# 检查后端服务
check_backend() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}后端服务状态${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

    if [ -f "$BACKEND_DIR/.pid" ]; then
        pid=$(cat "$BACKEND_DIR/.pid")
        if ps -p "$pid" > /dev/null 2>&1; then
            log_success "后端服务运行中 (PID: $pid)"
            echo "  地址: http://localhost:8080"
            echo "  API: http://localhost:8080/api"

            # 检查健康状态
            if curl -s http://localhost:8080/api/auth/check-email &> /dev/null; then
                log_success "后端服务健康"
            else
                log_warning "后端服务可能不健康，请检查日志"
            fi
        else
            log_error "后端服务已停止 (PID 文件存在但进程已结束)"
        fi
    else
        log_error "后端服务未运行"
    fi
    echo ""
}

# 检查前端服务
check_frontend() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}前端服务状态${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

    if [ -f "$FRONTEND_DIR/.pid" ]; then
        pid=$(cat "$FRONTEND_DIR/.pid")
        if ps -p "$pid" > /dev/null 2>&1; then
            log_success "前端服务运行中 (PID: $pid)"
            echo "  地址: http://localhost:5173"

            # 检查健康状态
            if curl -s http://localhost:5173 &> /dev/null; then
                log_success "前端服务健康"
            else
                log_warning "前端服务可能不健康，请检查日志"
            fi
        else
            log_error "前端服务已停止 (PID 文件存在但进程已结束)"
        fi
    else
        log_error "前端服务未运行"
    fi
    echo ""
}

# 检查数据库连接
check_database() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}数据库状态${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

    if command -v mysql &> /dev/null; then
        if mysql -h localhost -u root -ppassword -e "SELECT 1" &> /dev/null; then
            log_success "数据库连接正常"
            # 检查数据库是否存在
            if mysql -h localhost -u root -ppassword -e "USE exchange" &> /dev/null; then
                log_success "Exchange 数据库存在"
            else
                log_error "Exchange 数据库不存在"
            fi
        else
            log_error "无法连接数据库"
            echo "  请确保 MySQL 服务正在运行"
            echo "  默认连接: localhost:3306 user: root password: password"
        fi
    else
        log_warning "MySQL 客户端未安装，跳过数据库检查"
    fi
    echo ""
}

# 检查日志文件
check_logs() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}日志文件${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

    if [ -f "/tmp/exchange-backend.log" ]; then
        log_success "后端日志: /tmp/exchange-backend.log"
        echo "  最新 5 行:"
        tail -5 /tmp/exchange-backend.log | sed 's/^/    /'
    fi
    echo ""

    if [ -f "/tmp/exchange-frontend.log" ]; then
        log_success "前端日志: /tmp/exchange-frontend.log"
        echo "  最新 5 行:"
        tail -5 /tmp/exchange-frontend.log | sed 's/^/    /'
    fi
    echo ""
}

# 显示有用的命令
show_help() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}有用的命令${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo "  启动服务:  ./start.sh"
    echo "  停止服务:  ./stop.sh"
    echo "  重启服务:  ./restart.sh"
    echo "  查看状态:  ./status.sh"
    echo "  查看后端日志: tail -f /tmp/exchange-backend.log"
    echo "  查看前端日志: tail -f /tmp/exchange-frontend.log"
    echo ""
}

# 主函数
main() {
    echo ""
    echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║  中心化交易所系统 - 状态检查          ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
    echo ""

    check_backend
    check_frontend
    check_database
    check_logs
    show_help
}

# 执行主函数
main
