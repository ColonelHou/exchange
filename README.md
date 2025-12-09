# 中心化交易所系统 (Centralized Exchange System)

基于 Spring Boot 3.x + Vue 3 + MySQL 的完整中心化交易所系统，参考欧意(OKX)的功能设计。

## 📋 项目状态

### ✅ 已完成模块

#### Phase 1: 项目初始化与数据库设计 (100%)
- [x] Spring Boot 项目结构初始化
- [x] Maven 依赖配置 (pom.xml)
- [x] Spring Boot 应用配置 (application.yml)
- [x] MySQL 数据库初始化脚本（所有表）
- [x] 基础工具类和配置
  - [x] 统一 API 响应格式 (ApiResponse)
  - [x] 全局异常处理 (GlobalExceptionHandler)
  - [x] 系统常量定义 (Constants)
  - [x] JWT Token 工具类 (JwtTokenProvider)
  - [x] 日期时间工具类 (DateTimeUtils)
- [x] Vue 3 项目初始化
  - [x] Vite 配置
  - [x] TypeScript 配置
  - [x] 路由配置 (Vue Router)
  - [x] Pinia 状态管理
  - [x] API 客户端 (Axios)
  - [x] 类型定义文件
  - [x] 主应用组件和页面骨架

#### Phase 2: 用户认证与账户管理 (100%)
- [x] 数据库表设计
  - [x] users（用户表）
  - [x] user_accounts（用户账户表）
  - [x] assets（用户资产表）
  - [x] api_keys（API Key 管理）
  - [x] login_history（登录历史）
- [x] 后端实体类
  - [x] User 实体
  - [x] UserAccount 实体
  - [x] UserAsset 实体
- [x] 后端服务层
  - [x] UserRepository
  - [x] UserService（用户管理业务逻辑）
  - [x] AuthService（认证业务逻辑）
- [x] 后端控制层
  - [x] AuthController（登录、注册、Token 刷新）
  - [x] DTO 类（LoginRequest、RegisterRequest、LoginResponse）
- [x] 前端页面
  - [x] Login 页面（完整实现）

#### Phase 3: 钱包与资产管理 (95%)
- [x] 数据库表设计（已完成）
- [x] 后端实体类
  - [x] Wallet 实体
  - [x] WalletAddress 实体
  - [x] DepositRecord 实体
  - [x] WithdrawalRecord 实体
- [x] 后端 Repository 层
  - [x] WalletRepository
  - [x] DepositRepository
  - [x] WithdrawalRepository
- [x] 后端服务层
  - [x] WalletService（钱包管理、充提逻辑）
- [x] 后端控制层
  - [x] WalletController（REST API）
  - [x] DTO 类（WalletDTO、DepositRequest、WithdrawalRequest）
- [x] 前端页面
  - [x] Wallet 页面（资产总览、充提历史）
  - [x] Deposit 页面（充值功能）
  - [x] Withdraw 页面（提现功能）

#### Phase 4: 现货交易与撮合引擎 (100%)
- [x] 后端实体类
  - [x] TradingPair 实体
  - [x] Order 实体
  - [x] Trade 实体
- [x] 后端 Repository 层
  - [x] TradingPairRepository
  - [x] OrderRepository
  - [x] TradeRepository
- [x] 后端服务层
  - [x] OrderService（订单管理）
  - [x] MatchingEngine（FIFO 撮合引擎）
- [x] 后端控制层
  - [x] OrderController（REST API）
  - [x] DTO 类（CreateOrderRequest、OrderDTO、TradeDTO）
- [x] 前端页面
  - [x] Trade 页面（现货交易）
  - [x] 订单簿显示
  - [x] 下单面板

#### Phase 5: 行情数据与 WebSocket (100%)
- [x] K线数据管理
  - [x] Ticker 实体（实时行情数据）
  - [x] KlineData 实体（K线数据）
  - [x] TickerRepository 和 KlineDataRepository
- [x] MarketService（行情服务）
  - [x] K线生成和更新
  - [x] 24小时统计计算
  - [x] 行情广播推送
- [x] MarketController（REST API）
  - [x] 获取行情数据接口
  - [x] 获取K线数据接口
- [x] WebSocket 实时推送
  - [x] WebSocketConfig 配置
  - [x] MarketWebSocketHandler（WebSocket处理器）
  - [x] 订阅/取消订阅机制
  - [x] 实时行情广播
- [x] 前端页面
  - [x] Market.vue 页面
  - [x] ECharts 蜡烛图表
  - [x] 多周期K线切换 (1m, 5m, 15m, 1h, 4h, 1d)
  - [x] WebSocket 实时订阅

#### Phase 6: 杠杆交易
- [ ] 借贷管理
- [ ] 杠杆头寸管理
- [ ] 风险管理和强制平仓
- [ ] 前端杠杆交易界面

### 📁 项目结构

