<template>
  <div class="market-page">
    <div class="market-container">
      <!-- 顶部导航和信息 -->
      <div class="market-header">
        <div class="trading-pair-selector">
          <label class="selector-label">{{ $t('market.selectPair') }}</label>
          <el-select v-model="selectedPairId" :placeholder="$t('market.selectPair')" @change="onPairChange" class="pair-select">
            <el-option label="BTC/USDT" :value="1" />
            <el-option label="ETH/USDT" :value="2" />
            <el-option label="BTC/USDC" :value="3" />
            <el-option label="ETH/USDC" :value="4" />
          </el-select>
        </div>

        <!-- 价格信息卡 -->
        <div class="ticker-info">
          <div class="info-item">
            <span class="label">{{ $t('market.lastPrice') }}</span>
            <span class="value" :class="ticker?.change_24h >= 0 ? 'text-buy' : 'text-sell'">
              {{ ticker?.last_price?.toFixed(2) || '0.00' }}
            </span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('market.high24h') }}</span>
            <span class="value text-buy">{{ ticker?.high_24h?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('market.low24h') }}</span>
            <span class="value text-sell">{{ ticker?.low_24h?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('market.change24h') }}</span>
            <span class="value" :class="ticker?.change_24h >= 0 ? 'text-buy' : 'text-sell'">
              {{ ticker?.change_24h >= 0 ? '+' : '' }}{{ ticker?.change_24h?.toFixed(2) || '0.00' }}%
            </span>
          </div>
          <div class="info-item">
            <span class="label">{{ $t('market.volume24h') }}</span>
            <span class="value">{{ formatVolume(ticker?.volume_24h || 0) }}</span>
          </div>
        </div>
      </div>

      <!-- 主要内容区域 -->
      <div class="content-area">
        <!-- 左侧：K线图表 -->
        <div class="left-section">
          <!-- K线周期选择和指标选择 -->
          <div class="chart-controls">
            <div class="timeframe-selector">
              <label class="control-label">时间周期</label>
              <el-button-group class="timeframe-group">
                <el-button
                  v-for="tf in timeframes"
                  :key="tf"
                  :type="currentTimeframe === tf ? 'primary' : 'default'"
                  size="small"
                  @click="currentTimeframe = tf; loadKlines()"
                  class="timeframe-btn"
                  :class="{ active: currentTimeframe === tf }"
                >
                  {{ tf }}
                </el-button>
              </el-button-group>
            </div>
            <div class="indicator-selector">
              <label class="control-label">技术指标</label>
              <el-button-group class="indicator-group">
                <el-button
                  v-for="ind in indicators"
                  :key="ind"
                  :type="currentIndicator === ind ? 'primary' : 'default'"
                  size="small"
                  @click="currentIndicator = ind; renderChart()"
                  class="indicator-btn"
                  :class="{ active: currentIndicator === ind }"
                >
                  {{ ind }}
                </el-button>
              </el-button-group>
            </div>
          </div>

          <!-- ECharts 图表 -->
          <div ref="chartRef" class="chart-container">
            <div v-if="loadingChart" class="chart-loading">
              <el-icon class="is-loading">
                <Loading />
              </el-icon>
              <span>{{ $t('market.loading') }}</span>
            </div>
          </div>
        </div>

        <!-- 右侧：订单簿和交易记录 -->
        <div class="right-section">
          <!-- 订单簿 -->
          <div class="order-book-panel">
            <div class="panel-header">
              <h3>{{ $t('market.orderBook') }}</h3>
              <div class="spread-badge">
                <span class="spread-label">Spread:</span>
                <span class="spread-value">{{ spread }}</span>
              </div>
            </div>
            <div class="order-book-content">
              <div class="sell-orders">
                <div class="order-header">
                  <span>价格(USDT)</span>
                  <span>数量(BTC)</span>
                  <span>累计</span>
                </div>
                <div v-for="(order, idx) in sellOrders.slice().reverse()" :key="idx" class="order-row sell-row">
                  <span class="price text-sell">{{ order.price.toFixed(2) }}</span>
                  <span class="amount">{{ order.amount.toFixed(4) }}</span>
                  <span class="total">{{ (order.price * order.amount).toFixed(2) }}</span>
                  <div class="depth-bar sell-depth" :style="{ width: calculateDepthWidth(order.amount, 'sell') + '%' }"></div>
                </div>
              </div>

              <div class="divider">
                <div v-if="ticker" class="mid-price">
                  <span class="bid-price">{{ ticker.bid_price?.toFixed(2) || '0.00' }}</span>
                  <span class="separator">|</span>
                  <span class="ask-price">{{ ticker.ask_price?.toFixed(2) || '0.00' }}</span>
                </div>
              </div>

              <div class="buy-orders">
                <div class="order-header">
                  <span>价格(USDT)</span>
                  <span>数量(BTC)</span>
                  <span>累计</span>
                </div>
                <div v-for="(order, idx) in buyOrders.slice(0, 8)" :key="idx" class="order-row buy-row">
                  <span class="price text-buy">{{ order.price.toFixed(2) }}</span>
                  <span class="amount">{{ order.amount.toFixed(4) }}</span>
                  <span class="total">{{ (order.price * order.amount).toFixed(2) }}</span>
                  <div class="depth-bar buy-depth" :style="{ width: calculateDepthWidth(order.amount, 'buy') + '%' }"></div>
                </div>
              </div>
            </div>
          </div>

          <!-- 最新成交 -->
          <div class="recent-trades-panel">
            <div class="panel-header">
              <h3>{{ $t('market.recentTrades') }}</h3>
            </div>
            <div class="trades-table">
              <div class="trades-header">
                <div class="time">{{ $t('market.time') }}</div>
                <div class="side">{{ $t('market.side') }}</div>
                <div class="price">{{ $t('market.price') }}</div>
                <div class="amount">{{ $t('market.amount') }}</div>
              </div>
              <div class="trades-body">
                <div v-for="trade in recentTrades.slice(0, 12)" :key="trade.id"
                     class="trade-row" :class="{ 'buy-trade': trade.side === 'BUY' }">
                  <div class="time">{{ formatTime(trade.created_at) }}</div>
                  <div class="side" :class="trade.side === 'BUY' ? 'buy-side' : 'sell-side'">
                    {{ trade.side === 'BUY' ? '买' : '卖' }}
                  </div>
                  <div class="price" :class="trade.side === 'BUY' ? 'text-buy' : 'text-sell'">
                    {{ trade.price.toFixed(2) }}
                  </div>
                  <div class="amount">{{ trade.amount.toFixed(4) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import api from '../api/http'

// 类型定义
interface Ticker {
  trading_pair_id: number
  symbol: string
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

interface Kline {
  trading_pair_id: number
  symbol: string
  interval: string
  open_time: number
  open: number
  high: number
  low: number
  close: number
  volume: number
  quote_asset_volume: number
  trade_count: number
  change_percent: number
  updated_at: number
}

interface Trade {
  id: number
  order_id: number
  trading_pair_id: number
  symbol: string
  side: string
  price: number
  amount: number
  fee: number
  maker_user_id: number
  taker_user_id: number
  created_at: number
}

interface OrderBookItem {
  price: number
  amount: number
}

// 数据
const selectedPairId = ref(1)
const currentTimeframe = ref('1h')
const timeframes = ['1m', '5m', '15m', '1h', '4h', '1d']
const currentIndicator = ref('MACD')
const indicators = ['MACD', 'RSI', 'BOLL']
const ticker = ref<Ticker | null>(null)
const klines = ref<Kline[]>([])
const recentTrades = ref<Trade[]>([])
const loadingChart = ref(false)
const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null
let websocket: WebSocket | null = null

const buyOrders = ref<OrderBookItem[]>([
  { price: 68431.50, amount: 0.1523 },
  { price: 68431.00, amount: 0.2847 },
  { price: 68430.50, amount: 0.4412 },
  { price: 68430.00, amount: 0.7823 },
  { price: 68429.50, amount: 1.1256 },
  { price: 68429.00, amount: 0.6543 },
  { price: 68428.50, amount: 0.9876 },
  { price: 68428.00, amount: 0.3421 }
])

const sellOrders = ref<OrderBookItem[]>([
  { price: 68432.50, amount: 0.2234 },
  { price: 68433.00, amount: 0.4456 },
  { price: 68433.50, amount: 0.6789 },
  { price: 68434.00, amount: 0.1234 },
  { price: 68434.50, amount: 0.8901 },
  { price: 68435.00, amount: 0.5678 },
  { price: 68435.50, amount: 0.3456 },
  { price: 68436.00, amount: 0.7890 }
])

// 模拟交易数据
const mockTrades = ref<Trade[]>([])

const spread = computed(() => {
  if (ticker.value?.ask_price && ticker.value?.bid_price) {
    const diff = ticker.value.ask_price - ticker.value.bid_price
    return diff.toFixed(2)
  }
  return '0.00'
})

const calculateDepthWidth = (orderAmount: number, side: string): number => {
  const totalAmount = side === 'buy'
    ? buyOrders.value.reduce((sum, order) => sum + order.amount, 0)
    : sellOrders.value.reduce((sum, order) => sum + order.amount, 0)
  return totalAmount > 0 ? (orderAmount / totalAmount) * 100 : 0
}

const formatVolume = (volume: number): string => {
  if (volume >= 1000000) {
    return (volume / 1000000).toFixed(2) + 'M'
  } else if (volume >= 1000) {
    return (volume / 1000).toFixed(2) + 'K'
  }
  return volume.toFixed(2)
}

/**
 * 加载行情数据
 */
const loadTicker = async () => {
  try {
    const response = await api.get<Ticker>(`/market/ticker/${selectedPairId.value}`)
    if (response.data) {
      ticker.value = response.data
    }
  } catch (error) {
    console.error('Failed to load ticker:', error)
    // 使用模拟数据
    ticker.value = {
      trading_pair_id: selectedPairId.value,
      symbol: 'BTC/USDT',
      last_price: 68432.50,
      bid_price: 68431.50,
      ask_price: 68432.50,
      bid_amount: 1.2345,
      ask_amount: 0.9876,
      high_24h: 69250.00,
      low_24h: 67850.00,
      volume_24h: 15234.56,
      change_24h: 2.34,
      updated_at: Date.now()
    }
  }
}

/**
 * 加载K线数据
 */
const loadKlines = async () => {
  loadingChart.value = true
  try {
    const response = await api.get<{ content: Kline[] } | Kline[]>(`/market/klines/${selectedPairId.value}/latest`, {
      params: {
        interval: currentTimeframe.value,
        limit: 100
      }
    })

    // 处理响应可能是数组或包含 content 字段的对象
    const data = Array.isArray(response.data) ? response.data : response.data?.content || []
    klines.value = data
    renderChart()
  } catch (error) {
    console.error('Failed to load klines:', error)
    // 使用模拟数据
    generateMockKlines()
    renderChart()
  } finally {
    loadingChart.value = false
  }
}

const generateMockKlines = () => {
  const mockData: Kline[] = []
  const basePrice = 68432.50
  const now = Date.now()
  const intervalMs = currentTimeframe.value.includes('m') ? 60000 :
                     currentTimeframe.value.includes('h') ? 3600000 : 86400000

  for (let i = 99; i >= 0; i--) {
    const openTime = now - (i * intervalMs)
    const randomChange = (Math.random() - 0.5) * 500
    const open = basePrice + randomChange
    const close = open + (Math.random() - 0.5) * 200
    const high = Math.max(open, close) + Math.random() * 100
    const low = Math.min(open, close) - Math.random() * 100
    const volume = Math.random() * 100 + 10

    mockData.push({
      trading_pair_id: selectedPairId.value,
      symbol: 'BTC/USDT',
      interval: currentTimeframe.value,
      open_time: openTime,
      open,
      high,
      low,
      close,
      volume,
      quote_asset_volume: volume * ((open + close) / 2),
      trade_count: Math.floor(Math.random() * 1000) + 100,
      change_percent: ((close - open) / open) * 100,
      updated_at: openTime
    })
  }
  klines.value = mockData
}

const generateMockTrades = () => {
  const trades: Trade[] = []
  const basePrice = 68432.50
  const now = Date.now()

  for (let i = 0; i < 20; i++) {
    const time = now - (i * 30000) // 每30秒一笔交易
    const price = basePrice + (Math.random() - 0.5) * 100
    const amount = Math.random() * 2 + 0.1
    const side = Math.random() > 0.5 ? 'BUY' : 'SELL'

    trades.push({
      id: i + 1,
      order_id: Math.floor(Math.random() * 1000) + 1,
      trading_pair_id: selectedPairId.value,
      symbol: 'BTC/USDT',
      side,
      price,
      amount,
      fee: price * amount * 0.001,
      maker_user_id: 1,
      taker_user_id: 2,
      created_at: time
    })
  }
  mockTrades.value = trades
  recentTrades.value = trades
}

/**
 * 渲染K线图表
 */
const renderChart = async () => {
  if (!chartRef.value || klines.value.length === 0) return

  await nextTick()

  if (!chart) {
    chart = echarts.init(chartRef.value)
  }

  // 准备K线数据
  const candleData: number[][] = []
  const volumeData: number[] = []
  const ma5Data: number[] = []
  const ma20Data: number[] = []

  // MACD相关数据
  const ema12Data: number[] = []
  const ema26Data: number[] = []
  const macdLineData: number[] = []
  const signalLineData: number[] = []
  const macdHistogramData: number[] = []

  // RSI相关数据
  const rsiData: number[] = []
  const rsiPeriod = 14

  // BOLL相关数据
  const bollUpperData: number[] = []
  const bollMiddleData: number[] = []
  const bollLowerData: number[] = []
  const bollPeriod = 20

  klines.value.forEach((k, index) => {
    candleData.push([k.open, k.close, k.low, k.high])
    volumeData.push(k.volume)

    // 计算移动平均线
    if (index >= 4) {
      const ma5 = klines.value.slice(index - 4, index + 1).reduce((sum, item) => sum + item.close, 0) / 5
      ma5Data.push(ma5)
    } else {
      ma5Data.push(k.close)
    }

    if (index >= 19) {
      const ma20 = klines.value.slice(index - 19, index + 1).reduce((sum, item) => sum + item.close, 0) / 20
      ma20Data.push(ma20)
    } else {
      ma20Data.push(k.close)
    }

    // 计算EMA
    const alpha12 = 2 / (12 + 1)
    const alpha26 = 2 / (26 + 1)

    if (index === 0) {
      ema12Data.push(k.close)
      ema26Data.push(k.close)
    } else {
      const ema12 = ema12Data[index - 1] + alpha12 * (k.close - ema12Data[index - 1])
      const ema26 = ema26Data[index - 1] + alpha26 * (k.close - ema26Data[index - 1])
      ema12Data.push(ema12)
      ema26Data.push(ema26)
    }

    // 计算MACD线
    const macdLine = ema12Data[index] - ema26Data[index]
    macdLineData.push(macdLine)

    // 计算信号线 (9日EMA)
    const alphaSignal = 2 / (9 + 1)
    if (index >= 0) {
      if (index === 0) {
        signalLineData.push(macdLine)
      } else {
        const signalLine = signalLineData[index - 1] + alphaSignal * (macdLine - signalLineData[index - 1])
        signalLineData.push(signalLine)
      }
    }

    // 计算MACD柱状图
    const histogram = macdLine - signalLineData[index]
    macdHistogramData.push(histogram)
  })

  // 计算RSI
  const gains: number[] = []
  const losses: number[] = []

  for (let i = 0; i < klines.value.length; i++) {
    if (i === 0) {
      gains.push(0)
      losses.push(0)
      rsiData.push(50) // 初始RSI设为50
    } else {
      const change = klines.value[i].close - klines.value[i - 1].close
      gains.push(change > 0 ? change : 0)
      losses.push(change < 0 ? -change : 0)

      if (i < rsiPeriod) {
        rsiData.push(50)
      } else if (i === rsiPeriod) {
        const avgGain = gains.slice(1, i + 1).reduce((a, b) => a + b, 0) / rsiPeriod
        const avgLoss = losses.slice(1, i + 1).reduce((a, b) => a + b, 0) / rsiPeriod
        const rs = avgLoss === 0 ? 100 : avgGain / avgLoss
        const rsi = 100 - (100 / (1 + rs))
        rsiData.push(rsi)
      } else {
        const prevAvgGain = (rsiData[i - 1] !== 50) ?
          ((rsiData[i - 1] / (100 - rsiData[i - 1])) * (rsiPeriod - 1) * losses[i - 1] / rsiPeriod + gains[i]) / ((rsiPeriod - 1) / rsiPeriod + gains[i] / losses[i - 1]) : 0
        const prevAvgLoss = (rsiData[i - 1] !== 50) ?
          ((rsiPeriod - 1) * losses[i - 1] / rsiPeriod + losses[i]) : 0

        // 简化的RSI计算
        const avgGain = ((rsiPeriod - 1) * gains[i - 1] + gains[i]) / rsiPeriod
        const avgLoss = ((rsiPeriod - 1) * losses[i - 1] + losses[i]) / rsiPeriod
        const rs = avgLoss === 0 ? 100 : avgGain / avgLoss
        const rsi = 100 - (100 / (1 + rs))
        rsiData.push(rsi)
      }
    }
  }

  // 计算BOLL (Bollinger Bands)
  for (let i = 0; i < klines.value.length; i++) {
    if (i < bollPeriod - 1) {
      bollMiddleData.push(klines.value[i].close)
      bollUpperData.push(klines.value[i].close)
      bollLowerData.push(klines.value[i].close)
    } else {
      // 计算中轨（MA20）
      const slice = klines.value.slice(i - bollPeriod + 1, i + 1)
      const ma = slice.reduce((sum, k) => sum + k.close, 0) / bollPeriod
      bollMiddleData.push(ma)

      // 计算标准差
      const variance = slice.reduce((sum, k) => sum + Math.pow(k.close - ma, 2), 0) / bollPeriod
      const stdDev = Math.sqrt(variance)

      // 上轨和下轨（MA ± 2倍标准差）
      bollUpperData.push(ma + 2 * stdDev)
      bollLowerData.push(ma - 2 * stdDev)
    }
  }

  const xAxisData = klines.value.map(k =>
    new Date(k.open_time).toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  )

  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    animation: false,
    grid: [
      {
        left: '8%',
        right: '8%',
        top: '8%',
        height: '50%',
        backgroundColor: 'rgba(15, 20, 35, 0.3)',
        borderColor: 'rgba(59, 130, 246, 0.1)',
        borderWidth: 1,
        show: true
      },
      {
        left: '8%',
        right: '8%',
        top: '62%',
        height: '15%',
        backgroundColor: 'rgba(15, 20, 35, 0.2)',
        borderColor: 'rgba(59, 130, 246, 0.1)',
        borderWidth: 1,
        show: true
      },
      {
        left: '8%',
        right: '8%',
        top: '81%',
        height: '15%',
        backgroundColor: 'rgba(15, 20, 35, 0.2)',
        borderColor: 'rgba(59, 130, 246, 0.1)',
        borderWidth: 1,
        show: true
      }
    ],
    xAxis: [
      {
        type: 'category',
        data: xAxisData,
        gridIndex: 0,
        boundaryGap: false,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      },
      {
        type: 'category',
        data: xAxisData,
        gridIndex: 1,
        boundaryGap: false,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      },
      {
        type: 'category',
        data: xAxisData,
        gridIndex: 2,
        boundaryGap: false,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        gridIndex: 0,
        scale: true,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10,
          formatter: (value: number) => value.toFixed(0)
        },
        splitLine: {
          show: true,
          lineStyle: {
            color: 'rgba(59, 130, 246, 0.08)',
            type: 'solid'
          }
        }
      },
      {
        type: 'value',
        gridIndex: 1,
        scale: true,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10
        },
        splitLine: {
          show: false
        }
      },
      {
        type: 'value',
        gridIndex: 2,
        scale: true,
        axisLine: {
          lineStyle: { color: 'var(--border-primary)' }
        },
        axisLabel: {
          color: 'var(--text-tertiary)',
          fontSize: 10,
          formatter: (value: number) => value.toFixed(4)
        },
        splitLine: {
          show: true,
          lineStyle: {
            color: 'rgba(59, 130, 246, 0.05)',
            type: 'solid'
          }
        }
      }
    ],
    series: []
  }

  // 基础系列：K线图、MA线、成交量
  const baseSeries: any[] = [
    {
      type: 'candlestick',
      name: 'Price',
      data: candleData,
      itemStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [{
            offset: 0, color: '#0ecb81'
          }, {
            offset: 1, color: '#00a86b'
          }]
        },
        color0: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [{
            offset: 0, color: '#f6465d'
          }, {
            offset: 1, color: '#d73950'
          }]
        },
        borderColor: '#0ecb81',
        borderColor0: '#f6465d',
        borderWidth: 1
      },
      xAxisIndex: 0,
      yAxisIndex: 0
    },
    {
      type: 'line',
      name: 'MA5',
      data: ma5Data,
      smooth: true,
      lineStyle: {
        color: '#ffd700',
        width: 2,
        opacity: 0.9
      },
      symbol: 'none',
      xAxisIndex: 0,
      yAxisIndex: 0,
      z: 2
    },
    {
      type: 'line',
      name: 'MA20',
      data: ma20Data,
      smooth: true,
      lineStyle: {
        color: '#4a90e2',
        width: 2,
        opacity: 0.8
      },
      symbol: 'none',
      xAxisIndex: 0,
      yAxisIndex: 0,
      z: 2
    },
    {
      type: 'bar',
      name: 'Volume',
      data: volumeData.map((volume, index) => ({
        value: volume,
        itemStyle: {
          color: candleData[index][1] >= candleData[index][0] ? {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#0ecb81'
            }, {
              offset: 1, color: '#00a86b'
            }]
          } : {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#f6465d'
            }, {
              offset: 1, color: '#d73950'
            }]
          },
          opacity: 0.8
        }
      })),
      xAxisIndex: 1,
      yAxisIndex: 1,
      barWidth: '60%'
    }
  ]

  // 根据选择的指标添加对应的系列
  let indicatorSeries: any[] = []

  if (currentIndicator.value === 'MACD') {
    indicatorSeries = [
      // MACD线
      {
        type: 'line',
        name: 'MACD',
        data: macdLineData,
        smooth: true,
        lineStyle: {
          color: '#ff6b6b',
          width: 2,
          opacity: 0.9
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 2
      },
      // 信号线
      {
        type: 'line',
        name: 'Signal',
        data: signalLineData,
        smooth: true,
        lineStyle: {
          color: '#4a90e2',
          width: 2,
          opacity: 0.9
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 2
      },
      // MACD柱状图
      {
        type: 'bar',
        name: 'Histogram',
        data: macdHistogramData.map((value) => ({
          value: value,
          itemStyle: {
            color: value >= 0 ? {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [{
                offset: 0, color: '#0ecb81'
              }, {
                offset: 1, color: '#00a86b'
              }]
            } : {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [{
                offset: 0, color: '#f6465d'
              }, {
                offset: 1, color: '#d73950'
              }]
            },
            opacity: 0.8
          }
        })),
        xAxisIndex: 2,
        yAxisIndex: 2,
        barWidth: '40%',
        z: 1
      }
    ]
  } else if (currentIndicator.value === 'RSI') {
    indicatorSeries = [
      // RSI线
      {
        type: 'line',
        name: 'RSI',
        data: rsiData,
        smooth: true,
        lineStyle: {
          color: '#9333ea',
          width: 2,
          opacity: 0.9
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 2
      },
      // 超买线 (70)
      {
        type: 'line',
        name: 'Overbought',
        data: new Array(rsiData.length).fill(70),
        lineStyle: {
          color: '#f6465d',
          width: 1,
          opacity: 0.5,
          type: 'dashed'
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 1
      },
      // 超卖线 (30)
      {
        type: 'line',
        name: 'Oversold',
        data: new Array(rsiData.length).fill(30),
        lineStyle: {
          color: '#0ecb81',
          width: 1,
          opacity: 0.5,
          type: 'dashed'
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 1
      },
      // 中线 (50)
      {
        type: 'line',
        name: 'Middle',
        data: new Array(rsiData.length).fill(50),
        lineStyle: {
          color: '#6b7280',
          width: 1,
          opacity: 0.3,
          type: 'dotted'
        },
        symbol: 'none',
        xAxisIndex: 2,
        yAxisIndex: 2,
        z: 0
      }
    ]
  } else if (currentIndicator.value === 'BOLL') {
    // 在主图上显示布林带
    baseSeries.push(
      {
        type: 'line',
        name: 'BOLL Upper',
        data: bollUpperData,
        smooth: true,
        lineStyle: {
          color: '#f6465d',
          width: 1.5,
          opacity: 0.7
        },
        symbol: 'none',
        xAxisIndex: 0,
        yAxisIndex: 0,
        z: 1
      },
      {
        type: 'line',
        name: 'BOLL Middle',
        data: bollMiddleData,
        smooth: true,
        lineStyle: {
          color: '#9333ea',
          width: 2,
          opacity: 0.8
        },
        symbol: 'none',
        xAxisIndex: 0,
        yAxisIndex: 0,
        z: 1
      },
      {
        type: 'line',
        name: 'BOLL Lower',
        data: bollLowerData,
        smooth: true,
        lineStyle: {
          color: '#0ecb81',
          width: 1.5,
          opacity: 0.7
        },
        symbol: 'none',
        xAxisIndex: 0,
        yAxisIndex: 0,
        z: 1
      }
    )
  }

  // 合并系列
  option.series = [...baseSeries, ...indicatorSeries]

  // 设置tooltip和dataZoom
  option.tooltip = {
    trigger: 'axis',
    axisPointer: {
      type: 'cross',
      lineStyle: {
        color: 'rgba(59, 130, 246, 0.6)',
        width: 1,
        type: 'dashed'
      }
    },
    backgroundColor: 'rgba(15, 20, 35, 0.95)',
    borderColor: 'rgba(59, 130, 246, 0.3)',
    borderWidth: 1,
    textStyle: {
      color: '#ffffff',
      fontSize: 12
    },
    extraCssText: 'box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);',
    formatter: function (params: any) {
      if (!params || params.length === 0) return ''

      const candlestick = params[0]
      const ma5 = params[1]
      const ma20 = params[2]
      const volume = params[3]

      let html = `
        <div style="padding: 8px;">
          <div style="color: var(--text-secondary); font-size: 12px; margin-bottom: 4px;">${candlestick?.axisValueLabel || ''}</div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>开盘:</span>
            <span style="color: var(--text-primary);">${candlestick?.data?.[1]?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>收盘:</span>
            <span style="color: ${(candlestick?.data?.[1] || 0) >= (candlestick?.data?.[0] || 0) ? 'var(--color-buy)' : 'var(--color-sell)'}">${candlestick?.data?.[2]?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>最高:</span>
            <span style="color: var(--text-primary);">${candlestick?.data?.[3]?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>最低:</span>
            <span style="color: var(--text-primary);">${candlestick?.data?.[4]?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>MA5:</span>
            <span style="color: var(--color-warning);">${ma5?.data?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>MA20:</span>
            <span style="color: var(--color-primary);">${ma20?.data?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>成交量:</span>
            <span style="color: var(--text-secondary);">${volume?.data?.toFixed(4) || '0.00'}</span>
          </div>`

      // 根据当前指标显示不同的数据
      if (currentIndicator.value === 'MACD' && params.length > 4) {
        const macd = params[4]
        const signal = params[5]
        const histogram = params[6]
        html += `
          <div style="border-top: 1px solid rgba(255,255,255,0.1); margin: 4px 0;"></div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>MACD:</span>
            <span style="color: #ff6b6b;">${macd?.data?.toFixed(4) || '0.0000'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>Signal:</span>
            <span style="color: #4a90e2;">${signal?.data?.toFixed(4) || '0.0000'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>Histogram:</span>
            <span style="color: ${(histogram?.data || 0) >= 0 ? '#0ecb81' : '#f6465d'};">${histogram?.data?.toFixed(4) || '0.0000'}</span>
          </div>`
      } else if (currentIndicator.value === 'RSI' && params.length > 4) {
        const rsi = params[4]
        html += `
          <div style="border-top: 1px solid rgba(255,255,255,0.1); margin: 4px 0;"></div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>RSI:</span>
            <span style="color: #9333ea;">${rsi?.data?.toFixed(2) || '0.00'}</span>
          </div>`
      } else if (currentIndicator.value === 'BOLL' && params.length > 4) {
        const bollUpper = params[params.length - 3]
        const bollMiddle = params[params.length - 2]
        const bollLower = params[params.length - 1]
        html += `
          <div style="border-top: 1px solid rgba(255,255,255,0.1); margin: 4px 0;"></div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>BOLL Upper:</span>
            <span style="color: #f6465d;">${bollUpper?.data?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>BOLL Middle:</span>
            <span style="color: #9333ea;">${bollMiddle?.data?.toFixed(2) || '0.00'}</span>
          </div>
          <div style="display: flex; justify-content: space-between; margin: 2px 0;">
            <span>BOLL Lower:</span>
            <span style="color: #0ecb81;">${bollLower?.data?.toFixed(2) || '0.00'}</span>
          </div>`
      }

      html += `</div>`
      return html
    }
  }

  option.dataZoom = [
    {
      type: 'inside',
      xAxisIndex: [0, 1, 2],
      start: 50,
      end: 100
    }
  ]

  chart.setOption(option)
}

/**
 * 交易对变更
 */
const onPairChange = () => {
  loadTicker()
  loadKlines()
  subscribeToMarket()
  generateMockTrades()
}

/**
 * 订阅市场数据（WebSocket）
 */
const subscribeToMarket = () => {
  // 关闭之前的连接
  if (websocket) {
    websocket.close()
  }

  // 建立WebSocket连接
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const wsUrl = `${protocol}//${window.location.host}/ws/market`

  try {
    websocket = new WebSocket(wsUrl)

    websocket.onopen = () => {
      console.log('WebSocket connected')
      // 订阅该交易对的行情
      websocket?.send(JSON.stringify({
        action: 'subscribe',
        channel: 'ticker',
        trading_pair_id: selectedPairId.value
      }))
    }

    websocket.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        if (message.action === 'update' && message.channel === 'ticker') {
          ticker.value = message.data
        }
      } catch (error) {
        console.error('Error processing WebSocket message:', error)
      }
    }

    websocket.onerror = (error) => {
      console.error('WebSocket error:', error)
    }

    websocket.onclose = () => {
      console.log('WebSocket disconnected')
    }
  } catch (error) {
    console.error('Failed to connect WebSocket:', error)
  }
}

/**
 * 格式化时间
 */
const formatTime = (timestamp: number) => {
  return new Date(timestamp).toLocaleTimeString('zh-CN', {
    hour12: false,
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

/**
 * 窗口大小变化时重新渲染图表
 */
const handleResize = () => {
  if (chart) {
    chart.resize()
  }
}

/**
 * 生命周期钩子
 */
onMounted(async () => {
  await loadTicker()
  await loadKlines()
  generateMockTrades()
  subscribeToMarket()

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)

  // 模拟实时价格更新
  setInterval(() => {
    if (ticker.value) {
      const change = (Math.random() - 0.5) * 10
      ticker.value.last_price += change
      ticker.value.change_24h += (Math.random() - 0.5) * 0.1

      // 更新买卖价
      ticker.value.bid_price = ticker.value.last_price - 0.5
      ticker.value.ask_price = ticker.value.last_price + 0.5

      // 随机更新订单簿
      if (Math.random() > 0.7) {
        const randomIndex = Math.floor(Math.random() * buyOrders.value.length)
        buyOrders.value[randomIndex].price += (Math.random() - 0.5) * 2

        const sellRandomIndex = Math.floor(Math.random() * sellOrders.value.length)
        sellOrders.value[sellRandomIndex].price += (Math.random() - 0.5) * 2
      }

      // 随机添加新交易
      if (Math.random() > 0.8) {
        const newTrade: Trade = {
          id: Date.now(),
          order_id: Math.floor(Math.random() * 1000) + 1,
          trading_pair_id: selectedPairId.value,
          symbol: 'BTC/USDT',
          side: Math.random() > 0.5 ? 'BUY' : 'SELL',
          price: ticker.value.last_price,
          amount: Math.random() * 2 + 0.1,
          fee: ticker.value.last_price * (Math.random() * 2 + 0.1) * 0.001,
          maker_user_id: 1,
          taker_user_id: 2,
          created_at: Date.now()
        }
        recentTrades.value.unshift(newTrade)
        if (recentTrades.value.length > 20) {
          recentTrades.value = recentTrades.value.slice(0, 20)
        }
      }
    }
  }, 2000)
})

onUnmounted(() => {
  if (websocket) {
    websocket.close()
  }
  if (chart) {
    chart.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.market-page {
  min-height: 100vh;
  background: var(--bg-primary);
  padding: 20px;
}

.market-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.market-header {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 24px;

  .trading-pair-selector {
    .selector-label {
      display: block;
      margin-bottom: 8px;
      color: var(--text-secondary);
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    ::v-deep .pair-select {
      width: 180px;

      .el-input__inner {
        background: var(--input-bg);
        color: var(--text-primary);
        border: 1px solid var(--input-border);

        &:hover,
        &:focus {
          border-color: var(--input-focus);
        }
      }
    }
  }

  .ticker-info {
    display: flex;
    gap: 32px;
    flex: 1;

    .info-item {
      display: flex;
      flex-direction: column;
      gap: 6px;

      .label {
        font-size: 12px;
        color: var(--text-tertiary);
        text-transform: uppercase;
        letter-spacing: 0.5px;
        font-weight: 600;
      }

      .value {
        font-size: 20px;
        font-weight: 700;
        font-variant-numeric: tabular-nums;
        color: var(--text-primary);

        &.text-buy {
          color: var(--color-buy);
        }

        &.text-sell {
          color: var(--color-sell);
        }
      }
    }
  }
}

.content-area {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 16px;

  .timeframe-selector {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 16px;

    ::v-deep .timeframe-group {
      display: flex;
      gap: 4px;

      .timeframe-btn {
        background: var(--bg-secondary);
        color: var(--text-secondary);
        border: 1px solid var(--border-primary);
        font-size: 12px;
        font-weight: 600;
        padding: 6px 12px;

        &.active {
          background: var(--color-primary);
          color: var(--text-inverse);
          border-color: var(--color-primary);
        }

        &:hover:not(.active) {
          background: var(--hover-bg);
          color: var(--text-primary);
        }
      }
    }
  }

  .chart-container {
    width: 100%;
    height: 500px;
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    position: relative;

    .chart-loading {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      color: var(--text-tertiary);

      .el-icon {
        font-size: 24px;
      }
    }
  }
}

.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-book-panel {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 20px;
  height: 450px;
  display: flex;
  flex-direction: column;

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      margin: 0;
      font-size: 14px;
      color: var(--text-primary);
      font-weight: 600;
    }

    .spread-badge {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 6px 12px;
      background: var(--bg-secondary);
      border-radius: 6px;

      .spread-label {
        font-size: 11px;
        color: var(--text-tertiary);
        font-weight: 600;
      }

      .spread-value {
        font-size: 12px;
        color: var(--text-primary);
        font-weight: 600;
        font-family: 'Monaco', 'Courier New', monospace;
      }
    }
  }

  .order-book-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12px;
    overflow: hidden;
  }

  .sell-orders,
  .buy-orders {
    flex: 1;
    overflow: hidden;

    .order-header {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr;
      gap: 8px;
      padding: 8px;
      background: var(--table-header-bg);
      border-radius: 4px;
      margin-bottom: 4px;
      font-size: 11px;
      color: var(--text-tertiary);
      font-weight: 600;
    }

    .order-row {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr;
      gap: 8px;
      padding: 6px 8px;
      position: relative;
      font-size: 12px;
      font-family: 'Monaco', 'Courier New', monospace;
      font-variant-numeric: tabular-nums;
      transition: background 0.2s ease;

      &:hover {
        background: var(--table-row-hover);
      }

      .price {
        font-weight: 600;

        &.text-buy {
          color: var(--color-buy);
        }

        &.text-sell {
          color: var(--color-sell);
        }
      }

      .amount,
      .total {
        color: var(--text-secondary);
      }

      .depth-bar {
        position: absolute;
        top: 0;
        left: 0;
        height: 100%;
        opacity: 0.1;
        pointer-events: none;
        z-index: 0;

        &.buy-depth {
          background: var(--color-buy);
        }

        &.sell-depth {
          background: var(--color-sell);
        }
      }

      > span {
        position: relative;
        z-index: 1;
      }
    }
  }

  .divider {
    padding: 8px;
    background: var(--bg-secondary);
    border-radius: 6px;
    text-align: center;

    .mid-price {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      font-size: 12px;
      font-family: 'Monaco', 'Courier New', monospace;
      font-variant-numeric: tabular-nums;

      .bid-price {
        color: var(--color-buy);
        font-weight: 600;
      }

      .ask-price {
        color: var(--color-sell);
        font-weight: 600;
      }

      .separator {
        color: var(--text-tertiary);
      }
    }
  }
}

.recent-trades-panel {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 20px;
  flex: 1;

  .panel-header {
    margin-bottom: 16px;

    h3 {
      margin: 0;
      font-size: 14px;
      color: var(--text-primary);
      font-weight: 600;
    }
  }

  .trades-table {
    height: calc(100% - 40px);
    display: flex;
    flex-direction: column;

    .trades-header {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr 1fr;
      gap: 8px;
      padding: 8px;
      background: var(--table-header-bg);
      border-radius: 4px;
      font-size: 11px;
      color: var(--text-tertiary);
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    .trades-body {
      flex: 1;
      overflow-y: auto;

      .trade-row {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr 1fr;
        gap: 8px;
        padding: 8px;
        font-size: 12px;
        font-family: 'Monaco', 'Courier New', monospace;
        font-variant-numeric: tabular-nums;
        transition: background 0.2s ease;
        border-bottom: 1px solid var(--border-secondary);

        &:hover {
          background: var(--table-row-hover);
        }

        .time {
          color: var(--text-tertiary);
          font-size: 11px;
        }

        .side {
          font-size: 11px;
          padding: 2px 6px;
          border-radius: 4px;
          text-align: center;
          font-weight: 600;

          &.buy-side {
            background: rgba(0, 212, 170, 0.2);
            color: var(--color-buy);
          }

          &.sell-side {
            background: rgba(255, 107, 107, 0.2);
            color: var(--color-sell);
          }
        }

        .price {
          font-weight: 600;

          &.text-buy {
            color: var(--color-buy);
          }

          &.text-sell {
            color: var(--color-sell);
          }
        }

        .amount {
          color: var(--text-secondary);
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .content-area {
    grid-template-columns: 1fr;
  }

  .market-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;

    .ticker-info {
      flex-direction: column;
      width: 100%;
      gap: 16px;

      .info-item {
        flex-direction: row;
        justify-content: space-between;
        align-items: center;

        .value {
          font-size: 18px;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .market-page {
    padding: 12px;
  }

  .market-header {
    padding: 16px;

    .ticker-info {
      .info-item {
        .value {
          font-size: 16px;
        }
      }
    }
  }

  .content-area {
    gap: 12px;
  }

  .left-section {
    .timeframe-selector {
      padding: 12px;

      ::v-deep .timeframe-group {
        flex-wrap: wrap;
        gap: 4px;

        .timeframe-btn {
          flex: 1;
          min-width: 0;
          font-size: 11px;
          padding: 4px 8px;
        }
      }
    }

    .chart-container {
      height: 350px;
    }
  }

  .order-book-panel {
    height: 380px;
    padding: 16px;

    .order-book-content {
      .sell-orders,
      .buy-orders {
        .order-header,
        .order-row {
          grid-template-columns: 1fr 1fr;

          .total {
            display: none;
          }
        }
      }
    }
  }

  .recent-trades-panel {
    padding: 16px;

    .trades-table {
      .trades-header,
      .trade-row {
        grid-template-columns: 1fr 1fr 1fr;

        .time,
        .amount {
          display: none;
        }
      }
    }
  }
}
</style>