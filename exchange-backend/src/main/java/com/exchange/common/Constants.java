package com.exchange.common;

/**
 * 系统常量
 */
public class Constants {

    /**
     * HTTP 响应码
     */
    public static class ResponseCode {
        public static final Integer SUCCESS = 200;
        public static final Integer BAD_REQUEST = 400;
        public static final Integer UNAUTHORIZED = 401;
        public static final Integer FORBIDDEN = 403;
        public static final Integer NOT_FOUND = 404;
        public static final Integer INTERNAL_ERROR = 500;
    }

    /**
     * 用户相关常量
     */
    public static class User {
        public static final String STATUS_ACTIVE = "ACTIVE";
        public static final String STATUS_SUSPENDED = "SUSPENDED";
        public static final String STATUS_FROZEN = "FROZEN";

        public static final String KYC_UNVERIFIED = "UNVERIFIED";
        public static final String KYC_VERIFIED = "VERIFIED";
        public static final String KYC_REJECTED = "REJECTED";
    }

    /**
     * 钱包相关常量
     */
    public static class Wallet {
        public static final String DEPOSIT_PENDING = "PENDING";
        public static final String DEPOSIT_CONFIRMED = "CONFIRMED";
        public static final String DEPOSIT_FAILED = "FAILED";

        public static final String WITHDRAWAL_PENDING = "PENDING";
        public static final String WITHDRAWAL_CONFIRMED = "CONFIRMED";
        public static final String WITHDRAWAL_FAILED = "FAILED";
        public static final String WITHDRAWAL_CANCELLED = "CANCELLED";

        // 确认数要求
        public static final Integer CONFIRMATION_REQUIRED = 1;
    }

    /**
     * 订单相关常量
     */
    public static class Order {
        public static final String ORDER_TYPE_LIMIT = "LIMIT";
        public static final String ORDER_TYPE_MARKET = "MARKET";

        public static final String SIDE_BUY = "BUY";
        public static final String SIDE_SELL = "SELL";

        public static final String STATUS_PENDING = "PENDING";
        public static final String STATUS_PARTIAL = "PARTIAL";
        public static final String STATUS_FILLED = "FILLED";
        public static final String STATUS_CANCELLED = "CANCELLED";
    }

    /**
     * 交易相关常量
     */
    public static class Trading {
        public static final Integer DEFAULT_PRICE_PRECISION = 8;
        public static final Integer DEFAULT_AMOUNT_PRECISION = 8;

        public static final String CURRENCY_BTC = "BTC";
        public static final String CURRENCY_ETH = "ETH";
        public static final String CURRENCY_USDT = "USDT";
        public static final String CURRENCY_USDC = "USDC";
    }

    /**
     * 杠杆交易相关常量
     */
    public static class Leverage {
        public static final String POSITION_LONG = "LONG";
        public static final String POSITION_SHORT = "SHORT";

        public static final String POSITION_OPEN = "OPEN";
        public static final String POSITION_CLOSING = "CLOSING";
        public static final String POSITION_CLOSED = "CLOSED";

        public static final String LOAN_ACTIVE = "ACTIVE";
        public static final String LOAN_REPAID = "REPAID";

        // 强制平仓比率
        public static final Double LIQUIDATION_MARGIN_RATE = 0.05;
        // 风险警告比率
        public static final Double WARNING_MARGIN_RATE = 0.3;
    }

    /**
     * Redis Key 前缀
     */
    public static class RedisKey {
        public static final String USER_INFO = "user:info:";
        public static final String USER_TOKEN = "user:token:";
        public static final String TRADING_PAIR = "trading:pair:";
        public static final String ORDER_BOOK = "order:book:";
        public static final String TICKER = "ticker:";
        public static final String KLINE = "kline:";
        public static final String USER_SESSION = "user:session:";
    }

    /**
     * JWT Claims
     */
    public static class JwtClaims {
        public static final String USER_ID = "userId";
        public static final String USERNAME = "username";
        public static final String EMAIL = "email";
        public static final String ROLES = "roles";
    }

    /**
     * 时间相关常量
     */
    public static class TimeInterval {
        public static final Long MINUTE_1 = 60000L;          // 1分钟
        public static final Long MINUTE_5 = 300000L;         // 5分钟
        public static final Long MINUTE_15 = 900000L;        // 15分钟
        public static final Long HOUR_1 = 3600000L;          // 1小时
        public static final Long HOUR_4 = 14400000L;         // 4小时
        public static final Long DAY_1 = 86400000L;          // 1天
    }

    /**
     * 手续费配置
     */
    public static class Fee {
        public static final Double DEFAULT_MAKER_FEE = 0.001;  // 0.1%
        public static final Double DEFAULT_TAKER_FEE = 0.002;  // 0.2%
    }
}
