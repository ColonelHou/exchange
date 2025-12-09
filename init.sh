#!/bin/bash

# ========================================
# 中心化交易所系统 - 初始化脚本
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

# 检查依赖
check_dependencies() {
    log_info "检查系统依赖..."

    local missing_deps=()

    if ! command -v java &> /dev/null; then
        missing_deps+=("Java 21+")
    else
        java_version=$(java -version 2>&1 | head -1)
        log_success "✓ Java 已安装: $java_version"
    fi

    if ! command -v mvn &> /dev/null; then
        missing_deps+=("Maven")
    else
        log_success "✓ Maven 已安装"
    fi

    if ! command -v npm &> /dev/null; then
        missing_deps+=("Node.js/npm")
    else
        node_version=$(node --version)
        npm_version=$(npm --version)
        log_success "✓ Node.js 已安装: $node_version (npm $npm_version)"
    fi

    if ! command -v mysql &> /dev/null; then
        log_warning "⚠ MySQL 客户端未安装（可选）"
    else
        log_success "✓ MySQL 客户端已安装"
    fi

    if [ ${#missing_deps[@]} -gt 0 ]; then
        echo ""
        log_error "缺少必需的依赖:"
        for dep in "${missing_deps[@]}"; do
            echo "  - $dep"
        done
        echo ""
        exit 1
    fi
}

# 初始化数据库
init_database() {
    log_info "初始化数据库..."

    # 检查 MySQL 是否运行
    if ! command -v mysql &> /dev/null; then
        log_warning "MySQL 客户端未安装，跳过数据库初始化"
        log_info "请手动执行: mysql -h localhost -u root -ppassword < exchange-backend/src/main/resources/db/init.sql"
        return
    fi

    # 尝试连接 MySQL
    if ! mysql -h localhost -u root -ppassword -e "SELECT 1" &> /dev/null; then
        log_warning "无法连接到 MySQL，跳过数据库初始化"
        log_info "请确保 MySQL 正在运行，然后手动执行:"
        log_info "  mysql -h localhost -u root -ppassword < $BACKEND_DIR/src/main/resources/db/init.sql"
        return
    fi

    # 执行初始化脚本
    if [ -f "$BACKEND_DIR/src/main/resources/db/init.sql" ]; then
        log_info "执行数据库初始化脚本..."
        mysql -h localhost -u root -ppassword < "$BACKEND_DIR/src/main/resources/db/init.sql"
        log_success "数据库初始化完成"
    else
        log_warning "数据库初始化脚本不存在: $BACKEND_DIR/src/main/resources/db/init.sql"
    fi
}

# 构建后端
build_backend() {
    log_info "编译后端项目..."

    cd "$BACKEND_DIR"

    if [ ! -f "pom.xml" ]; then
        log_error "pom.xml 文件不存在"
        exit 1
    fi

    log_info "下载 Maven 依赖（首次可能需要较长时间）..."
    mvn clean install -DskipTests -q

    log_success "后端项目编译完成"
}

# 初始化前端
init_frontend() {
    log_info "初始化前端项目..."

    cd "$FRONTEND_DIR"

    if [ ! -f "package.json" ]; then
        log_error "package.json 文件不存在"
        exit 1
    fi

    log_info "安装前端依赖（首次可能需要较长时间）..."
    npm install

    log_success "前端项目初始化完成"
}

# 创建脚本权限
make_scripts_executable() {
    log_info "设置脚本执行权限..."

    chmod +x "$PROJECT_DIR/start.sh"
    chmod +x "$PROJECT_DIR/stop.sh"
    chmod +x "$PROJECT_DIR/restart.sh"
    chmod +x "$PROJECT_DIR/status.sh"
    chmod +x "$PROJECT_DIR/init.sh"

    log_success "脚本权限已设置"
}

# 显示初始化总结
show_summary() {
    echo ""
    echo -e "${GREEN}╔════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║  初始化完成！                          ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════╝${NC}"
    echo ""

    echo -e "${BLUE}项目信息:${NC}"
    echo "  项目目录: $PROJECT_DIR"
    echo "  后端目录: $BACKEND_DIR"
    echo "  前端目录: $FRONTEND_DIR"
    echo ""

    echo -e "${BLUE}快速开始:${NC}"
    echo "  1. 启动服务: ./start.sh"
    echo "  2. 访问应用: http://localhost:5173"
    echo "  3. 查看状态: ./status.sh"
    echo ""

    echo -e "${BLUE}其他命令:${NC}"
    echo "  停止服务: ./stop.sh"
    echo "  重启服务: ./restart.sh"
    echo ""

    echo -e "${BLUE}数据库配置:${NC}"
    echo "  地址: localhost:3306"
    echo "  用户: root"
    echo "  密码: password"
    echo "  数据库: exchange"
    echo ""

    echo -e "${BLUE}默认测试账户:${NC}"
    echo "  可在初始化后自行注册新账户"
    echo ""

    echo -e "${YELLOW}提示:${NC}"
    echo "  - 确保 MySQL 服务正在运行"
    echo "  - 首次运行 ./start.sh 可能需要一些时间"
    echo "  - 查看日志: tail -f /tmp/exchange-backend.log"
    echo ""
}

# 主函数
main() {
    echo ""
    echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║  中心化交易所系统 - 初始化            ║${NC}"
    echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
    echo ""

    check_dependencies
    echo ""

    init_database
    echo ""

    build_backend
    echo ""

    init_frontend
    echo ""

    make_scripts_executable
    echo ""

    show_summary
}

# 执行主函数
main
