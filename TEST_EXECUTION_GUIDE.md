# 测试执行指南

## 快速开始

### 后端测试执行

#### 1. 单元测试

运行所有单元测试：

```bash
# Maven
cd exchange-backend
mvn test

# 或运行特定测试类
mvn test -Dtest=LeverageServiceTest
mvn test -Dtest=RiskManagementServiceTest
mvn test -Dtest=WalletServiceTest
mvn test -Dtest=LeverageControllerTest
```

#### 2. 查看测试报告

```bash
# Maven 生成的报告位置
open target/surefire-reports/index.html

# 或使用 Maven 站点生成报告
mvn surefire-report:report
mvn site
open target/site/index.html
```

#### 3. 代码覆盖率

使用 JaCoCo 进行代码覆盖率分析：

```bash
# 添加 JaCoCo 插件到 pom.xml
mvn clean test jacoco:report
open target/site/jacoco/index.html
```

### 前端测试执行

#### 1. 单元测试

```bash
# 进入前端目录
cd exchange-frontend

# 安装依赖
npm install

# 运行测试
npm run test

# 监听模式
npm run test:watch

# 生成覆盖率报告
npm run test:coverage
```

#### 2. 查看测试结果

```bash
# Vitest 会在终端显示详细结果
# 覆盖率报告位置
open coverage/index.html
```

---

## 详细测试场景

### 场景 1: 杠杆交易完整流程

#### 步骤 1: 启动服务

```bash
# 启动 MySQL 数据库
mysql -u root -p exchange < src/main/resources/db/init.sql

# 启动 Spring Boot 应用
cd exchange-backend
mvn spring-boot:run

# 启动前端开发服务器
cd exchange-frontend
npm run dev
```

#### 步骤 2: 创建测试用户（使用 API）

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123!",
    "nickname": "TestUser"
  }'
```

#### 步骤 3: 登录获取 Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123!"
  }'

# 保存返回的 token
TOKEN="your_token_here"
```

#### 步骤 4: 充值测试余额

```bash
curl -X POST http://localhost:8080/api/wallet/deposit \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "currency": "USDT",
    "amount": "10000"
  }'
```

#### 步骤 5: 开仓杠杆头寸

```bash
curl -X POST http://localhost:8080/api/leverage/positions/open \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "trading_pair_id": 1,
    "leverage": 5,
    "side": "LONG",
    "margin": 100,
    "order_type": "MARKET"
  }'

# 保存返回的 position_id
POSITION_ID="1"
```

#### 步骤 6: 查询风险信息

```bash
curl http://localhost:8080/api/leverage/risk/summary \
  -H "Authorization: Bearer $TOKEN"

# 应该看到：
# {
#   "riskScore": 25,
#   "totalPositions": 1,
#   "criticalPositions": 0,
#   "marginUtilization": 0.4,
#   "isOverLeveraged": false
# }
```

#### 步骤 7: 查询开仓头寸

```bash
curl http://localhost:8080/api/leverage/positions/open \
  -H "Authorization: Bearer $TOKEN"

# 应该返回包含刚创建头寸的列表
```

#### 步骤 8: 平仓头寸

```bash
curl -X POST http://localhost:8080/api/leverage/positions/close \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "position_id": '$POSITION_ID',
    "amount": 1.00000000,
    "type": "MARKET"
  }'

# 应该返回已平仓的头寸信息
```

---

### 场景 2: 现货交易流程

#### 步骤 1-4: 同上（创建用户、登录、充值）

#### 步骤 5: 创建限价买单

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "trading_pair_id": 1,
    "order_type": "LIMIT",
    "side": "BUY",
    "price": 41000,
    "amount": 0.1
  }'
```

#### 步骤 6: 查询订单

```bash
curl http://localhost:8080/api/orders \
  -H "Authorization: Bearer $TOKEN"
```

#### 步骤 7: 取消订单

```bash
curl -X DELETE http://localhost:8080/api/orders/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

### 场景 3: 自动化测试套件

#### Maven 完整测试

```bash
cd exchange-backend

# 运行所有测试
mvn clean test

# 输出应该显示：
# -------------------------------------------------------
#  T E S T S
# -------------------------------------------------------
# Running com.exchange.service.LeverageServiceTest
# Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
#
# Running com.exchange.service.RiskManagementServiceTest
# Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
#
# Running com.exchange.service.WalletServiceTest
# Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
#
# Running com.exchange.controller.LeverageControllerTest
# Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
#
# Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
```

