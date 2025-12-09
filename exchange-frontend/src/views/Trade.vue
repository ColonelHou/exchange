<template>
  <div class="trade-page">
    <div class="trade-container">
      <!-- 左侧：交易对选择和行情 -->
      <div class="left-panel">
        <div class="pair-selector">
          <label>{{ $t('trade.selectTradingPair') }}</label>
          <el-select v-model="selectedPairId" :placeholder="$t('trade.selectTradingPair')" @change="handlePairChange">
            <el-option label="BTC/USDT" :value="1" />
            <el-option label="ETH/USDT" :value="2" />
            <el-option label="BTC/USDC" :value="3" />
            <el-option label="ETH/USDC" :value="4" />
          </el-select>
        </div>

        <!-- 行情信息 -->
        <div class="price-info">
          <div class="price-card">
            <h3>{{ $t('trade.lastPrice') }}</h3>
            <div class="price">{{ currentPrice.toFixed(2) }}</div>
          </div>
          <div class="price-card">
            <h3>{{ $t('trade.high24h') }}</h3>
            <div class="price text-buy">{{ high24h.toFixed(2) }}</div>
          </div>
          <div class="price-card">
            <h3>{{ $t('trade.low24h') }}</h3>
            <div class="price text-sell">{{ low24h.toFixed(2) }}</div>
          </div>
          <div class="price-card">
            <h3>{{ $t('trade.change24h') }}</h3>
            <div class="price" :class="change24h >= 0 ? 'text-buy' : 'text-sell'">
              {{ change24h >= 0 ? '+' : '' }}{{ change24h.toFixed(2) }}%
            </div>
          </div>
        </div>

        <!-- 订单簿 -->
        <div class="order-book">
          <h3>{{ $t('trade.orderBook') }}</h3>
          <div class="order-book-content">
            <div class="sell-side">
              <h4>{{ $t('trade.sellOrders') }}</h4>
              <div class="order-book-table">
                <div class="table-header">
                  <span>价格(USDT)</span>
                  <span>数量(BTC)</span>
                  <span>累计</span>
                </div>
                <div v-for="(order, index) in sellOrders.slice().reverse()" :key="order.price" class="order-row sell-row">
                  <span class="price-cell text-sell">{{ order.price.toFixed(2) }}</span>
                  <span class="amount-cell">{{ order.amount.toFixed(6) }}</span>
                  <span class="total-cell">{{ (order.price * order.amount).toFixed(2) }}</span>
                  <div class="depth-bar sell-depth" :style="{ width: calculateDepthWidth(order.amount, 'sell') + '%' }"></div>
                </div>
              </div>
            </div>

            <div class="spread">
              <div class="spread-label">{{ $t('trade.spread') }}</div>
              <div class="spread-value">{{ spread }}</div>
            </div>

            <div class="buy-side">
              <h4>{{ $t('trade.buyOrders') }}</h4>
              <div class="order-book-table">
                <div class="table-header">
                  <span>价格(USDT)</span>
                  <span>数量(BTC)</span>
                  <span>累计</span>
                </div>
                <div v-for="order in buyOrders.slice(0, 8)" :key="order.price" class="order-row buy-row">
                  <span class="price-cell text-buy">{{ order.price.toFixed(2) }}</span>
                  <span class="amount-cell">{{ order.amount.toFixed(6) }}</span>
                  <span class="total-cell">{{ (order.price * order.amount).toFixed(2) }}</span>
                  <div class="depth-bar buy-depth" :style="{ width: calculateDepthWidth(order.amount, 'buy') + '%' }"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 最近成交 -->
        <div class="recent-trades">
          <h3>最近成交</h3>
          <div class="trades-list">
            <div class="trades-header">
              <span>时间</span>
              <span>价格</span>
              <span>数量</span>
              <span>方向</span>
            </div>
            <div v-for="trade in recentTrades" :key="trade.time" class="trade-row">
              <span class="time-cell">{{ formatTime(trade.time) }}</span>
              <span class="price-cell" :class="trade.side === 'BUY' ? 'text-buy' : 'text-sell'">
                {{ trade.price.toFixed(2) }}
              </span>
              <span class="amount-cell">{{ trade.amount.toFixed(6) }}</span>
              <span class="side-cell" :class="trade.side === 'BUY' ? 'buy-side' : 'sell-side'">
                {{ trade.side === 'BUY' ? '买' : '卖' }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：下单面板 -->
      <div class="right-panel">
        <div class="order-panel">
          <div class="order-type-switch">
            <el-button-group>
              <el-button
                :type="orderType === 'LIMIT' ? 'primary' : 'default'"
                @click="orderType = 'LIMIT'"
                class="order-type-btn"
                :class="{ active: orderType === 'LIMIT' }"
              >
                {{ $t('trade.limitOrder') }}
              </el-button>
              <el-button
                :type="orderType === 'MARKET' ? 'primary' : 'default'"
                @click="orderType = 'MARKET'"
                class="order-type-btn"
                :class="{ active: orderType === 'MARKET' }"
              >
                {{ $t('trade.marketOrder') }}
              </el-button>
            </el-button-group>
          </div>

          <div class="order-form">
            <div class="form-group">
              <label>{{ $t('trade.orderDirection') }}</label>
              <el-button-group class="side-group">
                <el-button
                  :type="side === 'BUY' ? 'success' : 'default'"
                  @click="side = 'BUY'"
                  class="side-btn buy-btn"
                  :class="{ active: side === 'BUY' }"
                >
                  {{ $t('trade.buy') }}
                </el-button>
                <el-button
                  :type="side === 'SELL' ? 'danger' : 'default'"
                  @click="side = 'SELL'"
                  class="side-btn sell-btn"
                  :class="{ active: side === 'SELL' }"
                >
                  {{ $t('trade.sell') }}
                </el-button>
              </el-button-group>
            </div>

            <div v-if="orderType === 'LIMIT'" class="form-group">
              <label>{{ $t('trade.priceLabel') }}</label>
              <el-input
                v-model.number="price"
                type="number"
                :placeholder="$t('trade.enterPrice')"
                step="0.01"
                clearable
                class="trade-input"
              />
            </div>

            <div class="form-group">
              <label>{{ $t('trade.amountLabel') }}</label>
              <el-input
                v-model.number="amount"
                type="number"
                :placeholder="$t('trade.enterAmount')"
                step="0.001"
                clearable
                class="trade-input"
              />
            </div>

            <!-- 快速金额选择 -->
            <div class="quick-amounts">
              <button
                v-for="percent in [25, 50, 75, 100]"
                :key="percent"
                class="quick-amount-btn"
                @click="setQuickAmount(percent)"
              >
                {{ percent }}%
              </button>
            </div>

            <div class="form-group total">
              <div class="total-label">
                <span>{{ $t('trade.total') }}</span>
                <span class="total-value" :class="side === 'BUY' ? 'text-buy' : 'text-sell'">
                  {{ calculateTotal().toFixed(2) }} USDT
                </span>
              </div>
              <el-progress
                :percentage="calculateProgress"
                :show-text="false"
                :color="side === 'BUY' ? 'var(--color-buy)' : 'var(--color-sell)'"
                class="total-progress"
              />
            </div>

            <el-button
              :type="side === 'BUY' ? 'success' : 'danger'"
              class="submit-btn"
              :class="side === 'BUY' ? 'buy-submit' : 'sell-submit'"
              @click="submitOrder"
              :loading="submitting"
              :disabled="submitting || !amount || (orderType === 'LIMIT' && !price)"
            >
              {{ side === 'BUY' ? $t('trade.submitBuy') : $t('trade.submitSell') }} {{ calculateTotal().toFixed(2) }} USDT
            </el-button>

            <!-- 订单确认消息 -->
            <div v-if="orderConfirm" class="order-confirm">
              <div class="confirm-header">
                <i class="el-icon-success"></i>
                <span>{{ $t('trade.orderSubmittedSuccessfully') }}</span>
              </div>
              <div class="confirm-details">
                <div class="detail-item">
                  <span>{{ $t('trade.orderId') }}:</span>
                  <span class="value">{{ orderConfirm.id }}</span>
                </div>
                <div class="detail-item">
                  <span>{{ $t('trade.status') }}:</span>
                  <span class="value">{{ orderConfirm.status }}</span>
                </div>
                <div class="detail-item">
                  <span>{{ $t('trade.amountLabel') }}:</span>
                  <span class="value">{{ orderConfirm.amount }}</span>
                </div>
              </div>
              <el-button text @click="orderConfirm = null">{{ $t('trade.close') }}</el-button>
            </div>
          </div>

          <!-- 活跃订单 -->
          <div class="active-orders">
            <div class="active-orders-header">
              <h3>{{ $t('trade.activeOrders') }}</h3>
              <el-tag type="info">{{ activeOrders.length }} {{ $t('trade.activeOrders') }}</el-tag>
            </div>
            <div class="orders-table-container">
              <table class="orders-table">
                <thead>
                  <tr>
                    <th>{{ $t('trade.side') }}</th>
                    <th>{{ $t('trade.price') }}</th>
                    <th>{{ $t('trade.amount') }}</th>
                    <th>{{ $t('trade.filled') }}</th>
                    <th>{{ $t('trade.status') }}</th>
                    <th>{{ $t('trade.action') }}</th>
                  </tr>
                </thead>
                <tbody v-if="activeOrders.length > 0">
                  <tr v-for="row in activeOrders" :key="row.id">
                    <td>
                      <el-tag :type="row.side === 'BUY' ? 'success' : 'danger'" size="small">
                        {{ row.side }}
                      </el-tag>
                    </td>
                    <td class="price-cell">{{ row.price?.toFixed(2) || '-' }}</td>
                    <td class="amount-cell">{{ row.amount?.toFixed(6) || '-' }}</td>
                    <td class="filled-cell">{{ row.filled_amount?.toFixed(6) || '0' }}</td>
                    <td>
                      <el-tag
                        :type="row.status === 'PENDING' ? 'info' : row.status === 'PARTIAL' ? 'warning' : 'success'"
                        size="small"
                      >
                        {{ row.status }}
                      </el-tag>
                    </td>
                    <td>
                      <el-button
                        v-if="row.status === 'PENDING' || row.status === 'PARTIAL'"
                        type="danger"
                        size="small"
                        @click="cancelOrder(row.id)"
                      >
                        {{ $t('trade.cancel') }}
                      </el-button>
                      <span v-else class="no-action">-</span>
                    </td>
                  </tr>
                </tbody>
              </table>
              <div v-if="activeOrders.length === 0" class="empty-orders">
                <p>{{ $t('trade.noActiveOrders') }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, inject } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useOrderStore } from '../stores/order'
