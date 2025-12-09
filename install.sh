#!/bin/bash

###############################################################################
# Exchange Platform - Native Installation Script
# Supports: macOS, Ubuntu/Debian, CentOS/RHEL
###############################################################################

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Log file
LOG_FILE="$SCRIPT_DIR/install.log"

# Functions
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1" | tee -a "$LOG_FILE"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1" | tee -a "$LOG_FILE"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a "$LOG_FILE"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1" | tee -a "$LOG_FILE"
}

# Detect OS
detect_os() {
    print_info "Detecting operating system..."

    if [[ "$OSTYPE" == "darwin"* ]]; then
        OS="macos"
        print_success "macOS detected"
    elif [[ -f /etc/os-release ]]; then
        . /etc/os-release
        case "$ID" in
            ubuntu|debian)
                OS="debian"
                print_success "$PRETTY_NAME detected"
                ;;
            centos|rhel|fedora)
                OS="redhat"
                print_success "$PRETTY_NAME detected"
                ;;
            *)
                OS="linux"
                print_warning "Unknown Linux distribution: $ID"
                ;;
        esac
    else
        print_error "Unsupported operating system"
        exit 1
    fi
}

# Check if running as root (needed for some installations)
check_root() {
    if [[ $EUID -eq 0 ]]; then
        print_warning "Running as root"
        IS_ROOT=true
    else
        IS_ROOT=false
        print_info "Running as non-root user"
    fi
}

# Install Java 17
install_java() {
    print_info "Checking Java installation..."

    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
        if [[ "$JAVA_VERSION" -ge 17 ]]; then
            print_success "Java $JAVA_VERSION is already installed"
            return 0
        else
            print_warning "Java $JAVA_VERSION found, but version 17+ is required"
        fi
    fi

    print_info "Installing Java 17..."

    case "$OS" in
        macos)
            if ! command -v brew &> /dev/null; then
                print_error "Homebrew is not installed. Please install it first:"
                echo "  /bin/bash -c \"\$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)\""
                exit 1
            fi
            brew install openjdk@17
            ;;
        debian)
            sudo apt-get update
            sudo apt-get install -y openjdk-17-jdk
            ;;
        redhat)
            sudo yum install -y java-17-openjdk java-17-openjdk-devel
            ;;
    esac

    print_success "Java 17 installed successfully"
}

# Install Maven
install_maven() {
    print_info "Checking Maven installation..."

    if command -v mvn &> /dev/null; then
        print_success "Maven is already installed: $(mvn -version | head -1)"
        return 0
    fi

    print_info "Installing Maven..."

    case "$OS" in
        macos)
            brew install maven
            ;;
        debian)
            sudo apt-get install -y maven
            ;;
        redhat)
            sudo yum install -y maven
            ;;
    esac

    print_success "Maven installed successfully"
}

# Install Node.js and npm
install_nodejs() {
    print_info "Checking Node.js installation..."

    if command -v node &> /dev/null; then
        NODE_VERSION=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
        if [[ "$NODE_VERSION" -ge 18 ]]; then
            print_success "Node.js v$(node -v) is already installed"
            return 0
        else
            print_warning "Node.js v$(node -v) found, but v18+ is recommended"
        fi
    fi

    print_info "Installing Node.js 18..."

    case "$OS" in
        macos)
            brew install node@18
            ;;
        debian)
            curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
            sudo apt-get install -y nodejs
            ;;
        redhat)
            curl -fsSL https://rpm.nodesource.com/setup_18.x | sudo bash -
            sudo yum install -y nodejs
            ;;
    esac

    print_success "Node.js installed successfully"
}

# Install MySQL
install_mysql() {
    print_info "Checking MySQL installation..."

    if command -v mysql &> /dev/null; then
        print_success "MySQL is already installed"
        print_warning "Please ensure MySQL is configured with:"
        echo "  - Database: exchange"
        echo "  - User: exchange_user"
        echo "  - Password: exchange_pass"
        return 0
    fi

    print_info "Installing MySQL..."

    case "$OS" in
        macos)
            brew install mysql
            brew services start mysql
            ;;
        debian)
            sudo apt-get install -y mysql-server
            sudo systemctl start mysql
            sudo systemctl enable mysql
            ;;
        redhat)
            sudo yum install -y mysql-server
            sudo systemctl start mysqld
            sudo systemctl enable mysqld
            ;;
    esac

    print_success "MySQL installed successfully"
    print_warning "Please configure MySQL manually:"
    echo "  1. Run: mysql_secure_installation"
    echo "  2. Create database: CREATE DATABASE exchange;"
    echo "  3. Create user: CREATE USER 'exchange_user'@'localhost' IDENTIFIED BY 'exchange_pass';"
    echo "  4. Grant privileges: GRANT ALL PRIVILEGES ON exchange.* TO 'exchange_user'@'localhost';"
}