```
exchange-system/
├── exchange-backend/                 # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/exchange/
│   │       │   ├── ExchangeApplication.java    # 主应用类
│   │       │   ├── common/                     # 通用工具和配置
│   │       │   │   ├── ApiResponse.java
│   │       │   │   ├── ExchangeException.java
│   │       │   │   ├── GlobalExceptionHandler.java
│   │       │   │   ├── Constants.java
│   │       │   │   ├── JwtTokenProvider.java
│   │       │   │   └── DateTimeUtils.java
│   │       │   ├── domain/                     # 实体类
│   │       │   │   ├── User.java
│   │       │   │   ├── UserAccount.java
│   │       │   │   └── UserAsset.java
│   │       │   ├── repository/                 # 数据库仓储
│   │       │   │   └── UserRepository.java
│   │       │   ├── service/                    # 业务服务层
│   │       │   │   ├── UserService.java
│   │       │   │   └── AuthService.java
│   │       │   ├── controller/                 # REST API 控制器
│   │       │   │   └── AuthController.java
│   │       │   └── dto/                        # 数据传输对象
│   │       │       ├── LoginRequest.java
│   │       │       ├── RegisterRequest.java
│   │       │       └── LoginResponse.java
│   │       └── resources/
│   │           ├── application.yml             # 应用配置
│   │           └── db/
│   │               └── init.sql                # 数据库初始化脚本
│   └── pom.xml                                 # Maven 配置
│
└── exchange-frontend/                # 前端项目
    ├── src/
    │   ├── main.ts                            # 应用入口
    │   ├── App.vue                            # 主应用组件
    │   ├── router/
    │   │   └── index.ts                       # 路由配置
    │   ├── stores/
    │   │   └── auth.ts                        # 认证状态管理
    │   ├── api/
    │   │   └── http.ts                        # API 客户端
    │   ├── types/
    │   │   └── index.ts                       # TypeScript 类型定义
    │   └── views/                             # 页面组件
    │       ├── Home.vue
    │       ├── Login.vue
    │       └── ... (其他页面)
    ├── index.html
    ├── vite.config.ts
    ├── tsconfig.json
    └── package.json
```

## 🚀 快速开始

### 后端启动

#### 1. 数据库准备
```bash
# 创建数据库
cd exchange-backend
mysql -h localhost -uroot -ppassword < src/main/resources/db/init.sql
```

#### 2. 构建和运行
```bash
# 构建
mvn clean package

# 运行
mvn spring-boot:run

# 或者使用 IDE 直接运行 ExchangeApplication.java
```

后端将在 `http://localhost:8080` 启动，API 端点为 `http://localhost:8080/api`

### 前端启动

#### 1. 安装依赖
```bash
cd exchange-frontend
npm install
```

#### 2. 开发模式
```bash
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

#### 3. 生产构建
```bash
npm run build
```

## 🔑 核心功能

### 已实现
- ✅ 用户注册和登录
- ✅ JWT Token 认证
- ✅ 用户账户管理
- ✅ API 响应标准化
- ✅ 异常处理

### 待实现
- 钱包管理（充提）
- 现货交易（订单、撮合）
- 行情数据（K线、Ticker）
- 杠杆交易（借贷、头寸管理）
- 用户身份验证（KYC）
- 安全设置（2FA、API Key）

## 🛠️ 技术栈

### 后端
- Java 21
- Spring Boot 3.3
- Spring Security
- Spring Data JPA
- MySQL 8.0
- Redis
- JWT (jjwt)
- Maven

### 前端
- Vue 3
- Vite
- TypeScript
- Pinia
- Axios
- Element Plus
- ECharts
- Sass

## 📝 API 文档

### 认证 API

#### 登录
```
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Response (200):
{
  "code": 200,
  "message": "Login successful",
  "data": {
    "user": { ... },
    "access_token": "...",
    "refresh_token": "...",
    "expires_in": 86400000
  }
}
```

#### 注册
```
POST /api/auth/register
Content-Type: application/json

{
  "email": "newuser@example.com",
  "password": "password123",
  "confirm_password": "password123",
  "nickname": "User Nick"
}

Response (201):
{
  "code": 200,
  "message": "Registration successful",
  "data": { ... }
}
```

#### 刷新 Token
```
POST /api/auth/refresh
Content-Type: application/json

{
  "refresh_token": "..."
}
```

## 🔒 安全说明

- 密码使用 BCrypt 加密存储
- JWT Token 用于认证（默认 24 小时过期）
- 敏感操作需要刷新 Token
- CORS 已配置用于开发环境
- 建议生产环境启用 HTTPS

## 📋 下一步计划

1. **Phase 3**: 实现钱包和资产管理模块
2. **Phase 4**: 实现现货交易和撮合引擎
3. **Phase 5**: 实现行情数据和 WebSocket 推送
4. **Phase 6**: 实现杠杆交易模块
5. **优化**: 性能优化、测试覆盖、部署配置

## 📞 联系方式

如有任何问题或建议，欢迎提交 Issue 或 Pull Request。

---

**最后更新**: 2025年12月

**项目进度**: Phase 5 (100% 完成)