import api from '../api/http'
import type { I18n } from '../i18n'

const i18n = inject<I18n>('i18n')!
const t = (path: string) => i18n.t(path)
const orderStore = useOrderStore()

// State
const selectedPairId = ref(1)
const orderType = ref('LIMIT')
const side = ref('BUY')
const price = ref<number | null>(null)
const amount = ref<number | null>(null)
const submitting = ref(false)
const orderConfirm = ref<any>(null)

// 行情数据 - 模拟数据，实际应该从 API 获取
const priceMap: { [key: number]: number } = {
  1: 68432.50,
  2: 3678.90,
  3: 68456.80,
  4: 3682.10
}

const currentPrice = ref(68432.50)
const high24h = ref(69250.00)
const low24h = ref(67850.00)
const change24h = ref(2.34)

// 订单簿数据 - 模拟数据
const buyOrders = ref([
  { price: 68431.50, amount: 0.1523 },
  { price: 68431.00, amount: 0.2847 },
  { price: 68430.50, amount: 0.4412 },
  { price: 68430.00, amount: 0.7823 },
  { price: 68429.50, amount: 1.1256 },
  { price: 68429.00, amount: 0.6543 },
  { price: 68428.50, amount: 0.9876 },
  { price: 68428.00, amount: 0.3421 }
])

