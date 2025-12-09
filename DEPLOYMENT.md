# Exchange Platform - Deployment Guide

## 📋 Table of Contents

- [Overview](#overview)
- [Supported Platforms](#supported-platforms)
- [Deployment Methods](#deployment-methods)
  - [Docker Deployment (Recommended)](#docker-deployment-recommended)
  - [Native Installation](#native-installation)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Detailed Deployment](#detailed-deployment)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Production Deployment](#production-deployment)

## 🔍 Overview

This deployment guide covers how to deploy the Exchange Platform on multiple platforms using either Docker or native installation. The platform consists of:

- **Frontend**: Vue.js 3 application with Nginx
- **Backend**: Spring Boot application
- **Database**: MySQL 8.0

## 🖥️ Supported Platforms

- **macOS**
  - ARM64 (M1/M2/M3 chips)
  - x86_64 (Intel chips)
- **Linux**
  - Ubuntu 18.04+ (x86_64, ARM64)
  - CentOS 7+ (x86_64, ARM64)
  - Debian 10+ (x86_64, ARM64)
- **Windows**
  - Windows 10/11 with WSL2
  - Windows Server 2019+

## 🚢 Deployment Methods

### Docker Deployment (Recommended)

Docker deployment is the recommended method for production environments. It provides:
- Consistent environment across all platforms
- Easy scaling and orchestration
- Isolated services with health checks
- Simplified dependency management

### Native Installation

Native installation is suitable for development environments or when Docker is not available. It provides:
- Direct access to services without containerization
- Easier debugging and development workflow
- Lower resource overhead
- Full control over service configuration

## 📦 Prerequisites

### For Docker Deployment

### Required Software

1. **Docker** (20.10.0 or later)
   - Download: https://docs.docker.com/get-docker/
   - Verify: `docker --version`

2. **Docker Compose** (2.0.0 or later)
   - Included with Docker Desktop
   - Verify: `docker-compose --version` or `docker compose version`

### System Requirements

**Minimum:**
- 2 CPU cores
- 4 GB RAM
- 20 GB free disk space

**Recommended:**
- 4+ CPU cores
- 8+ GB RAM
- 50+ GB free disk space

### For Native Installation

**Required Software:**

1. **Java 17+**
   - macOS: `brew install openjdk@17`
   - Ubuntu/Debian: `sudo apt-get install openjdk-17-jdk`
   - CentOS/RHEL: `sudo yum install java-17-openjdk`

2. **Maven 3.8+**
   - macOS: `brew install maven`
   - Ubuntu/Debian: `sudo apt-get install maven`
   - CentOS/RHEL: `sudo yum install maven`

3. **Node.js 18+**
   - macOS: `brew install node@18`
   - Ubuntu/Debian: Use NodeSource repository
   - CentOS/RHEL: Use NodeSource repository

4. **MySQL 8.0+**
   - macOS: `brew install mysql`
   - Ubuntu/Debian: `sudo apt-get install mysql-server`
   - CentOS/RHEL: `sudo yum install mysql-server`

5. **Nginx (Optional for production)**
   - macOS: `brew install nginx`
   - Ubuntu/Debian: `sudo apt-get install nginx`
   - CentOS/RHEL: `sudo yum install nginx`

## 🚀 Quick Start

### Docker Deployment

### 1. Clone or Navigate to Project Directory

```bash
cd /Users/data  # Replace with your project path
```

### 2. Run Deployment Script (Interactive Mode)

```bash
./deploy.sh
```

This will show an interactive menu where you can select options:

```
=========================================
  Exchange Platform Deployment Script
=========================================
1. Deploy (Build and Start)
2. Start Services
3. Stop Services
4. Restart Services
5. Show Logs
6. Check Status
7. Build Images Only
8. Cleanup
9. Exit
=========================================
```

### 3. Or Use Command Line Mode

```bash
# Deploy everything (build + start)
./deploy.sh deploy

# Start services
./deploy.sh start

# Stop services
./deploy.sh stop

# Restart services
./deploy.sh restart

# View logs
./deploy.sh logs

# View logs for specific service
./deploy.sh logs backend

# Check status
./deploy.sh status

# Build images only
./deploy.sh build

# Cleanup (remove everything)
./deploy.sh cleanup
```

### 4. Access the Application

After deployment:

- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080
- **MySQL**: localhost:3306

### Native Installation

#### 1. Run Installation Script

The installation script will automatically detect your OS and install all required dependencies:

```bash
cd /Users/data  # Replace with your project path
chmod +x install.sh
./install.sh
```

This will install:
- Java 17
- Maven
- Node.js 18
- MySQL 8.0
- Nginx (optional, use `./install.sh --with-nginx`)

#### 2. Configure MySQL Database

After installation, configure MySQL:

```bash
# Secure MySQL installation
mysql_secure_installation

# Create database and user
mysql -u root -p
```

Then run these SQL commands:

```sql
CREATE DATABASE exchange;
CREATE USER 'exchange_user'@'localhost' IDENTIFIED BY 'exchange_pass';
GRANT ALL PRIVILEGES ON exchange.* TO 'exchange_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

#### 3. Start Services

```bash
# Start all services (development mode)
./start.sh

# Or for production mode
./start.sh prod
```

This will:
1. Start MySQL (if not running)
2. Start backend (http://localhost:8080)
3. Start frontend (http://localhost:5173 for dev, http://localhost for prod)

#### 4. Stop Services

```bash
./stop.sh
```

#### 5. View Logs

```bash
# Backend logs
tail -f /tmp/exchange-backend.log

# Frontend logs
tail -f /tmp/exchange-frontend.log
```

## 📚 Detailed Deployment

### Docker Deployment

### Step 1: Build Docker Images

The platform uses multi-stage Docker builds for optimization:

```bash
# Build for current platform
./deploy.sh build

# Build for specific platform
./deploy.sh build linux/amd64

# Build for multiple platforms (requires Docker Buildx)
./deploy.sh build linux/amd64,linux/arm64
```

#### Backend (Spring Boot)

The backend Dockerfile:
- Uses multi-stage build (Maven for build, JRE for runtime)
- Optimizes layer caching for dependencies
- Runs as non-root user
- Includes health checks
- Configurable JVM options

#### Frontend (Vue.js + Nginx)

The frontend Dockerfile:
- Uses multi-stage build (Node.js for build, Nginx for runtime)
- Optimizes static assets with compression
- Includes reverse proxy configuration for API
- Runs as non-root user
- Includes health checks

### Step 2: Start Services

```bash
./deploy.sh start
```

This will:
1. Start MySQL database
2. Wait for database to be healthy
3. Start backend application
4. Start frontend application

### Step 3: Verify Deployment

```bash
# Check service status
./deploy.sh status

# View logs
./deploy.sh logs

# View backend logs only
./deploy.sh logs backend

# View frontend logs only
./deploy.sh logs frontend
```

### Native Installation Detailed Steps

#### Step 1: Install Dependencies

You can either use the automated script or install manually:

**Automated Installation:**

```bash
./install.sh
```

**Manual Installation (macOS):**

```bash
# Install Homebrew if not already installed
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Install dependencies
brew install openjdk@17 maven node@18 mysql nginx

# Start MySQL
brew services start mysql
```

**Manual Installation (Ubuntu/Debian):**

```bash
# Update package list
sudo apt-get update

# Install dependencies
sudo apt-get install -y openjdk-17-jdk maven mysql-server nginx

# Install Node.js 18
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs

# Start MySQL
sudo systemctl start mysql
sudo systemctl enable mysql
```

**Manual Installation (CentOS/RHEL):**

```bash
# Install dependencies
sudo yum install -y java-17-openjdk maven mysql-server nginx

# Install Node.js 18
curl -fsSL https://rpm.nodesource.com/setup_18.x | sudo bash -
sudo yum install -y nodejs

# Start MySQL
sudo systemctl start mysqld
sudo systemctl enable mysqld
```

#### Step 2: Configure MySQL

```bash
# Secure MySQL installation
mysql_secure_installation

# Create database
mysql -u root -p <<EOF
CREATE DATABASE IF NOT EXISTS exchange CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'exchange_user'@'localhost' IDENTIFIED BY 'exchange_pass';
GRANT ALL PRIVILEGES ON exchange.* TO 'exchange_user'@'localhost';
FLUSH PRIVILEGES;
EOF
```

#### Step 3: Build Applications

```bash
# Build backend
cd exchange-backend
mvn clean package -DskipTests

# Build frontend
cd ../exchange-frontend
npm install
npm run build
```

#### Step 4: Start Services

**Development Mode:**

```bash
# From project root
./start.sh
```

This will start:
- Backend on http://localhost:8080
- Frontend on http://localhost:5173

**Production Mode:**

```bash
# From project root
./start.sh prod
```

This will start:
- Backend on http://localhost:8080
- Frontend on http://localhost (via Nginx)

#### Step 5: Manage Services

```bash
# Stop all services
./stop.sh

# View service status
ps aux | grep java  # Backend
ps aux | grep node  # Frontend (dev mode)
```

#### Step 6: Configure Systemd (Linux Production)

For Linux production deployments, you can create systemd services:

```bash
# Backend service
sudo tee /etc/systemd/system/exchange-backend.service > /dev/null <<EOF
[Unit]
Description=Exchange Platform Backend
After=mysql.service
Wants=mysql.service

[Service]
Type=simple
User=$USER
WorkingDirectory=$(pwd)/exchange-backend
ExecStart=/usr/bin/java -jar $(pwd)/exchange-backend/target/exchange-*.jar
Restart=always
RestartSec=10

Environment="SPRING_PROFILES_ACTIVE=prod"
Environment="SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/exchange"
Environment="SPRING_DATASOURCE_USERNAME=exchange_user"
Environment="SPRING_DATASOURCE_PASSWORD=exchange_pass"

[Install]
WantedBy=multi-user.target
EOF

# Enable and start service
sudo systemctl daemon-reload
sudo systemctl enable exchange-backend
sudo systemctl start exchange-backend
sudo systemctl status exchange-backend
```

## ⚙️ Configuration

### Environment Variables

Edit `docker-compose.yml` to customize:

#### MySQL Configuration

```yaml
environment:
  MYSQL_ROOT_PASSWORD: password      # Change in production!
  MYSQL_DATABASE: exchange
  MYSQL_USER: exchange_user
  MYSQL_PASSWORD: exchange_pass       # Change in production!
  TZ: Asia/Shanghai
```

#### Backend Configuration

```yaml
environment:
  SPRING_PROFILES_ACTIVE: prod
  SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/exchange?...
  SPRING_DATASOURCE_USERNAME: exchange_user
  SPRING_DATASOURCE_PASSWORD: exchange_pass  # Match MySQL password
  JAVA_OPTS: >-
    -Xms512m
    -Xmx1g
    -XX:+UseG1GC
```

### Port Configuration

Default ports (change in `docker-compose.yml` if needed):

- Frontend: `80:80`
- Backend: `8080:8080`
- MySQL: `3306:3306`

Example to change frontend port:

```yaml
frontend:
  ports:
    - "8888:80"  # Access on port 8888
```

### Volume Persistence

MySQL data is persisted in Docker volume `mysql-data`:

```bash
# Backup database
docker exec exchange-mysql mysqldump -u root -ppassword exchange > backup.sql

# Restore database
cat backup.sql | docker exec -i exchange-mysql mysql -u root -ppassword exchange
```

## 🔧 Troubleshooting

### Docker Deployment Issues

#### 1. Port Already in Use

**Error**: `Bind for 0.0.0.0:80 failed: port is already allocated`

**Solution**:
```bash
# Find process using port
lsof -i :80  # macOS/Linux
netstat -ano | findstr :80  # Windows

# Stop the process or change port in docker-compose.yml
```

#### 2. Docker Build Fails

**Error**: `ERROR [internal] load metadata for...`

**Solution**:
```bash
# Clear Docker build cache
docker builder prune -a

# Try building again
./deploy.sh build
```

#### 3. Backend Can't Connect to Database

**Error**: `Connection refused` or `Unknown host`

**Solution**:
```bash
# Check MySQL is running and healthy
docker-compose ps

# Check MySQL logs
docker-compose logs mysql

# Verify network connectivity
docker exec exchange-backend ping mysql
```

#### 4. Frontend Shows 404

**Error**: Page not found after deployment

**Solution**:
```bash
# Check if frontend container is running
docker ps | grep frontend

# Check Nginx logs
docker-compose logs frontend

# Verify build artifacts
docker exec exchange-frontend ls -la /usr/share/nginx/html
```

### Native Installation Issues

#### 1. MySQL Connection Refused

**Error**: `Connection refused` when backend tries to connect to MySQL

**Solution**:
```bash
# Check if MySQL is running
# macOS
brew services list | grep mysql

# Linux
sudo systemctl status mysql

# Start MySQL if not running
# macOS
brew services start mysql

# Linux
sudo systemctl start mysql

# Verify connection
mysql -u exchange_user -pexchange_pass -e "SELECT 1;"
```

#### 2. Backend Build Fails

**Error**: Maven build fails with dependency errors

**Solution**:
```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Rebuild with fresh dependencies
cd exchange-backend
mvn clean install -U
```

#### 3. Frontend Build Fails

**Error**: npm install or build fails

**Solution**:
```bash
# Clear npm cache
npm cache clean --force

# Remove node_modules and reinstall
cd exchange-frontend
rm -rf node_modules package-lock.json
npm install
```

#### 4. Port 8080 Already in Use

**Error**: Backend fails to start because port 8080 is already in use

**Solution**:
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or change backend port in application.properties
# exchange-backend/src/main/resources/application.properties
# server.port=8081
```

#### 5. Java Version Mismatch

**Error**: `UnsupportedClassVersionError` when running backend

**Solution**:
```bash
# Check Java version
java -version

# Should be 17 or higher
# If not, install correct version
# macOS
brew install openjdk@17

# Ubuntu/Debian
sudo apt-get install openjdk-17-jdk

# Update JAVA_HOME
export JAVA_HOME=$(/usr/libexec/java_home -v 17)  # macOS
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk     # Linux
```

#### 6. Services Don't Stop

**Error**: `./stop.sh` doesn't stop services properly

**Solution**:
```bash
# Manually kill processes
# Backend
pkill -f "java.*exchange"
pkill -f "mvn spring-boot:run"

# Frontend
pkill -f "node.*vite"
pkill -f "npm.*dev"

# Clear PID files
rm -f exchange-backend/.pid exchange-frontend/.pid
```

#### 7. Database Not Created

**Error**: Backend fails with "Unknown database 'exchange'"

**Solution**:
```bash
# Create database manually
mysql -u root -p <<EOF
CREATE DATABASE IF NOT EXISTS exchange CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON exchange.* TO 'exchange_user'@'localhost';
FLUSH PRIVILEGES;
EOF

# Verify database exists
mysql -u root -p -e "SHOW DATABASES LIKE 'exchange';"
```

### Platform-Specific Issues

#### macOS ARM (M1/M2/M3)

If you encounter platform mismatch warnings:

```bash
# Ensure using correct platform
docker buildx build --platform linux/arm64 ...

# Or let Docker handle it automatically (usually works)
```

#### Windows WSL2

If Docker daemon isn't accessible:

```bash
# Start Docker Desktop
# Ensure WSL2 integration is enabled in Docker Desktop settings
```

#### CentOS/RHEL

If SELinux blocks Docker:

```bash
# Temporarily disable
sudo setenforce 0

# Or add SELinux context
sudo chcon -Rt svirt_sandbox_file_t /path/to/project
```

## 🏭 Production Deployment

### Security Checklist

- [ ] Change default MySQL passwords
- [ ] Use HTTPS (add reverse proxy like Nginx or Traefik)
- [ ] Configure firewall rules
- [ ] Enable Docker security scanning
- [ ] Set up log rotation
- [ ] Configure backup strategy

### Using HTTPS

Add an Nginx reverse proxy:

```yaml
services:
  nginx-proxy:
    image: nginx:alpine
    ports:
      - "443:443"
      - "80:80"
    volumes:
      - ./nginx-proxy.conf:/etc/nginx/nginx.conf
      - ./ssl:/etc/nginx/ssl
    depends_on:
      - frontend
```

### Monitoring

Add health checks:

```bash
# Check all services
curl http://localhost/health
curl http://localhost:8080/actuator/health
```

### Backup Strategy

```bash
# Automated backup script
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
docker exec exchange-mysql mysqldump -u root -ppassword exchange | gzip > backup_$DATE.sql.gz
```

### Resource Limits

Add resource limits in `docker-compose.yml`:

```yaml
backend:
  deploy:
    resources:
      limits:
        cpus: '2'
        memory: 2G
      reservations:
        cpus: '1'
        memory: 1G
```

## 📖 Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot in Docker](https://spring.io/guides/gs/spring-boot-docker/)
- [Vue.js Deployment](https://vuejs.org/guide/best-practices/production-deployment.html)

## 🆘 Support

If you encounter issues:

1. Check logs: `./deploy.sh logs`
2. Check service status: `./deploy.sh status`
3. Review this troubleshooting guide
4. Check Docker daemon status: `docker ps`

## 📝 License

Copyright © 2024 Exchange Platform
