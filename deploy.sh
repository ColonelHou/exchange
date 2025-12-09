#!/bin/bash

###############################################################################
# Exchange Platform Deployment Script
# Supports: macOS (ARM/x86), Linux (CentOS/Ubuntu), Windows (WSL)
###############################################################################

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Functions
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Check if Docker is installed
check_docker() {
    print_info "Checking Docker installation..."
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        echo "Visit: https://docs.docker.com/get-docker/"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        echo "Visit: https://docs.docker.com/compose/install/"
        exit 1
    fi

    print_success "Docker is installed"
    docker --version
    docker-compose --version || docker compose version
}

# Check system architecture
check_architecture() {
    print_info "Detecting system architecture..."
    ARCH=$(uname -m)
    OS=$(uname -s)

    print_info "Operating System: $OS"
    print_info "Architecture: $ARCH"

    case "$ARCH" in
        x86_64|amd64)
            print_success "x86_64 architecture detected"
            ;;
        arm64|aarch64)
            print_success "ARM64 architecture detected"
            ;;
        *)
            print_warning "Unknown architecture: $ARCH. Proceeding anyway..."
            ;;
    esac
}

# Create necessary directories
create_directories() {
    print_info "Creating necessary directories..."
    mkdir -p "$SCRIPT_DIR/init-db"
    mkdir -p "$SCRIPT_DIR/logs"
    print_success "Directories created"
}

# Build images for specific platform
build_images() {
    local PLATFORM=${1:-"linux/amd64,linux/arm64"}

    print_info "Building Docker images for platform: $PLATFORM..."

    cd "$SCRIPT_DIR"

    # Build with buildx for multi-platform support
    if docker buildx version &> /dev/null; then
        print_info "Using Docker Buildx for multi-platform build..."

        # Create builder if not exists
        if ! docker buildx ls | grep -q exchange-builder; then
            docker buildx create --name exchange-builder --use
        else
            docker buildx use exchange-builder
        fi

        # Build images
        docker buildx build --platform "$PLATFORM" -t exchange-backend:latest ./exchange-backend --load
        docker buildx build --platform "$PLATFORM" -t exchange-frontend:latest ./exchange-frontend --load
    else
        print_warning "Docker Buildx not available. Building for current platform only..."
        docker build -t exchange-backend:latest ./exchange-backend
        docker build -t exchange-frontend:latest ./exchange-frontend
    fi

    print_success "Docker images built successfully"
}

# Start services
start_services() {
    print_info "Starting services with Docker Compose..."

    cd "$SCRIPT_DIR"

    # Use docker-compose or docker compose based on availability
    if command -v docker-compose &> /dev/null; then
        docker-compose up -d
    else
        docker compose up -d
    fi

    print_success "Services started successfully"
}

# Stop services
stop_services() {
    print_info "Stopping services..."

    cd "$SCRIPT_DIR"

    if command -v docker-compose &> /dev/null; then
        docker-compose down
    else
        docker compose down
    fi

    print_success "Services stopped successfully"
}

# Show logs
show_logs() {
    local SERVICE=$1

    cd "$SCRIPT_DIR"

    if [ -z "$SERVICE" ]; then
        if command -v docker-compose &> /dev/null; then
            docker-compose logs -f
        else
            docker compose logs -f
        fi
    else
        if command -v docker-compose &> /dev/null; then
            docker-compose logs -f "$SERVICE"
        else
            docker compose logs -f "$SERVICE"
        fi
    fi
}

# Check service status
check_status() {
    print_info "Checking service status..."

    cd "$SCRIPT_DIR"

    if command -v docker-compose &> /dev/null; then
        docker-compose ps
    else
        docker compose ps
    fi
}

# Clean up
cleanup() {
    print_warning "This will remove all containers, images, and volumes. Continue? (y/N)"
    read -r CONFIRM

    if [[ "$CONFIRM" =~ ^[Yy]$ ]]; then
        print_info "Cleaning up..."

        cd "$SCRIPT_DIR"

        if command -v docker-compose &> /dev/null; then
            docker-compose down -v --rmi all
        else
            docker compose down -v --rmi all
        fi

        print_success "Cleanup completed"
    else
        print_info "Cleanup cancelled"
    fi
}

# Main menu
show_menu() {
    echo ""
    echo "========================================="
    echo "  Exchange Platform Deployment Script  "
    echo "========================================="
    echo "1. Deploy (Build and Start)"
    echo "2. Start Services"
    echo "3. Stop Services"
    echo "4. Restart Services"
    echo "5. Show Logs"
    echo "6. Check Status"
    echo "7. Build Images Only"
    echo "8. Cleanup"
    echo "9. Exit"
    echo "========================================="
    echo -n "Please select an option [1-9]: "
}

# Main script
main() {
    print_info "Exchange Platform Deployment Script"
    echo ""

    check_docker
    check_architecture
    create_directories

    if [ $# -eq 0 ]; then
        # Interactive mode
        while true; do
            show_menu
            read -r OPTION

            case $OPTION in
                1)
                    build_images
                    start_services
                    print_success "Deployment completed!"
                    print_info "Frontend: http://localhost"
                    print_info "Backend API: http://localhost:8080"
                    ;;
                2)
                    start_services
                    ;;
                3)
                    stop_services
                    ;;
                4)
                    stop_services
                    start_services
                    ;;
                5)
                    echo -n "Enter service name (or press Enter for all): "
                    read -r SERVICE
                    show_logs "$SERVICE"
                    ;;
                6)
                    check_status
                    ;;
                7)
                    echo -n "Enter platform (default: linux/amd64,linux/arm64): "
                    read -r PLATFORM
                    PLATFORM=${PLATFORM:-"linux/amd64,linux/arm64"}
                    build_images "$PLATFORM"
                    ;;
                8)
                    cleanup
                    ;;
                9)
                    print_info "Exiting..."
                    exit 0
                    ;;
                *)
                    print_error "Invalid option. Please try again."
                    ;;
            esac
        done
    else
        # Command line mode
        case $1 in
            deploy)
                build_images
                start_services
                print_success "Deployment completed!"
                ;;
            start)
                start_services
                ;;
            stop)
                stop_services
                ;;
            restart)
                stop_services
                start_services
                ;;
            logs)
                show_logs "${2:-}"
                ;;
            status)
                check_status
                ;;
            build)
                build_images "${2:-linux/amd64,linux/arm64}"
                ;;
            cleanup)
                cleanup
                ;;
            *)
                echo "Usage: $0 {deploy|start|stop|restart|logs|status|build|cleanup}"
                exit 1
                ;;
        esac
    fi
}

# Run main function
main "$@"