const sellOrders = ref([
  { price: 68432.50, amount: 0.2234 },
  { price: 68433.00, amount: 0.4456 },
  { price: 68433.50, amount: 0.6789 },
  { price: 68434.00, amount: 0.1234 },
  { price: 68434.50, amount: 0.8901 },
  { price: 68435.00, amount: 0.5678 }
])

// 最近成交
const recentTrades = ref([
  { time: Date.now() - 1000, price: 68432.00, amount: 0.1234, side: 'BUY' },
  { time: Date.now() - 5000, price: 68431.75, amount: 0.0987, side: 'SELL' },
  { time: Date.now() - 10000, price: 68432.25, amount: 0.2456, side: 'BUY' },
  { time: Date.now() - 15000, price: 68431.50, amount: 0.1876, side: 'SELL' },
  { time: Date.now() - 20000, price: 68432.10, amount: 0.3542, side: 'BUY' },
  { time: Date.now() - 25000, price: 68431.25, amount: 0.0923, side: 'SELL' },
  { time: Date.now() - 30000, price: 68431.90, amount: 0.1678, side: 'BUY' },
  { time: Date.now() - 35000, price: 68432.75, amount: 0.2890, side: 'SELL' }
])

// Computed
const activeOrders = computed(() => orderStore.activeOrders)