# Install Nginx (optional, for production)
install_nginx() {
    if [[ "$1" != "--with-nginx" ]]; then
        return 0
    fi

    print_info "Checking Nginx installation..."

    if command -v nginx &> /dev/null; then
        print_success "Nginx is already installed"
        return 0
    fi

    print_info "Installing Nginx..."

    case "$OS" in
        macos)
            brew install nginx
            ;;
        debian)
            sudo apt-get install -y nginx
            sudo systemctl start nginx
            sudo systemctl enable nginx
            ;;
        redhat)
            sudo yum install -y nginx
            sudo systemctl start nginx
            sudo systemctl enable nginx
            ;;
    esac

    print_success "Nginx installed successfully"
}

# Build backend
build_backend() {
    print_info "Building backend application..."

    cd "$SCRIPT_DIR/exchange-backend"

    if [[ ! -f pom.xml ]]; then
        print_error "Backend pom.xml not found!"
        exit 1
    fi

    mvn clean package -DskipTests

    print_success "Backend built successfully"
}

# Build frontend
build_frontend() {
    print_info "Building frontend application..."

    cd "$SCRIPT_DIR/exchange-frontend"

    if [[ ! -f package.json ]]; then
        print_error "Frontend package.json not found!"
        exit 1
    fi

    npm install
    npm run build

    print_success "Frontend built successfully"
}

# Create systemd service files (Linux only)
create_systemd_services() {
    if [[ "$OS" == "macos" ]]; then
        print_info "Skipping systemd service creation (macOS uses launchd)"
        return 0
    fi

    print_info "Creating systemd service files..."

    # Backend service
    sudo tee /etc/systemd/system/exchange-backend.service > /dev/null <<EOF
[Unit]
Description=Exchange Platform Backend
After=mysql.service
Wants=mysql.service

[Service]
Type=simple
User=$USER
WorkingDirectory=$SCRIPT_DIR/exchange-backend
ExecStart=/usr/bin/java -jar $SCRIPT_DIR/exchange-backend/target/exchange-*.jar
Restart=always
RestartSec=10

Environment="SPRING_PROFILES_ACTIVE=prod"
Environment="SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/exchange?useSSL=false&serverTimezone=Asia/Shanghai"
Environment="SPRING_DATASOURCE_USERNAME=exchange_user"
Environment="SPRING_DATASOURCE_PASSWORD=exchange_pass"

[Install]
WantedBy=multi-user.target
EOF

    print_success "Systemd service files created"
    print_info "To enable services on boot:"
    echo "  sudo systemctl enable exchange-backend"
}

# Main installation
main() {
    print_info "Exchange Platform Native Installation"
    echo "Log file: $LOG_FILE"
    echo ""

    detect_os
    check_root

    echo ""
    print_info "This script will install the following:"
    echo "  - Java 17"
    echo "  - Maven"
    echo "  - Node.js 18"
    echo "  - MySQL 8.0"
    if [[ "$1" == "--with-nginx" ]]; then
        echo "  - Nginx"
    fi
    echo ""

    read -p "Do you want to continue? (y/N) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_info "Installation cancelled"
        exit 0
    fi

    # Install dependencies
    install_java
    install_maven
    install_nodejs
    install_mysql
    install_nginx "$1"

    echo ""
    print_info "Building applications..."
    build_backend
    build_frontend

    if [[ "$OS" != "macos" ]]; then
        echo ""
        read -p "Do you want to create systemd service files? (y/N) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            create_systemd_services
        fi
    fi

    echo ""
    print_success "Installation completed successfully!"
    echo ""
    print_info "Next steps:"
    echo "  1. Configure MySQL database (if not already done)"
    echo "  2. Run: ./start.sh to start all services"
    echo "  3. Access frontend at: http://localhost:5173 (dev) or http://localhost (production)"
    echo "  4. Access backend at: http://localhost:8080"
    echo ""
    print_info "For production deployment with Nginx, run:"
    echo "  ./install.sh --with-nginx"
}

# Run main function
main "$@"