#### Vue 组件测试

```bash
cd exchange-frontend

# 运行所有前端测试
npm run test

# 输出应该显示：
# ✓ src/components/__tests__/LeverageTrade.spec.ts (11 tests)
#
# Test Files  1 passed (1)
#      Tests  11 passed (11)
```

---

## CI/CD 集成

### GitHub Actions 工作流

创建文件 `.github/workflows/test.yml`：

```yaml
name: Run Tests

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main, develop]

jobs:
  backend-tests:
    runs-on: ubuntu-latest

    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: password
          MYSQL_DATABASE: exchange
        options: >-
          --health-cmd="mysqladmin ping"
          --health-interval=10s
          --health-timeout=5s
          --health-retries=3
        ports:
          - 3306:3306

    steps:
      - uses: actions/checkout@v3

      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Run backend tests
        working-directory: ./exchange-backend
        run: mvn clean test

      - name: Generate code coverage report
        working-directory: ./exchange-backend
        run: mvn clean test jacoco:report

      - name: Upload coverage to Codecov
        uses: codecov/codecov-action@v3
        with:
          files: ./exchange-backend/target/site/jacoco/jacoco.xml

  frontend-tests:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v3

      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'

      - name: Install dependencies
        working-directory: ./exchange-frontend
        run: npm ci

      - name: Run frontend tests
        working-directory: ./exchange-frontend
        run: npm run test

      - name: Generate coverage report
        working-directory: ./exchange-frontend
        run: npm run test:coverage

      - name: Upload coverage to Codecov
        uses: codecov/codecov-action@v3
        with:
          files: ./exchange-frontend/coverage/coverage-final.json
```

---

## 故障排查

### 常见问题

#### 1. 数据库连接错误

```bash
# 检查 MySQL 是否运行
mysql -u root -p -e "SELECT VERSION();"

# 初始化数据库
mysql -u root -p exchange < src/main/resources/db/init.sql
```

#### 2. 端口占用

```bash
# 更改应用端口
export SERVER_PORT=8081
mvn spring-boot:run

# 或在 application.yml 中修改
server:
  port: 8081
```

#### 3. 测试超时

```bash
# 增加测试超时时间
mvn test -Dtest.timeout=60000

# 或在 pom.xml 中配置
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <configuration>
    <forkedProcessTimeoutInSeconds>600</forkedProcessTimeoutInSeconds>
  </configuration>
</plugin>
```

#### 4. 前端依赖问题

```bash
# 清除 node_modules 和缓存
rm -rf node_modules package-lock.json
npm cache clean --force
npm install
```

---

## 性能测试

### JMeter 负载测试

1. **安装 JMeter**

```bash
brew install jmeter  # macOS
# 或从 https://jmeter.apache.org/ 下载
```

2. **创建测试计划**

```
- Thread Group
  - Ramp-up period: 10 seconds
  - Number of threads: 100

- HTTP Request Sampler
  - Method: POST
  - Path: /api/leverage/positions/open
  - Headers:
    - Authorization: Bearer ${TOKEN}
    - Content-Type: application/json
  - Body Data: {...}

- Summary Report Listener
```

3. **运行测试**

```bash
jmeter -n -t test_plan.jmx -l results.jtl -j jmeter.log
```

---

## 测试报告生成

### 生成 HTML 报告

```bash
# 后端 Maven 报告
mvn surefire-report:report site
# 查看: target/site/surefire-report.html

# 前端 Vitest 报告
npm run test:coverage
# 查看: coverage/index.html
```

### 生成 PDF 报告

```bash
# 使用 pandoc 转换
pandoc TEST_REPORT.md -o TEST_REPORT.pdf
```

---

## 最佳实践

1. ✅ **定期运行测试**: 每次提交前运行全部测试
2. ✅ **维护测试代码**: 与生产代码同样对待测试代码
3. ✅ **增加覆盖率**: 目标 >80% 代码覆盖率
4. ✅ **自动化**: 使用 CI/CD 自动化测试流程
5. ✅ **文档化**: 记录测试用例和预期结果

---

**最后更新**: 2025-12-03
**版本**: 1.0

