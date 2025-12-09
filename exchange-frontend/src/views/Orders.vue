<template>
  <div class="orders-page">
    <div class="orders-container">
      <!-- 顶部统计卡片 -->
      <div class="stats-section">
        <div class="stats-header">
          <h2>订单统计</h2>
          <div class="refresh-actions">
            <el-button type="primary" size="small" @click="handleRefresh" :loading="orderStore.loading">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
        <div class="stats-cards">
          <div class="stat-card total">
            <div class="card-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">{{ $t('orders.stats.totalOrders') }}</div>
              <div class="stat-value">{{ orderStore.stats.total_orders }}</div>
              <div class="stat-change positive">
                <el-icon><TrendCharts /></el-icon>
                +12.5%
              </div>
            </div>
          </div>
          <div class="stat-card active">
            <div class="card-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">{{ $t('orders.stats.activeOrders') }}</div>
              <div class="stat-value">{{ orderStore.stats.active_orders }}</div>
              <div class="stat-change">
                <el-icon><TrendCharts /></el-icon>
                +8.2%
              </div>
            </div>
          </div>
          <div class="stat-card completed">
            <div class="card-icon success">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">{{ $t('orders.stats.completed') }}</div>
              <div class="stat-value">{{ orderStore.stats.completed_orders }}</div>
              <div class="stat-change positive">
                <el-icon><TrendCharts /></el-icon>
                +5.8%
              </div>
            </div>
          </div>
          <div class="stat-card cancelled">
            <div class="card-icon danger">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="card-content">
              <div class="stat-label">{{ $t('orders.stats.cancelled') }}</div>
              <div class="stat-value">{{ orderStore.stats.cancelled_orders }}</div>
              <div class="stat-change negative">
                <el-icon><TrendCharts /></el-icon>
                -3.2%
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 筛选和操作区域 -->
      <div class="filter-section">
        <div class="filter-controls">
          <div class="filter-group">
            <label class="filter-label">{{ $t('orders.filters.filterByStatus') }}</label>
            <el-select
              v-model="filterStatus"
              :placeholder="$t('orders.filters.allStatus')"
              clearable
              @change="handleFilterChange"
              class="filter-select"
            >
              <el-option label="全部状态" value="" />
              <el-option label="待处理" value="PENDING" />
              <el-option label="部分成交" value="PARTIAL" />
              <el-option label="已成交" value="FILLED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </div>

          <div class="filter-group">
            <label class="filter-label">{{ $t('orders.filters.filterByPair') }}</label>
            <el-select
              v-model="filterPair"
              :placeholder="$t('orders.filters.allPairs')"
              clearable
              @change="handleFilterChange"
              class="filter-select"
            >
              <el-option label="全部交易对" :value="null" />
              <el-option label="BTC/USDT" :value="1" />
              <el-option label="ETH/USDT" :value="2" />
              <el-option label="BTC/USDC" :value="3" />
              <el-option label="ETH/USDC" :value="4" />
            </el-select>
          </div>

          <div class="filter-group">
            <label class="filter-label">{{ $t('orders.filters.dateRange') }}</label>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              :range-separator="至"
              :start-placeholder="开始日期"
              :end-placeholder="结束日期"
              @change="handleFilterChange"
              class="date-picker"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
        </div>
      </div>

      <!-- 订单表格 -->
      <div class="orders-table-section">
        <div class="table-header">
          <div class="table-title">
            <h3>订单列表</h3>
            <div class="table-actions">
              <el-button type="success" size="small" @click="showNewOrderDialog = true">
                <el-icon><Plus /></el-icon>
                新建订单
              </el-button>
              <el-button size="small" @click="exportOrders">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </div>
          </div>
        </div>

        <div class="table-container">
          <el-table
            :data="displayOrders"
            v-loading="orderStore.loading"
            class="orders-table"
            @row-click="handleRowClick"
            @expand-change="handleExpandChange"
            row-key="id"
            stripe
            highlight-current-row
            :empty-text="'暂无订单数据'"
          >
            <el-table-column type="expand" width="50">
              <template #default="{ row }">
                <div class="expand-details">
                  <div class="expand-header">
                    <span class="expand-title">订单详情 #{{ row.id }}</span>
                    <div class="expand-actions">
                      <el-button
                        v-if="canCancelOrder(row)"
                        type="danger"
                        size="small"
                        @click.stop="handleCancelOrder(row.id)"
                        class="cancel-expand-btn"
                      >
                        取消订单
                      </el-button>
                      <el-button size="small" @click="copyOrderInfo(row)">
                        <el-icon><CopyDocument /></el-icon>
                        复制信息
                      </el-button>
                    </div>
                  </div>
                  <div class="expand-content">
                    <div class="detail-grid">
                      <div class="detail-item">
                        <span class="detail-label">订单ID</span>
                        <span class="detail-value">{{ row.id }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">交易对</span>
                        <span class="detail-value">{{ row.trading_pair_symbol }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">订单类型</span>
                        <span class="detail-value">
                          <el-tag :type="getOrderTypeTag(row.order_type)" size="small">
                            {{ getOrderTypeText(row.order_type) }}
                          </el-tag>
                        </span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">买卖方向</span>
                        <span class="detail-value">
                          <el-tag :type="row.side === 'BUY' ? 'success' : 'danger'" size="small">
                            {{ row.side === 'BUY' ? '买入' : '卖出' }}
                          </el-tag>
                        </span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">订单价格</span>
                        <span class="detail-value">{{ row.price?.toFixed(2) || '-' }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">订单数量</span>
                        <span class="detail-value">{{ row.amount?.toFixed(8) }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">已成交数量</span>
                        <span class="detail-value">{{ row.filled_amount?.toFixed(8) }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">成交均价</span>
                        <span class="detail-value">{{ row.average_price?.toFixed(2) || '-' }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">手续费率</span>
                        <span class="detail-value">{{ (row.fee_rate * 100).toFixed(3) }}%</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">总价值</span>
                        <span class="detail-value">${{ (row.price * row.amount).toFixed(2) }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">已成交价值</span>
                        <span class="detail-value">${{ (row.average_price * row.filled_amount).toFixed(2) }}</span>
                      </div>
                    </div>
                    <div class="profit-loss">
                      <div class="pl-item" :class="{ positive: row.profit_loss > 0, negative: row.profit_loss < 0 }">
                        <span class="pl-label">盈亏:</span>
                        <span class="pl-value">
                          {{ row.profit_loss?.toFixed(2) || '0.00' }}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="id" label="订单号" width="120" sortable>
              <template #default="{ row }">
                <span class="order-number">#{{ row.id }}</span>
              </template>
            </el-table-column>

            <el-table-column prop="trading_pair_symbol" label="交易对" width="100" sortable>
              <template #default="{ row }">
                <span class="pair-symbol">{{ row.trading_pair_symbol }}</span>
              </template>
            </el-table-column>

            <el-table-column prop="order_type" label="类型" width="80" sortable>
              <template #default="{ row }">
                <el-tag :type="getOrderTypeTag(row.order_type)" size="small" effect="dark">
                  {{ getOrderTypeText(row.order_type) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="side" label="方向" width="80" sortable>
              <template #default="{ row }">
                <div class="side-indicator" :class="row.side.toLowerCase()">
                  <el-icon v-if="row.side === 'BUY'"><ArrowUp /></el-icon>
                  <el-icon v-else><ArrowDown /></el-icon>
                  <span>{{ row.side === 'BUY' ? '买入' : '卖出' }}</span>
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="price" label="价格" width="120" sortable>
              <template #default="{ row }">
                <span class="price-value" :class="getPriceClass(row)">
                  {{ row.price?.toFixed(2) || '-' }}
                </span>
              </template>
            </el-table-column>

            <el-table-column prop="amount" label="数量" width="120" sortable>
              <template #default="{ row }">
                <span class="amount-value">{{ row.amount?.toFixed(8) }}</span>
              </template>
            </el-table-column>

            <el-table-column :label="成交进度" width="150">
              <template #default="{ row }">
                <div class="filled-progress">
                  <div class="progress-info">
                    <span class="filled-amount">{{ row.filled_amount?.toFixed(8) }}</span>
                    <span class="total-amount">/{{ row.amount?.toFixed(8) }}</span>
                  </div>
                  <el-progress
                    :percentage="getFillPercentage(row)"
                    :color="getProgressColor(row.status)"
                    :stroke-width="6"
                    :show-text="false"
                  />
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="status" label="状态" width="100" sortable>
              <template #default="{ row }">
                <el-tag
                  :type="getStatusType(row.status)"
                  :effect="'dark'"
                  class="status-tag"
                >
                  {{ orderStore.formatOrderStatus(row.status) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="created_at" label="创建时间" width="180" sortable>
              <template #default="{ row }">
                <div class="time-cell">
                  <div class="time-value">{{ formatDate(row.created_at) }}</div>
                  <div class="time-relative">{{ getRelativeTime(row.created_at) }}</div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button
                    v-if="canCancelOrder(row)"
                    type="danger"
                    size="small"
                    @click.stop="handleCancelOrder(row.id)"
                    class="action-btn cancel-btn"
                  >
                    <el-icon><Close /></el-icon>
                    取消
                  </el-button>
                  <el-button
                    v-else-if="canViewDetails(row)"
                    type="info"
                    size="small"
                    @click.stop="viewOrderDetails(row)"
                    class="action-btn"
                  >
                    <el-icon><View /></el-icon>
                    详情
                  </el-button>
                  <el-button
                    type="primary"
                    size="small"
                    @click.stop="copyOrderInfo(row)"
                    class="action-btn"
                  >
                    <el-icon><CopyDocument /></el-icon>
                    复制
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 分页 -->
        <div class="pagination-section">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handlePageChange"
            @current-change="handlePageChange"
            class="custom-pagination"
          />
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!orderStore.loading && displayOrders.length === 0" class="empty-state">
        <div class="empty-icon">
          <el-icon size="80"><DocumentRemove /></el-icon>
        </div>
        <div class="empty-text">{{ $t('orders.filters.noOrders') }}</div>
        <div class="empty-description">
          <p>开始您的第一笔交易吧！</p>
          <el-button type="primary" @click="showNewOrderDialog = true">
            立即交易
          </el-button>
        </div>
      </div>

      <!-- 新建订单对话框 -->
      <el-dialog v-model="showNewOrderDialog" title="新建订单" width="600px" class="new-order-dialog">
        <div class="new-order-form">
          <el-form :model="newOrderForm" label-width="100px">
            <el-form-item label="交易对">
              <el-select v-model="newOrderForm.tradingPairId" placeholder="请选择交易对" style="width: 100%">
                <el-option label="BTC/USDT" :value="1" />
                <el-option label="ETH/USDT" :value="2" />
                <el-option label="BTC/USDC" :value="3" />
                <el-option label="ETH/USDC" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="订单类型">
              <el-radio-group v-model="newOrderForm.orderType">
                <el-radio label="限价单" value="LIMIT" />
                <el-radio label="市价单" value="MARKET" />
              </el-radio-group>
            </el-form-item>
            <el-form-item label="买卖方向">
              <el-radio-group v-model="newOrderForm.side">
                <el-radio label="买入" value="BUY" />
                <el-radio label="卖出" value="SELL" />
              </el-radio-group>
            </el-form-item>
            <el-form-item v-if="newOrderForm.orderType === 'LIMIT'" label="价格">
              <el-input
                v-model.number="newOrderForm.price"
                type="number"
                placeholder="请输入价格"
                :min="0"
                step="0.01"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="数量">
              <el-input
                v-model.number="newOrderForm.amount"
                type="number"
                placeholder="请输入数量"
                :min="0"
                step="0.001"
                style="width: 100%"
              />
            </el-form-item>
          </el-form>
          <div class="dialog-actions">
            <el-button @click="showNewOrderDialog = false">取消</el-button>
            <el-button type="primary" @click="submitNewOrder" :loading="submitting">
              提交订单
            </el-button>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Refresh, Plus, Download, Clock, TrendCharts, CircleCheck, CircleClose,
  ArrowUp, ArrowDown, Close, View, CopyDocument
} from '@element-plus/icons-vue'
import { useOrderStore } from '../stores/order'
import type { Order } from '../types'

const orderStore = useOrderStore()

// State
const filterStatus = ref('')
const filterPair = ref<number | null>(null)
const dateRange = ref<[Date, Date] | null>(null)
const currentPage = ref(1)
const pageSize = ref(20)
const showNewOrderDialog = ref(false)
const submitting = ref(false)

const newOrderForm = ref({
  tradingPairId: 1,
  orderType: 'LIMIT',
  side: 'BUY',
  price: null,
  amount: null
})

// Computed
const displayOrders = computed(() => {
  let filtered = orderStore.orders

  if (filterStatus.value) {
    filtered = filtered.filter(o => o.status === filterStatus.value)
  }

  if (filterPair.value) {
    filtered = filtered.filter(o => o.trading_pair_id === filterPair.value)
  }

  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    filtered = filtered.filter(o => {
      const orderDate = new Date(o.created_at)
      return orderDate >= start && orderDate <= end
    })
  }

  return filtered
})

const total = computed(() => orderStore.stats.total_orders)

// Methods
const formatDate = (timestamp: number): string => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const getRelativeTime = (timestamp: number): string => {
  const now = Date.now()
  const diff = now - timestamp
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days > 0) return `${days}天前`
  if (hours > 0) return `${hours}小时前`
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

const getOrderTypeTag = (orderType: string): string => {
  return orderType === 'LIMIT' ? 'info' : 'warning'
}

const getOrderTypeText = (orderType: string): string => {
  return orderType === 'LIMIT' ? '限价单' : '市价单'
}

const getPriceClass = (order: Order): string => {
  if (!order.price) return ''
  const currentPrice = 68432.50 // 模拟当前价格
  return order.price > currentPrice ? 'positive' : 'negative'
}

const getFillPercentage = (order: Order): number => {
  if (!order.amount || order.amount === 0) return 0
  return (order.filled_amount / order.amount * 100)
}

const getProgressColor = (status: string): string => {
  const colorMap = {
    'PENDING': 'var(--color-warning)',
    'PARTIAL': 'var(--color-primary)',
    'FILLED': 'var(--color-buy)',
    'CANCELLED': 'var(--color-sell)'
  }
  return colorMap[status] || 'var(--color-tertiary)'
}

const getStatusType = (status: string): string => {
  const typeMap: { [key: string]: string } = {
    'PENDING': 'info',
    'PARTIAL': 'warning',
    'FILLED': 'success',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'info'
}

const canCancelOrder = (order: Order): boolean => {
  return order.status === 'PENDING' || order.status === 'PARTIAL'
}

const canViewDetails = (order: Order): boolean => {
  return order.status !== 'CANCELLED'
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadOrders()
}

const handleRefresh = async () => {
  try {
    await Promise.all([
      orderStore.fetchOrders(),
      orderStore.fetchActiveOrders(),
      orderStore.fetchOrderStats()
    ])
    ElMessage.success('数据已刷新')
  } catch (error) {
    ElMessage.error('刷新失败')
  }
}

const handlePageChange = () => {
  loadOrders()
}

const loadOrders = async () => {
  try {
    await orderStore.fetchOrders({
      page: currentPage.value - 1,
      size: pageSize.value,
      status: filterStatus.value || undefined,
      tradingPairId: filterPair.value || undefined
    })
  } catch (error) {
    ElMessage.error('加载订单失败')
  }
}

const handleRowClick = async (row: Order) => {
  try {
    await orderStore.fetchOrder(row.id)
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  }
}

const handleExpandChange = (row: Order, expanded: boolean[]) => {
  if (expanded) {
    // 展开时的处理逻辑
  }
}

const handleCancelOrder = async (orderId: number) => {
  try {
    await ElMessageBox.confirm(
      '确认要取消这个订单吗？',
      '确认操作',
      {
        confirmButtonText: '确认取消',
        cancelButtonText: '放弃',
        type: 'warning'
      }
    )

    await orderStore.cancelOrder(orderId)
    ElMessage.success('订单已取消')
    await loadOrders()
  } catch (error: any) {
    if (error === 'cancel') {
      return
    }
    ElMessage.error(error.message || '取消订单失败')
  }
}

const viewOrderDetails = async (order: Order) => {
  // 查看订单详情的逻辑
  ElMessage.info('查看订单详情功能开发中...')
}

const copyOrderInfo = (order: Order) => {
  const info = `订单号: ${order.id}\n交易对: ${order.trading_pair_symbol}\n价格: ${order.price}\n数量: ${order.amount}\n状态: ${order.status}`
  navigator.clipboard.writeText(info).then(() => {
    ElMessage.success('订单信息已复制到剪贴板')
  })
}

const submitNewOrder = async () => {
  // 验证表单
  if (!newOrderForm.amount || newOrder.amount <= 0) {
    ElMessage.error('请输入有效的数量')
    return
  }

  if (newOrderForm.orderType === 'LIMIT' && (!newOrder.price || newOrder.price <= 0)) {
    ElMessage.error('请输入有效的价格')
    return
  }

  submitting.value = true
  try {
    // 提交订单逻辑
    const orderData = {
      tradingPairId: newOrderForm.tradingPairId,
      orderType: newOrderForm.orderType,
      side: newOrderForm.side,
      price: newOrderForm.orderType === 'LIMIT' ? newOrderForm.price : undefined,
      amount: newOrderForm.amount
    }

    await orderStore.createOrder(orderData)
    ElMessage.success('订单创建成功')
    showNewOrderDialog.value = false
    loadOrders()

    // 重置表单
    newOrderForm.value = {
      tradingPairId: 1,
      orderType: 'LIMIT',
      side: 'BUY',
      price: null,
      amount: null
    }
  } catch (error: any) {
    ElMessage.error(error.message || '创建订单失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  orderStore.init()
})
</script>

<style scoped lang="scss">
.orders-page {
  min-height: 100vh;
  background: var(--bg-primary);
  padding: 20px;
}

.orders-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stats-section {
  .stats-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 700;
      color: var(--text-primary);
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
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 24px;
    position: relative;
    overflow: hidden;
    transition: all 0.3s ease;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: var(--gradient-primary);
    }

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-lg);
    }

    .card-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 16px;

      .el-icon {
        font-size: 24px;
        color: var(--text-inverse);
      }

      &.success {
        background: var(--color-buy);
      }

      &.danger {
        background: var(--color-sell);
      }
    }

    .card-content {
      position: relative;
      z-index: 2;
    }

    .stat-label {
      font-size: 12px;
      color: var(--text-tertiary);
      text-transform: uppercase;
      letter-spacing: 0.5px;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: var(--text-primary);
      font-variant-numeric: tabular-nums;
      margin-bottom: 8px;
    }

    .stat-change {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      font-weight: 600;

      .el-icon {
        font-size: 14px;
      }

      &.positive {
        color: var(--color-buy);
      }

      &.negative {
        color: var(--color-sell);
      }
    }

    &.total {
      .card-icon {
        background: var(--color-primary);
      }
    }
    &.active {
      .card-icon {
        background: var(--color-warning);
      }
    }
  }
}

.filter-section {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;

  .filter-controls {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    align-items: end;

    .filter-group {
      display: flex;
      flex-direction: column;
      gap: 8px;

      .filter-label {
        font-size: 12px;
        color: var(--text-secondary);
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
      }

      ::v-deep .el-select,
      ::v-deep .el-date-picker {
        width: 100%;
      }
    }
  }
}

.orders-table-section {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;

  .table-header {
    padding: 20px 24px;
    border-bottom: 1px solid var(--border-primary);

    .table-title {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h3 {
        margin: 0;
        font-size: 18px;
        color: var(--text-primary);
        font-weight: 600;
      }

      .table-actions {
        display: flex;
        gap: 12px;
      }
    }
  }

  .table-container {
    overflow-x: auto;
  }

  .orders-table {
    background: transparent;

    ::v-deep .el-table {
      --el-table-bg-color: transparent;
      --el-table-header-bg-color: var(--table-header-bg);
      --el-table-row-hover-bg-color: var(--table-row-hover);
      --el-table-expanded-cell-bg-color: var(--bg-surface);

      th {
        background: var(--table-header-bg);
        color: var(--text-tertiary);
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        font-size: 12px;
        border-bottom: 1px solid var(--border-primary);
      }

      td {
        color: var(--text-secondary);
        font-size: 14px;
        border-bottom: 1px solid var(--border-secondary);

        &.order-number {
          color: var(--text-primary);
          font-family: 'Monaco', 'Courier New', monospace;
        }

        &.pair-symbol {
          font-weight: 600;
          color: var(--text-primary);
        }

        &.price-value {
          font-family: 'Monaco', 'Courier New', monospace;
          font-weight: 600;
          font-variant-numeric: tabular-nums;

          &.positive {
            color: var(--color-buy);
          }

          &.negative {
            color: var(--color-sell);
          }
        }

        &.amount-value {
          font-family: 'Monaco', 'Courier New', monospace;
          font-variant-numeric: tabular-nums;
        }
      }
    }
  }

  .expand-details {
    background: var(--bg-surface);
    border-radius: 8px;
    margin: 12px;

    .expand-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      border-bottom: 1px solid var(--border-secondary);

      .expand-title {
        font-size: 14px;
        font-weight: 600;
        color: var(--text-primary);
      }

      .expand-actions {
        display: flex;
        gap: 8px;
      }
    }

    .expand-content {
      padding: 20px;

      .detail-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 12px;

        .detail-item {
          display: flex;
          flex-direction: column;
          gap: 4px;

          .detail-label {
            font-size: 12px;
            color: var(--text-tertiary);
          }

          .detail-value {
            font-size: 13px;
            color: var(--text-primary);
            font-weight: 500;
          }
        }
      }

      .profit-loss {
        margin-top: 16px;
        padding: 16px;
        background: var(--bg-secondary);
        border-radius: 8px;

        .pl-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 14px;
          font-weight: 600;

          .pl-label {
            color: var(--text-secondary);
          }

          .pl-value {
            font-family: 'Monaco', 'Courier New', monospace;
            font-variant-numeric: tabular-nums;

            &.positive {
              color: var(--color-buy);
            }

            &.negative {
              color: var(--color-sell);
            }
          }
        }
      }
    }
  }

  .filled-progress {
    .progress-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 12px;
      margin-bottom: 4px;
      font-family: 'Monaco', 'Courier New', monospace;
      color: var(--text-secondary);

      .filled-amount {
        color: var(--text-primary);
        font-weight: 600;
      }

      .total-amount {
        color: var(--text-tertiary);
      }
    }

    ::v-deep .el-progress-bar__outer {
      background-color: var(--bg-secondary);
    }

    ::v-deep .el-progress-bar__inner {
      background-color: var(--color-primary);
    }
  }

  .action-buttons {
    .action-btn {
      margin: 0;
      font-size: 12px;
      min-width: 60px;

      &.cancel-btn {
        background: var(--color-sell);
        border-color: var(--color-sell);

        &:hover {
          background: var(--btn-sell-hover);
        }
      }

      &.copy-btn {
        background: var(--color-primary);
        border-color: var(--color-primary);

        &:hover {
          background: var(--color-primary-hover);
        }
      }
    }
  }

  .status-tag {
    font-weight: 600;
    border: 1px solid;
  }
}

.pagination-section {
  padding: 16px;
  background: var(--card-bg);
  border-top: 1px solid var(--border-primary);
  border-radius: 0 0 12px 12px;

  .custom-pagination {
    ::v-deep .el-pagination {
      --el-pagination-button-bg: var(--bg-surface);
      --el-pagination-hover-color: var(--color-primary);
      --el-pagination-text-color: var(--text-secondary);

      .el-pager li {
        background: var(--bg-surface);
        color: var(--text-secondary);

        &:hover {
          color: var(--color-primary);
        }

        &.active {
          background: var(--color-primary);
          color: var(--text-inverse);
        }
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  min-height: 400px;
  background: var(--card-bg);
  border: 2px dashed var(--border-secondary);
  border-radius: 12px;

  .empty-icon {
    margin-bottom: 16px;
    color: var(--text-tertiary);
  }

  .empty-text {
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 8px;
  }

  .empty-description {
    font-size: 14px;
    color: var(--text-secondary);
    text-align: center;
    margin-top: 12px;

    p {
      margin: 0 0 8px 0;
    }

    .el-button {
      margin-top: 16px;
    }
  }
}

.new-order-dialog {
  ::v-deep .el-dialog {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 12px;

    .el-dialog__header {
      background: var(--bg-surface);
      border-bottom: 1px solid var(--border-primary);
      color: var(--text-primary);
    }

    .el-dialog__body {
      background: var(--card-bg);
    }

    .new-order-form {
      .el-form-item {
        margin-bottom: 20px;
      }

      ::v-deep .el-form-item__label {
        color: var(--text-secondary);
        font-weight: 600;
      }

      ::v-deep .el-input__inner,
      ::v-deep .el-select {
        background: var(--input-bg);
        color: var(--text-primary);
        border: 1px solid var(--input-border);

        &:hover,
        &:focus {
          border-color: var(--input-focus);
        }
      }
    }

    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      padding-top: 20px;
      border-top: 1px solid var(--border-secondary);
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .orders-page {
    padding: 16px;
  }

  .stats-section {
    .stats-cards {
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
    }
  }

  .filter-section {
    .filter-controls {
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
    }
  }
}

@media (max-width: 768px) {
  .orders-page {
    padding: 12px;
  }

  .stats-section {
    .stats-cards {
      grid-template-columns: 1fr;
      gap: 12px;
    }

    .stats-header {
      flex-direction: column;
      gap: 16px;
      align-items: stretch;
    }
  }

  .filter-section {
    .filter-controls {
      grid-template-columns: 1fr;
      gap: 16px;
    }
  }

  .orders-table-section {
    .table-header {
      padding: 16px;
      flex-direction: column;
      gap: 12px;
    }

    .table-actions {
      flex-direction: column;
      gap: 8px;
    }
  }

  .action-buttons {
    .action-btn {
      width: 100%;
      margin: 4px 0;
    }
  }
}
</style>