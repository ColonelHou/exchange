<template>
  <div class="trades-page">
    <div class="trades-container">
      <!-- 顶部统计卡片 -->
      <div class="stats-section">
        <div class="stats-header">
          <h2>成交统计</h2>
          <div class="refresh-actions">
            <el-button type="primary" size="small" @click="handleRefresh" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
            <el-button size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出记录
            </el-button>
          </div>
        </div>
        <div class="stats-cards">
          <div class="stat-card total">
            <div class="card-icon">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">总成交笔数</div>
              <div class="stat-value">{{ stats.totalTrades }}</div>
              <div class="stat-change positive">
                <el-icon><TrendCharts /></el-icon>
                +15.3%
              </div>
            </div>
          </div>
          <div class="stat-card volume">
            <div class="card-icon">
              <el-icon><Odometer /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">总成交额 (USDT)</div>
              <div class="stat-value">{{ formatNumber(stats.totalVolume) }}</div>
              <div class="stat-change positive">
                <el-icon><TrendCharts /></el-icon>
                +22.8%
              </div>
            </div>
          </div>
          <div class="stat-card buy">
            <div class="card-icon success">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">买入笔数</div>
              <div class="stat-value">{{ stats.buyTrades }}</div>
              <div class="stat-change">
                占比: {{ ((stats.buyTrades / (stats.totalTrades || 1)) * 100).toFixed(1) }}%
              </div>
            </div>
          </div>
          <div class="stat-card sell">
            <div class="card-icon danger">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">卖出笔数</div>
              <div class="stat-value">{{ stats.sellTrades }}</div>
              <div class="stat-change">
                占比: {{ ((stats.sellTrades / (stats.totalTrades || 1)) * 100).toFixed(1) }}%
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 筛选和操作区域 -->
      <div class="filter-section">
        <div class="filter-controls">
          <div class="filter-group">
            <label class="filter-label">交易方向</label>
            <el-select
              v-model="filterSide"
              placeholder="全部方向"
              clearable
              @change="handleFilterChange"
              class="filter-select"
            >
              <el-option label="全部方向" value="" />
              <el-option label="买入" value="BUY" />
              <el-option label="卖出" value="SELL" />
            </el-select>
          </div>

          <div class="filter-group">
            <label class="filter-label">交易对</label>
            <el-select
              v-model="filterPair"
              placeholder="全部交易对"
              clearable
              @change="handleFilterChange"
              class="filter-select"
            >
              <el-option label="全部交易对" value="" />
              <el-option label="BTC/USDT" value="BTC/USDT" />
              <el-option label="ETH/USDT" value="ETH/USDT" />
              <el-option label="BTC/USDC" value="BTC/USDC" />
              <el-option label="ETH/USDC" value="ETH/USDC" />
            </el-select>
          </div>

          <div class="filter-group">
            <label class="filter-label">日期范围</label>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="handleFilterChange"
              class="filter-date"
            />
          </div>

          <div class="filter-group">
            <label class="filter-label">搜索</label>
            <el-input
              v-model="searchQuery"
              placeholder="订单ID / 成交ID"
              clearable
              @input="handleSearch"
              class="filter-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>
      </div>

      <!-- 成交列表 -->
      <div class="trades-list">
        <div class="list-header">
          <h3>成交记录</h3>
          <div class="view-toggle">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button value="all">全部记录</el-radio-button>
              <el-radio-button value="today">今日成交</el-radio-button>
              <el-radio-button value="week">本周成交</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <el-table
          :data="filteredTrades"
          v-loading="loading"
          stripe
          border
          class="trades-table"
          @sort-change="handleSortChange"
        >
          <el-table-column prop="tradeId" label="成交ID" width="140" sortable>
            <template #default="{ row }">
              <span class="trade-id">{{ row.tradeId }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="orderId" label="订单ID" width="140">
            <template #default="{ row }">
              <el-link type="primary" @click="viewOrderDetails(row.orderId)">
                {{ row.orderId }}
              </el-link>
            </template>
          </el-table-column>

          <el-table-column prop="symbol" label="交易对" width="120">
            <template #default="{ row }">
              <div class="symbol-cell">
                <span class="symbol-name">{{ row.symbol }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="side" label="方向" width="100">
            <template #default="{ row }">
              <el-tag :type="row.side === 'BUY' ? 'success' : 'danger'" size="small">
                {{ row.side === 'BUY' ? '买入' : '卖出' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="price" label="成交价格" width="140" align="right" sortable>
            <template #default="{ row }">
              <span class="price-value">{{ formatPrice(row.price) }}</span>
              <span class="price-unit">USDT</span>
            </template>
          </el-table-column>

          <el-table-column prop="amount" label="成交数量" width="140" align="right" sortable>
            <template #default="{ row }">
              <span class="amount-value">{{ formatAmount(row.amount) }}</span>
              <span class="amount-unit">{{ getBaseCurrency(row.symbol) }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="total" label="成交总额" width="160" align="right" sortable>
            <template #default="{ row }">
              <span class="total-value">{{ formatTotal(row.price * row.amount) }}</span>
              <span class="total-unit">USDT</span>
            </template>
          </el-table-column>

          <el-table-column prop="fee" label="手续费" width="120" align="right">
            <template #default="{ row }">
              <span class="fee-value">{{ formatFee(row.fee) }}</span>
              <span class="fee-unit">{{ row.feeCurrency }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="role" label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="row.role === 'MAKER' ? 'info' : 'warning'" size="small">
                {{ row.role === 'MAKER' ? 'Maker' : 'Taker' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="成交时间" width="180" sortable>
            <template #default="{ row }">
              <div class="time-cell">
                <div>{{ formatDate(row.createdAt) }}</div>
                <div class="time-detail">{{ formatTime(row.createdAt) }}</div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewTradeDetails(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-section">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="totalTrades"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- 成交详情对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="成交详情"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedTrade" class="trade-details">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">成交ID:</span>
              <span class="detail-value">{{ selectedTrade.tradeId }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">订单ID:</span>
              <span class="detail-value">{{ selectedTrade.orderId }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">交易对:</span>
              <span class="detail-value">{{ selectedTrade.symbol }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">方向:</span>
              <el-tag :type="selectedTrade.side === 'BUY' ? 'success' : 'danger'" size="small">
                {{ selectedTrade.side === 'BUY' ? '买入' : '卖出' }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>成交信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">成交价格:</span>
              <span class="detail-value highlight">{{ formatPrice(selectedTrade.price) }} USDT</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">成交数量:</span>
              <span class="detail-value">{{ formatAmount(selectedTrade.amount) }} {{ getBaseCurrency(selectedTrade.symbol) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">成交总额:</span>
              <span class="detail-value highlight">{{ formatTotal(selectedTrade.price * selectedTrade.amount) }} USDT</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">手续费:</span>
              <span class="detail-value">{{ formatFee(selectedTrade.fee) }} {{ selectedTrade.feeCurrency }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">角色:</span>
              <el-tag :type="selectedTrade.role === 'MAKER' ? 'info' : 'warning'" size="small">
                {{ selectedTrade.role === 'MAKER' ? 'Maker' : 'Taker' }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="detail-label">成交时间:</span>
              <span class="detail-value">{{ formatDateTime(selectedTrade.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>净收益计算</h4>
          <div class="detail-grid">
            <div class="detail-item full-width">
              <span class="detail-label">成交金额:</span>
              <span class="detail-value">{{ formatTotal(selectedTrade.price * selectedTrade.amount) }} USDT</span>
            </div>
            <div class="detail-item full-width">
              <span class="detail-label">扣除手续费:</span>
              <span class="detail-value fee-deduction">-{{ formatFee(selectedTrade.fee) }} {{ selectedTrade.feeCurrency }}</span>
            </div>
            <div class="detail-item full-width highlight-box">
              <span class="detail-label">实际{{ selectedTrade.side === 'BUY' ? '支付' : '收到' }}:</span>
              <span class="detail-value final-amount">
                {{ calculateNetAmount(selectedTrade) }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailsDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="viewOrderDetails(selectedTrade?.orderId)">
          查看订单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Download,
  Search,
  DataAnalysis,
  Odometer,
  TrendCharts
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()

// 数据定义
interface Trade {
  tradeId: string
  orderId: string
  symbol: string
  side: 'BUY' | 'SELL'
  price: number
  amount: number
  fee: number
  feeCurrency: string
  role: 'MAKER' | 'TAKER'
  createdAt: string
}

// 状态
const loading = ref(false)
const trades = ref<Trade[]>([])
const stats = ref({
  totalTrades: 0,
  totalVolume: 0,
  buyTrades: 0,
  sellTrades: 0
})

// 筛选条件
const filterSide = ref('')
const filterPair = ref('')
const dateRange = ref<[Date, Date] | null>(null)
const searchQuery = ref('')
const viewMode = ref('all')

// 分页
const currentPage = ref(1)
const pageSize = ref(20)
const totalTrades = ref(0)

// 详情对话框
const detailsDialogVisible = ref(false)
const selectedTrade = ref<Trade | null>(null)

// 计算属性 - 筛选后的交易
const filteredTrades = computed(() => {
  let result = trades.value

  // 按方向筛选
  if (filterSide.value) {
    result = result.filter(t => t.side === filterSide.value)
  }

  // 按交易对筛选
  if (filterPair.value) {
    result = result.filter(t => t.symbol === filterPair.value)
  }

  // 按日期范围筛选
  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    result = result.filter(t => {
      const tradeDate = new Date(t.createdAt)
      return tradeDate >= start && tradeDate <= end
    })
  }

  // 按搜索查询筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(t =>
      t.tradeId.toLowerCase().includes(query) ||
      t.orderId.toLowerCase().includes(query)
    )
  }

  // 按视图模式筛选
  const now = dayjs()
  if (viewMode.value === 'today') {
    result = result.filter(t => dayjs(t.createdAt).isSame(now, 'day'))
  } else if (viewMode.value === 'week') {
    result = result.filter(t => dayjs(t.createdAt).isAfter(now.subtract(7, 'day')))
  }

  return result
})

// 生成模拟数据
const generateMockTrades = (): Trade[] => {
  const mockTrades: Trade[] = []
  const symbols = ['BTC/USDT', 'ETH/USDT', 'BTC/USDC', 'ETH/USDC']
  const sides: ('BUY' | 'SELL')[] = ['BUY', 'SELL']
  const roles: ('MAKER' | 'TAKER')[] = ['MAKER', 'TAKER']

  for (let i = 0; i < 50; i++) {
    const symbol = symbols[Math.floor(Math.random() * symbols.length)]
    const side = sides[Math.floor(Math.random() * sides.length)]
    const role = roles[Math.floor(Math.random() * roles.length)]
    const price = symbol.startsWith('BTC')
      ? 30000 + Math.random() * 10000
      : 1500 + Math.random() * 500
    const amount = Math.random() * 2
    const fee = price * amount * 0.001 // 0.1% fee

    mockTrades.push({
      tradeId: `T${Date.now()}-${i}`,
      orderId: `O${Date.now()}-${i}`,
      symbol,
      side,
      price,
      amount,
      fee,
      feeCurrency: 'USDT',
      role,
      createdAt: dayjs().subtract(Math.floor(Math.random() * 30), 'day').toISOString()
    })
  }

  return mockTrades.sort((a, b) =>
    new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
  )
}

// 加载交易数据
const loadTrades = async () => {
  loading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    trades.value = generateMockTrades()
    totalTrades.value = trades.value.length

    // 计算统计数据
    stats.value = {
      totalTrades: trades.value.length,
      totalVolume: trades.value.reduce((sum, t) => sum + (t.price * t.amount), 0),
      buyTrades: trades.value.filter(t => t.side === 'BUY').length,
      sellTrades: trades.value.filter(t => t.side === 'SELL').length
    }
  } catch (error) {
    ElMessage.error('加载成交记录失败')
  } finally {
    loading.value = false
  }
}

// 事件处理
const handleRefresh = () => {
  loadTrades()
}

const handleFilterChange = () => {
  currentPage.value = 1
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleSortChange = () => {
  // 排序逻辑
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
}

const handlePageChange = (page: number) => {
  currentPage.value = page
}

const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

const viewTradeDetails = (trade: Trade) => {
  selectedTrade.value = trade
  detailsDialogVisible.value = true
}

const viewOrderDetails = (orderId?: string) => {
  if (orderId) {
    router.push(`/orders?id=${orderId}`)
  }
}

// 格式化函数
const formatNumber = (num: number): string => {
  return num.toLocaleString('en-US', { maximumFractionDigits: 2 })
}

const formatPrice = (price: number): string => {
  return price.toFixed(2)
}

const formatAmount = (amount: number): string => {
  return amount.toFixed(8)
}

const formatTotal = (total: number): string => {
  return total.toFixed(2)
}

const formatFee = (fee: number): string => {
  return fee.toFixed(8)
}

const formatDate = (dateStr: string): string => {
  return dayjs(dateStr).format('YYYY-MM-DD')
}

const formatTime = (dateStr: string): string => {
  return dayjs(dateStr).format('HH:mm:ss')
}

const formatDateTime = (dateStr: string): string => {
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm:ss')
}

const getBaseCurrency = (symbol: string): string => {
  return symbol.split('/')[0]
}

const calculateNetAmount = (trade: Trade): string => {
  const gross = trade.price * trade.amount
  const net = trade.side === 'BUY'
    ? gross + trade.fee
    : gross - trade.fee
  return `${net.toFixed(2)} USDT`
}

// 生命周期
onMounted(() => {
  loadTrades()
})
</script>

<style scoped lang="scss">
.trades-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f1419 0%, #1a1f2e 100%);
  padding: 20px;
}

.trades-container {
  max-width: 1600px;
  margin: 0 auto;
}

// 统计卡片
.stats-section {
  margin-bottom: 24px;

  .stats-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h2 {
      color: #fff;
      font-size: 24px;
      font-weight: 600;
      margin: 0;
    }

    .refresh-actions {
      display: flex;
      gap: 12px;
    }
  }

  .stats-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
    gap: 16px;
  }

  .stat-card {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(59, 130, 246, 0.2);
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    transition: all 0.3s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.08);
      transform: translateY(-2px);
      box-shadow: 0 8px 16px rgba(0, 0, 0, 0.3);
    }

    .card-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
      color: #fff;

      &.success {
        background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      }

      &.danger {
        background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
      }
    }

    .card-content {
      flex: 1;

      .stat-label {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.6);
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: #fff;
        margin-bottom: 4px;
      }

      .stat-change {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
        display: flex;
        align-items: center;
        gap: 4px;

        &.positive {
          color: #10b981;
        }

        &.negative {
          color: #ef4444;
        }
      }
    }
  }
}

// 筛选区域
.filter-section {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(59, 130, 246, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;

  .filter-controls {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;

    .filter-group {
      .filter-label {
        display: block;
        font-size: 13px;
        color: rgba(255, 255, 255, 0.7);
        margin-bottom: 8px;
      }

      .filter-select,
      .filter-date,
      .filter-input {
        width: 100%;
      }
    }
  }
}

// 交易列表
.trades-list {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(59, 130, 246, 0.2);
  border-radius: 12px;
  padding: 20px;

  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }
  }

  .trades-table {
    .trade-id {
      font-family: 'Monaco', 'Courier New', monospace;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.8);
    }

    .symbol-cell {
      .symbol-name {
        font-weight: 600;
        color: #3b82f6;
      }
    }

    .price-value,
    .amount-value,
    .total-value,
    .fee-value {
      font-family: 'Monaco', 'Courier New', monospace;
      font-weight: 600;
      color: #fff;
    }

    .price-unit,
    .amount-unit,
    .total-unit,
    .fee-unit {
      font-size: 11px;
      color: rgba(255, 255, 255, 0.5);
      margin-left: 4px;
    }

    .time-cell {
      .time-detail {
        font-size: 11px;
        color: rgba(255, 255, 255, 0.5);
        margin-top: 2px;
      }
    }
  }

  .pagination-section {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}

// 详情对话框
.trade-details {
  .detail-section {
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    h4 {
      color: #3b82f6;
      font-size: 14px;
      font-weight: 600;
      margin: 0 0 12px 0;
      padding-bottom: 8px;
      border-bottom: 1px solid rgba(59, 130, 246, 0.2);
    }

    .detail-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;

      .detail-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 8px 0;

        &.full-width {
          grid-column: 1 / -1;
        }

        &.highlight-box {
          background: rgba(59, 130, 246, 0.1);
          border: 1px solid rgba(59, 130, 246, 0.3);
          border-radius: 8px;
          padding: 12px;
          margin-top: 8px;
        }

        .detail-label {
          font-size: 13px;
          color: rgba(0, 0, 0, 0.6);
          font-weight: 500;
        }

        .detail-value {
          font-size: 14px;
          color: #000;
          font-weight: 600;

          &.highlight {
            color: #3b82f6;
            font-size: 16px;
          }

          &.fee-deduction {
            color: #ef4444;
          }

          &.final-amount {
            color: #10b981;
            font-size: 18px;
          }
        }
      }
    }
  }
}
</style>
