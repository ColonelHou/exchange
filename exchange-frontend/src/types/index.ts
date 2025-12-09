/**
 * API 响应类型
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

/**
 * 用户类型
 */
export interface User {
  id: number
  email: string
  nickname?: string
  avatar_url?: string
  status: 'ACTIVE' | 'SUSPENDED' | 'FROZEN'
  created_at: number
}

/**
 * 用户账户类型
 */
export interface UserAccount {
  id: number
  user_id: number
  trading_fee_level: number
  maker_fee: number
  taker_fee: number
  kyc_status: 'UNVERIFIED' | 'VERIFIED' | 'REJECTED'
  email_verified: boolean
  phone_verified: boolean
  created_at: number
}

/**
 * 用户资产类型
 */
export interface UserAssets {
  id: number
  user_id: number
  total_btc: number
  total_usdt: number
  total_cny: number
  created_at: number
}

/**
 * 钱包类型
 */
export interface Wallet {
  id: number
  user_id: number
  currency: string
  balance: number
  frozen: number
  available: number
  created_at: number
  updated_at: number
}

/**
 * 交易对类型
 */
export interface TradingPair {
  id: number
  base_currency: string
  quote_currency: string
  symbol: string
  is_active: boolean
  min_order_amount: number
  max_order_amount: number
  price_precision: number
  amount_precision: number
  created_at: number
}

/**
 * 订单类型
 */
export interface Order {
  id: number
  user_id: number
  trading_pair_id: number
  order_type: 'LIMIT' | 'MARKET'
  side: 'BUY' | 'SELL'
  price: number
  amount: number
  filled_amount: number
  status: 'PENDING' | 'PARTIAL' | 'FILLED' | 'CANCELLED'
  fee_rate: number
  fee: number
  created_at: number
  updated_at: number
}

/**
 * 成交记录类型
 */
export interface Trade {
  id: number
  order_id: number
  maker_user_id: number
  taker_user_id: number
  trading_pair_id: number
  side: 'BUY' | 'SELL'
  price: number
  amount: number
  fee: number
  created_at: number
}

/**
 * 行情数据类型
 */
export interface Ticker {
  id: number
  trading_pair_id: number
  last_price: number
  bid_price: number
  ask_price: number
  bid_amount: number
  ask_amount: number
  high_24h: number
  low_24h: number
  volume_24h: number
  change_24h: number
  updated_at: number
}

/**
 * K线数据类型
 */
export interface KlineData {
  id: number
  trading_pair_id: number
  open_time: number
  open: number
  high: number
  low: number
  close: number
  volume: number
  quote_asset_volume: number
  updated_at: number
}

/**
 * 杠杆头寸类型
 */
export interface LeveragePosition {
  id: number
  user_id: number
  trading_pair_id: number
  leverage: number
  side: 'LONG' | 'SHORT'
  open_price: number
  current_price: number
  amount: number
  loan_amount: number
  interest: number
  status: 'OPEN' | 'CLOSING' | 'CLOSED'
  margin_rate: number
  created_at: number
  closed_at?: number
}

/**
 * 杠杆借贷类型
 */
export interface LeverageLoan {
  id: number
  user_id: number
  position_id: number
  currency: string
  amount: number
  interest_rate: number
  status: 'ACTIVE' | 'REPAID'
  created_at: number
  repaid_at?: number
}

/**
 * 登录请求类型
 */
export interface LoginRequest {
  email: string
  password: string
}

/**
 * 登录响应类型
 */
export interface LoginResponse {
  user: Partial<User> & { id: number; email: string }
  access_token?: string
  token?: string
  refresh_token?: string
  expires_in?: number
}

/**
 * 注册请求类型
 */
export interface RegisterRequest {
  email: string
  password: string
  confirm_password: string
  nickname?: string
}

/**
 * 创建订单请求类型
 */
export interface CreateOrderRequest {
  trading_pair_id: number
  order_type: 'LIMIT' | 'MARKET'
  side: 'BUY' | 'SELL'
  price?: number
  amount: number
}

/**
 * 充值记录类型
 */
export interface DepositRecord {
  id: number
  user_id: number
  currency: string
  amount: number
  tx_hash?: string
  status: 'PENDING' | 'CONFIRMED' | 'FAILED'
  confirmations: number
  created_at: number
  confirmed_at?: number
}

/**
 * 提现记录类型
 */
export interface WithdrawalRecord {
  id: number
  user_id: number
  currency: string
  amount: number
  address: string
  fee: number
  tx_hash?: string
  status: 'PENDING' | 'CONFIRMED' | 'FAILED' | 'CANCELLED'
  created_at: number
  processed_at?: number
}

/**
 * 分页响应类型
 */
export interface PaginatedResponse<T> {
  data: T[]
  total: number
  page: number
  page_size: number
  total_pages: number
}
