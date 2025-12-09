-- 创建数据库
CREATE DATABASE IF NOT EXISTS exchange DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE exchange;

-- ===== 用户相关表 =====

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    avatar_url VARCHAR(500),
    status ENUM('ACTIVE', 'SUSPENDED', 'FROZEN') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户账户表
CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL,
    trading_fee_level TINYINT DEFAULT 0,
    maker_fee DECIMAL(5,4) DEFAULT 0.0010,
    taker_fee DECIMAL(5,4) DEFAULT 0.0020,
    kyc_status ENUM('UNVERIFIED', 'VERIFIED', 'REJECTED') DEFAULT 'UNVERIFIED',
    google_secret VARCHAR(255),
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户资产汇总表
CREATE TABLE IF NOT EXISTS assets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL,
    total_btc DECIMAL(20,8) DEFAULT 0,
    total_usdt DECIMAL(30,8) DEFAULT 0,
    total_cny DECIMAL(30,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- API Key 表
CREATE TABLE IF NOT EXISTS api_keys (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    api_key VARCHAR(255) UNIQUE NOT NULL,
    api_secret VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    ip_whitelist VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_api_key (api_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 登录历史表
CREATE TABLE IF NOT EXISTS login_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    logout_time TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 钱包相关表 =====

-- 钱包表
CREATE TABLE IF NOT EXISTS wallets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    currency VARCHAR(10) NOT NULL,
    balance DECIMAL(30,8) DEFAULT 0,
    frozen DECIMAL(30,8) DEFAULT 0,
    available DECIMAL(30,8) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_currency (user_id, currency),
    INDEX idx_user_id (user_id),
    INDEX idx_currency (currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 钱包地址表
CREATE TABLE IF NOT EXISTS wallet_addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    currency VARCHAR(10) NOT NULL,
    address VARCHAR(255) NOT NULL UNIQUE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_currency (currency),
    INDEX idx_address (address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 充值记录表
CREATE TABLE IF NOT EXISTS deposits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    currency VARCHAR(10) NOT NULL,
    amount DECIMAL(30,8) NOT NULL,
    tx_hash VARCHAR(255) UNIQUE,
    status ENUM('PENDING', 'CONFIRMED', 'FAILED') DEFAULT 'PENDING',
    confirmations INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_currency (currency),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 提现记录表
CREATE TABLE IF NOT EXISTS withdrawals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    currency VARCHAR(10) NOT NULL,
    amount DECIMAL(30,8) NOT NULL,
    address VARCHAR(255) NOT NULL,
    fee DECIMAL(30,8) DEFAULT 0,
    tx_hash VARCHAR(255) UNIQUE,
    status ENUM('PENDING', 'CONFIRMED', 'FAILED', 'CANCELLED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_currency (currency),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 交易相关表 =====

-- 交易对表
CREATE TABLE IF NOT EXISTS trading_pairs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    base_currency VARCHAR(10) NOT NULL,
    quote_currency VARCHAR(10) NOT NULL,
    symbol VARCHAR(20) UNIQUE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    min_order_amount DECIMAL(20,8) DEFAULT 0.001,
    max_order_amount DECIMAL(20,8) DEFAULT 1000000,
    price_precision INT DEFAULT 8,
    amount_precision INT DEFAULT 8,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_pair (base_currency, quote_currency),
    INDEX idx_symbol (symbol),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    trading_pair_id BIGINT NOT NULL,
    order_type ENUM('LIMIT', 'MARKET') NOT NULL,
    side ENUM('BUY', 'SELL') NOT NULL,
    price DECIMAL(20,8),
    amount DECIMAL(20,8) NOT NULL,
    filled_amount DECIMAL(20,8) DEFAULT 0,
    status ENUM('PENDING', 'PARTIAL', 'FILLED', 'CANCELLED') DEFAULT 'PENDING',
    fee_rate DECIMAL(5,4) DEFAULT 0.0020,
    fee DECIMAL(30,8) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    INDEX idx_user_id (user_id),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_user_pair (user_id, trading_pair_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 成交记录表
CREATE TABLE IF NOT EXISTS trades (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    maker_user_id BIGINT NOT NULL,
    taker_user_id BIGINT NOT NULL,
    trading_pair_id BIGINT NOT NULL,
    side ENUM('BUY', 'SELL') NOT NULL,
    price DECIMAL(20,8) NOT NULL,
    amount DECIMAL(20,8) NOT NULL,
    fee DECIMAL(30,8) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (maker_user_id) REFERENCES users(id),
    FOREIGN KEY (taker_user_id) REFERENCES users(id),
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    INDEX idx_maker_user_id (maker_user_id),
    INDEX idx_taker_user_id (taker_user_id),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 订单簿表
CREATE TABLE IF NOT EXISTS order_books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    side ENUM('BUY', 'SELL') NOT NULL,
    price DECIMAL(20,8) NOT NULL,
    amount DECIMAL(20,8) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_side_price (trading_pair_id, side, price),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_side (side)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 行情数据表 =====

-- 统一K线数据表
CREATE TABLE IF NOT EXISTS kline_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    `interval` VARCHAR(10) NOT NULL,
    open_time DATETIME NOT NULL,
    open_price DECIMAL(20,8),
    high_price DECIMAL(20,8),
    low_price DECIMAL(20,8),
    close_price DECIMAL(20,8),
    volume DECIMAL(20,8),
    quote_asset_volume DECIMAL(30,8),
    trade_count BIGINT DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_interval_time (trading_pair_id, `interval`, open_time),
    INDEX idx_pair_interval_time (trading_pair_id, `interval`, open_time),
    INDEX idx_open_time (open_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- K线数据表（1分钟）
CREATE TABLE IF NOT EXISTS kline_1m (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    open_time BIGINT NOT NULL,
    open DECIMAL(20,8),
    high DECIMAL(20,8),
    low DECIMAL(20,8),
    close DECIMAL(20,8),
    volume DECIMAL(20,8),
    quote_asset_volume DECIMAL(30,8),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_time (trading_pair_id, open_time),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_open_time (open_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- K线数据表（5分钟）
CREATE TABLE IF NOT EXISTS kline_5m (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    open_time BIGINT NOT NULL,
    open DECIMAL(20,8),
    high DECIMAL(20,8),
    low DECIMAL(20,8),
    close DECIMAL(20,8),
    volume DECIMAL(20,8),
    quote_asset_volume DECIMAL(30,8),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_time (trading_pair_id, open_time),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_open_time (open_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- K线数据表（1小时）
CREATE TABLE IF NOT EXISTS kline_1h (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    open_time BIGINT NOT NULL,
    open DECIMAL(20,8),
    high DECIMAL(20,8),
    low DECIMAL(20,8),
    close DECIMAL(20,8),
    volume DECIMAL(20,8),
    quote_asset_volume DECIMAL(30,8),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_time (trading_pair_id, open_time),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_open_time (open_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- K线数据表（1天）
CREATE TABLE IF NOT EXISTS kline_1d (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL,
    open_time BIGINT NOT NULL,
    open DECIMAL(20,8),
    high DECIMAL(20,8),
    low DECIMAL(20,8),
    close DECIMAL(20,8),
    volume DECIMAL(20,8),
    quote_asset_volume DECIMAL(30,8),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    UNIQUE KEY unique_pair_time (trading_pair_id, open_time),
    INDEX idx_trading_pair_id (trading_pair_id),
    INDEX idx_open_time (open_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Ticker 行情表
CREATE TABLE IF NOT EXISTS ticker (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL UNIQUE,
    last_price DECIMAL(20,8),
    bid_price DECIMAL(20,8),
    ask_price DECIMAL(20,8),
    bid_amount DECIMAL(20,8),
    ask_amount DECIMAL(20,8),
    high_24h DECIMAL(20,8),
    low_24h DECIMAL(20,8),
    volume_24h DECIMAL(20,8),
    change_24h DECIMAL(8,4),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 杠杆交易表 =====

-- 杠杆头寸表
CREATE TABLE IF NOT EXISTS leverage_positions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    trading_pair_id BIGINT NOT NULL,
    leverage INT DEFAULT 1,
    side ENUM('LONG', 'SHORT') NOT NULL,
    open_price DECIMAL(20,8),
    current_price DECIMAL(20,8),
    amount DECIMAL(20,8) NOT NULL,
    loan_amount DECIMAL(30,8) DEFAULT 0,
    interest DECIMAL(30,8) DEFAULT 0,
    initial_margin DECIMAL(30,8) DEFAULT 0,
    maintenance_margin_rate DECIMAL(5,4) DEFAULT 0.05,
    liquidation_price DECIMAL(20,8),
    pnl DECIMAL(30,8) DEFAULT 0,
    pnl_rate DECIMAL(8,6) DEFAULT 0,
    status ENUM('OPEN', 'CLOSING', 'CLOSED', 'LIQUIDATING', 'LIQUIDATED') DEFAULT 'OPEN',
    margin_rate DECIMAL(5,4),
    opened_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP NULL,
    liquidated_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 借贷记录表
CREATE TABLE IF NOT EXISTS leverage_loans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    position_id BIGINT NOT NULL,
    currency VARCHAR(10),
    amount DECIMAL(30,8) NOT NULL,
    interest_rate DECIMAL(5,4),
    accumulated_interest DECIMAL(30,8) DEFAULT 0,
    repaid_amount DECIMAL(30,8) DEFAULT 0,
    status ENUM('ACTIVE', 'REPAID', 'LIQUIDATED') DEFAULT 'ACTIVE',
    borrowed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    repaid_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (position_id) REFERENCES leverage_positions(id),
    INDEX idx_user_id (user_id),
    INDEX idx_position_id (position_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 利息记录表
CREATE TABLE IF NOT EXISTS leverage_interest (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    loan_id BIGINT NOT NULL,
    interest_amount DECIMAL(30,8),
    interest_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (loan_id) REFERENCES leverage_loans(id),
    INDEX idx_loan_id (loan_id),
    INDEX idx_interest_time (interest_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 系统配置表 =====

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value VARCHAR(1000),
    description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 手续费配置表
CREATE TABLE IF NOT EXISTS fee_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trading_pair_id BIGINT NOT NULL UNIQUE,
    maker_fee DECIMAL(5,4) DEFAULT 0.001,
    taker_fee DECIMAL(5,4) DEFAULT 0.002,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trading_pair_id) REFERENCES trading_pairs(id),
    INDEX idx_trading_pair_id (trading_pair_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 初始数据 =====

-- 插入示例交易对
INSERT INTO trading_pairs (id, base_currency, quote_currency, symbol, is_active)
VALUES
    (1, 'BTC', 'USDT', 'BTCUSDT', TRUE),
    (2, 'ETH', 'USDT', 'ETHUSDT', TRUE),
    (3, 'BTC', 'USDC', 'BTCUSDC', TRUE),
    (4, 'ETH', 'USDC', 'ETHUSDC', TRUE)
ON DUPLICATE KEY UPDATE id=id;

-- 插入手续费配置
INSERT INTO fee_configs (id, trading_pair_id, maker_fee, taker_fee)
VALUES
    (1, 1, 0.001, 0.002),
    (2, 2, 0.001, 0.002),
    (3, 3, 0.001, 0.002),
    (4, 4, 0.001, 0.002)
ON DUPLICATE KEY UPDATE id=id;

-- 初始化行情数据
INSERT INTO ticker (id, trading_pair_id, last_price, bid_price, ask_price, bid_amount, ask_amount, high_24h, low_24h, volume_24h, change_24h)
VALUES
    (1, 1, 42000.00000000, 41999.00000000, 42001.00000000, 10.00000000, 10.00000000, 43000.00000000, 41000.00000000, 1000.00000000, 0.0100),
    (2, 2, 2500.00000000, 2499.00000000, 2501.00000000, 100.00000000, 100.00000000, 2600.00000000, 2400.00000000, 10000.00000000, 0.0100),
    (3, 3, 42000.00000000, 41999.00000000, 42001.00000000, 10.00000000, 10.00000000, 43000.00000000, 41000.00000000, 1000.00000000, 0.0100),
    (4, 4, 2500.00000000, 2499.00000000, 2501.00000000, 100.00000000, 100.00000000, 2600.00000000, 2400.00000000, 10000.00000000, 0.0100)
ON DUPLICATE KEY UPDATE id=id;

-- 创建测试用户
-- 密码: password123 (BCrypt加密)
INSERT INTO users (id, email, phone, password_hash, nickname, avatar_url, status, created_at, updated_at)
VALUES
    (1, 'user1@exchange.local', '13800000001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'User One', NULL, 'ACTIVE', NOW(), NOW()),
    (2, 'user2@exchange.local', '13800000002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'User Two', NULL, 'ACTIVE', NOW(), NOW()),
    (3, 'test@exchange.local', '13800000003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK', 'Test User', NULL, 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE id=id;

-- 创建测试用户的账户
INSERT INTO user_accounts (id, user_id, trading_fee_level, maker_fee, taker_fee, kyc_status, email_verified, phone_verified, created_at, updated_at)
VALUES
    (1, 1, 0, 0.0010, 0.0020, 'UNVERIFIED', FALSE, FALSE, NOW(), NOW()),
    (2, 2, 0, 0.0010, 0.0020, 'UNVERIFIED', FALSE, FALSE, NOW(), NOW()),
    (3, 3, 0, 0.0010, 0.0020, 'UNVERIFIED', FALSE, FALSE, NOW(), NOW())
ON DUPLICATE KEY UPDATE id=id;

-- 创建测试用户的资产
INSERT INTO assets (id, user_id, total_btc, total_usdt, total_cny, created_at, updated_at)
VALUES
    (1, 1, 0, 0, 0, NOW(), NOW()),
    (2, 2, 0, 0, 0, NOW(), NOW()),
    (3, 3, 0, 0, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE id=id;