const spread = computed(() => {
  if (buyOrders.value.length > 0 && sellOrders.value.length > 0) {
    const bid = buyOrders.value[0].price
    const ask = sellOrders.value[0].price
    return (ask - bid).toFixed(2)
  }
  return '0.00'
})

const calculateTotal = (): number => {
  if (!amount.value) return 0
  if (orderType.value === 'MARKET') {
    return amount.value * currentPrice.value
  }
  if (!price.value) return 0
  return price.value * amount.value
}

const calculateProgress = computed(() => {
  if (!amount.value) return 0
  // 模拟进度，最多显示到 100%
  const maxAmount = 10
  return Math.min((amount.value / maxAmount) * 100, 100)
})

const calculateDepthWidth = (orderAmount: number, side: string): number => {
  const totalAmount = side === 'buy'
    ? buyOrders.value.reduce((sum, order) => sum + order.amount, 0)
    : sellOrders.value.reduce((sum, order) => sum + order.amount, 0)
  return totalAmount > 0 ? (orderAmount / totalAmount) * 100 : 0
}

const formatTime = (timestamp: number): string => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { hour12: false })
}

const setQuickAmount = (percent: number): void => {
  // 模拟快速设置金额
  const maxAmount = 10
  amount.value = (maxAmount * percent) / 100
}

/**
 * 处理交易对变更
 */
const handlePairChange = () => {
  // 更新行情数据
  currentPrice.value = priceMap[selectedPairId.value] || 68432.50

  // 重新加载活跃订单
  orderStore.fetchActiveOrders()

  // 模拟更新订单簿
  const priceVariation = Math.random() * 10 - 5 // -5 to 5
  buyOrders.value = buyOrders.value.map(o => ({
    ...o,
    price: o.price + priceVariation
  }))
  sellOrders.value = sellOrders.value.map(o => ({
    ...o,
    price: o.price + priceVariation
  }))
}

/**
 * 提交订单
 */
const submitOrder = async () => {
  // 验证输入
  if (!amount.value || amount.value <= 0) {
    ElMessage.error(t('trade.errors.invalidAmount'))
    return
  }

  if (orderType.value === 'LIMIT' && (!price.value || price.value <= 0)) {
    ElMessage.error(t('trade.errors.invalidPrice'))
    return
  }

  submitting.value = true
  try {
    const orderData = {
      tradingPairId: selectedPairId.value,
      orderType: orderType.value,
      side: side.value,
      price: orderType.value === 'LIMIT' ? price.value : undefined,
      amount: amount.value
    }

    const response = await orderStore.createOrder(orderData)

    if (response) {
      // 显示确认信息
      orderConfirm.value = {
        id: response.id,
        status: response.status,
        amount: response.amount
      }

      ElMessage.success(`${side.value === 'BUY' ? t('trade.buy') : t('trade.sell')} ${t('trade.messages.orderSubmitted')} (ID: ${response.id})`)

      // 重置表单
      price.value = null
      amount.value = null

      // 刷新活跃订单
      await orderStore.fetchActiveOrders()
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to submit order')
  } finally {
    submitting.value = false
  }
}

/**
 * 取消订单
 */
const cancelOrder = async (orderId: number) => {
  try {
    await ElMessageBox.confirm(
      t('trade.messages.orderCancelConfirm'),
      t('trade.action'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await orderStore.cancelOrder(orderId)
    ElMessage.success(t('trade.messages.orderCancelled'))
  } catch (error: any) {
    if (error === 'cancel') {
      return
    }
    ElMessage.error(error.message || t('common.error'))
  }
}

onMounted(() => {
  orderStore.fetchActiveOrders()

  // 模拟价格更新
  setInterval(() => {
    const change = (Math.random() - 0.5) * 10
    currentPrice.value += change
    change24h.value += (Math.random() - 0.5) * 0.1
  }, 3000)
})
</script>

<style scoped lang="scss">
.trade-page {
  min-height: 100vh;
  background: var(--bg-primary);
  padding: 20px;
}

.trade-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.left-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pair-selector {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 16px;

  label {
    display: block;
    margin-bottom: 8px;
    color: var(--text-secondary);
    font-size: 12px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.5px;
  }

  ::v-deep .el-select {
    width: 100%;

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

.price-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;

  .price-card {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 16px;
    transition: all 0.3s ease;

    h3 {
      margin: 0 0 8px 0;
      font-size: 12px;
      color: var(--text-tertiary);
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    .price {
      font-size: 20px;
      font-weight: 700;
      font-variant-numeric: tabular-nums;

      &.text-buy {
        color: var(--color-buy);
      }

      &.text-sell {
        color: var(--color-sell);
      }
    }

    &:hover {
      border-color: var(--border-accent);
      transform: translateY(-2px);
      box-shadow: var(--shadow-md);
    }
  }
}

.order-book {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 16px;

  h3 {
    margin: 0 0 16px 0;
    font-size: 14px;
    color: var(--text-primary);
    font-weight: 600;
  }

  .order-book-content {
    display: grid;
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .sell-side,
  .buy-side {
    h4 {
      margin: 0 0 8px 0;
      font-size: 12px;
      color: var(--text-tertiary);
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }
  }

  .order-book-table {
    .table-header {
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

      .price-cell {
        font-weight: 600;

        &.text-buy {
          color: var(--color-buy);
        }

        &.text-sell {
          color: var(--color-sell);
        }
      }

      .amount-cell,
      .total-cell {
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

  .spread {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px;
    background: var(--bg-secondary);
    border-radius: 8px;
    margin: 8px 0;

    .spread-label {
      font-size: 12px;
      color: var(--text-tertiary);
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    .spread-value {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
      font-family: 'Monaco', 'Courier New', monospace;
    }
  }
}

.recent-trades {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 16px;
  max-height: 300px;
  overflow-y: auto;

  h3 {
    margin: 0 0 16px 0;
    font-size: 14px;
    color: var(--text-primary);
    font-weight: 600;
  }

  .trades-list {
    .trades-header {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr 1fr;
      gap: 8px;
      padding: 8px;
      background: var(--table-header-bg);
      border-radius: 4px;
      margin-bottom: 8px;
      font-size: 11px;
      color: var(--text-tertiary);
      font-weight: 600;
    }

    .trade-row {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr 1fr;
      gap: 8px;
      padding: 6px 8px;
      font-size: 12px;
      font-family: 'Monaco', 'Courier New', monospace;
      transition: background 0.2s ease;

      &:hover {
        background: var(--table-row-hover);
      }

      .time-cell {
        color: var(--text-tertiary);
        font-size: 11px;
      }

      .price-cell {
        font-weight: 600;

        &.text-buy {
          color: var(--color-buy);
        }

        &.text-sell {
          color: var(--color-sell);
        }
      }

      .amount-cell {
        color: var(--text-secondary);
      }

      .side-cell {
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
    }
  }
}

.right-panel {
  .order-panel {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 20px;

    .order-type-switch {
      margin-bottom: 20px;

      ::v-deep .el-button-group {
        width: 100%;

        .order-type-btn {
          flex: 1;
          background: var(--bg-secondary);
          color: var(--text-secondary);
          border: 1px solid var(--border-primary);

          &.active {
            background: var(--color-primary);
            color: var(--text-inverse);
            border-color: var(--color-primary);
          }

          &:hover {
            color: var(--text-primary);
          }
        }
      }
    }

    .order-form {
      display: flex;
      flex-direction: column;
      gap: 16px;

      .form-group {
        display: flex;
        flex-direction: column;
        gap: 8px;

        label {
          font-size: 12px;
          color: var(--text-secondary);
          font-weight: 600;
          text-transform: uppercase;
          letter-spacing: 0.5px;
        }

        ::v-deep .trade-input {
          .el-input__inner {
            background: var(--input-bg);
            color: var(--text-primary);
            border: 1px solid var(--input-border);
            font-family: 'Monaco', 'Courier New', monospace;
            font-variant-numeric: tabular-nums;

            &:hover,
            &:focus {
              border-color: var(--input-focus);
            }

            &::placeholder {
              color: var(--input-placeholder);
            }
          }
        }

        &.total {
          .total-label {
            display: flex;
            justify-content: space-between;
            align-items: center;

            > span:first-child {
              color: var(--text-secondary);
              font-size: 12px;
              font-weight: 600;
              text-transform: uppercase;
            }

            .total-value {
              font-size: 18px;
              font-weight: 700;
              font-family: 'Monaco', 'Courier New', monospace;
              font-variant-numeric: tabular-nums;

              &.text-buy {
                color: var(--color-buy);
              }

              &.text-sell {
                color: var(--color-sell);
              }
            }
          }

          .total-progress {
            margin-top: 8px;
          }
        }

        &.side-group {
          ::v-deep .el-button-group {
            width: 100%;

            .side-btn {
              flex: 1;
              height: 44px;
              font-weight: 600;
              border: 2px solid var(--border-primary);

              &.buy-btn {
                &.active {
                  background: var(--color-buy);
                  border-color: var(--color-buy);
                  color: var(--text-inverse);
                }

                &:hover:not(.active) {
                  border-color: var(--color-buy);
                  color: var(--color-buy);
                }
              }

              &.sell-btn {
                &.active {
                  background: var(--color-sell);
                  border-color: var(--color-sell);
                  color: var(--text-inverse);
                }

                &:hover:not(.active) {
                  border-color: var(--color-sell);
                  color: var(--color-sell);
                }
              }
            }
          }
        }
      }

      .quick-amounts {
        display: flex;
        gap: 8px;

        .quick-amount-btn {
          flex: 1;
          padding: 8px;
          background: var(--bg-secondary);
          border: 1px solid var(--border-primary);
          border-radius: 6px;
          color: var(--text-secondary);
          font-size: 12px;
          font-weight: 600;
          cursor: pointer;
          transition: all 0.3s ease;

          &:hover {
            background: var(--hover-bg);
            color: var(--text-primary);
            border-color: var(--border-accent);
          }
        }
      }

      .submit-btn {
        height: 48px;
        font-size: 16px;
        font-weight: 600;
        border: none;
        border-radius: 8px;
        transition: all 0.3s ease;

        &.buy-submit {
          background: var(--color-buy);
          color: var(--text-inverse);

          &:hover:not(:disabled) {
            background: var(--btn-buy-hover);
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0, 212, 170, 0.3);
          }
        }

        &.sell-submit {
          background: var(--color-sell);
          color: var(--text-inverse);

          &:hover:not(:disabled) {
            background: var(--btn-sell-hover);
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
          }
        }

        &:disabled {
          opacity: 0.5;
          cursor: not-allowed;
          transform: none !important;
        }
      }

      .order-confirm {
        padding: 16px;
        border-radius: 8px;
        background: rgba(26, 127, 55, 0.1);
        border: 1px solid var(--color-success);
        animation: slideIn 0.3s ease-out;

        .confirm-header {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 12px;
          color: var(--color-success);
          font-weight: 600;

          i {
            font-size: 18px;
          }
        }

        .confirm-details {
          margin-bottom: 12px;

          .detail-item {
            display: flex;
            justify-content: space-between;
            padding: 6px 0;
            font-size: 12px;
            color: var(--text-secondary);

            .value {
              font-family: 'Monaco', 'Courier New', monospace;
              color: var(--text-primary);
              font-weight: 600;
            }
          }
        }

        ::v-deep .el-button {
          width: 100%;
          color: var(--color-success);

          &:hover {
            color: var(--color-primary-hover);
          }
        }
      }
    }

    .active-orders {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid var(--border-primary);

      .active-orders-header {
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

        ::v-deep .el-tag {
          background: var(--bg-secondary);
          border-color: var(--border-primary);
          color: var(--text-secondary);
        }
      }

      .orders-table-container {
        max-height: 300px;
        overflow-y: auto;

        .orders-table {
          width: 100%;
          font-size: 12px;
          border-collapse: collapse;

          thead {
            background: var(--table-header-bg);
            position: sticky;
            top: 0;
            z-index: 10;

            th {
              padding: 12px 8px;
              text-align: left;
              color: var(--text-tertiary);
              font-weight: 600;
              border-bottom: 1px solid var(--border-primary);
              text-transform: uppercase;
              letter-spacing: 0.5px;
              font-size: 11px;
            }
          }

          tbody {
            tr {
              transition: background 0.2s ease;

              &:hover {
                background: var(--table-row-hover);
              }

              td {
                padding: 8px;
                border-bottom: 1px solid var(--border-secondary);
                color: var(--text-secondary);
                font-family: 'Monaco', 'Courier New', monospace;
                font-variant-numeric: tabular-nums;

                &.price-cell,
                &.amount-cell,
                &.filled-cell {
                  font-weight: 500;
                }

                .no-action {
                  color: var(--text-tertiary);
                }
              }
            }
          }
        }
      }

      .empty-orders {
        text-align: center;
        padding: 32px;
        color: var(--text-tertiary);

        p {
          margin: 0;
          font-size: 13px;
        }
      }
    }
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .trade-container {
    grid-template-columns: 1fr;
  }

  .price-info {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .trade-page {
    padding: 12px;
  }

  .trade-container {
    gap: 12px;
  }

  .price-info {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }

  .order-book {
    .order-book-table {
      .table-header,
      .order-row {
        grid-template-columns: 1fr 1fr;

        .total-cell {
          display: none;
        }
      }
    }
  }

  .recent-trades {
    .trades-header,
    .trade-row {
      grid-template-columns: 1fr 1fr;

      .time-cell,
      .amount-cell {
        display: none;
      }
    }
  }

  .quick-amounts {
    flex-wrap: wrap;
    gap: 4px;

    .quick-amount-btn {
      flex: 0 0 calc(50% - 2px);
    }
  }
}
</style>