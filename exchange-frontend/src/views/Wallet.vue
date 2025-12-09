<template>
  <div class="wallet-page">
    <div class="wallet-container">
      <!-- 钱包总览卡片 -->
      <div class="wallet-overview">
        <div class="overview-header">
          <h2>{{ $t('wallet.assets') }}</h2>
          <div class="overview-actions">
            <el-button type="primary" size="small" @click="refreshWallets">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
        <div class="total-assets-card">
          <div class="card-content">
            <div class="card-header">
              <span class="label">{{ $t('wallet.totalAssets') }}</span>
              <span class="value-usdt">USDT</span>
            </div>
            <div class="total-value">${{ totalAssets }}</div>
            <div class="value-change" :class="valueChange >= 0 ? 'positive' : 'negative'">
              <el-icon>
                <ArrowUp v-if="valueChange >= 0" />
                <ArrowDown v-else />
              </el-icon>
              {{ valueChange >= 0 ? '+' : '' }}{{ valueChange.toFixed(2) }}% (24h)
            </div>
          </div>
          <div class="card-chart">
            <div class="mini-chart">
              <div class="chart-line"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 主要内容区域 -->
      <div class="wallet-content">
        <el-tabs v-model="activeTab" class="wallet-tabs">
          <!-- 资产列表 -->
          <el-tab-pane :label="$t('wallet.assets')" name="assets">
            <div class="assets-section">
              <div class="section-header">
                <h3>我的资产</h3>
                <div class="header-actions">
                  <el-input
                    v-model="searchText"
                    :placeholder="$t('common.search')"
                    prefix-icon="Search"
                    size="small"
                    class="search-input"
                    clearable
                  />
                  <el-button type="primary" size="small" @click="showDepositDialog = true">
                    {{ $t('wallet.deposit') }}
                  </el-button>
                </div>
              </div>

              <div class="wallet-grid">
                <div
                  v-for="wallet in filteredWallets"
                  :key="wallet.currency"
                  class="wallet-card"
                  @click="selectWallet(wallet)"
                >
                  <div class="card-header">
                    <div class="currency-info">
                      <div class="currency-icon">{{ getCurrencyIcon(wallet.currency) }}</div>
                      <div class="currency-details">
                        <span class="currency-symbol">{{ wallet.currency }}</span>
                        <span class="currency-name">{{ getCurrencyName(wallet.currency) }}</span>
                      </div>
                    </div>
                    <div class="card-actions">
                      <el-button
                        type="primary"
                        size="small"
                        @click.stop="handleDeposit(wallet.currency)"
                        class="action-btn deposit-btn"
                      >
                        {{ $t('wallet.deposit') }}
                      </el-button>
                      <el-button
                        type="warning"
                        size="small"
                        @click.stop="handleWithdraw(wallet.currency)"
                        class="action-btn withdraw-btn"
                      >
                        {{ $t('wallet.withdraw') }}
                      </el-button>
                    </div>
                  </div>

                  <div class="balance-info">
                    <div class="balance-row">
                      <span class="balance-label">{{ $t('wallet.balance') }}</span>
                      <span class="balance-value">{{ formatBalance(wallet.balance) }}</span>
                    </div>
                    <div class="balance-row">
                      <span class="balance-label">{{ $t('wallet.frozen') }}</span>
                      <span class="balance-value frozen">{{ formatBalance(wallet.frozen) }}</span>
                    </div>
                    <div class="balance-row available">
                      <span class="balance-label">{{ $t('wallet.available') }}</span>
                      <span class="balance-value">{{ formatBalance(wallet.available) }}</span>
                    </div>
                  </div>

                  <div class="card-value">
                    <span class="usd-value">≈ ${{ (wallet.available * getCurrencyPrice(wallet.currency)).toFixed(2) }} USD</span>
                  </div>
                </div>
              </div>

              <!-- 汇总信息 -->
              <div class="assets-summary">
                <div class="summary-item">
                  <span class="label">总资产价值</span>
                  <span class="value">${{ totalAssets }} USDT</span>
                </div>
                <div class="summary-item">
                  <span class="label">可用资产</span>
                  <span class="value">${{ availableAssets.toFixed(2) }} USDT</span>
                </div>
                <div class="summary-item">
                  <span class="label">冻结资产</span>
                  <span class="value">${{ frozenAssets.toFixed(2) }} USDT</span>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <!-- 充值历史 -->
          <el-tab-pane :label="$t('wallet.deposits')" name="deposits">
            <div class="history-section">
              <div class="section-header">
                <h3>充值记录</h3>
                <div class="header-actions">
                  <el-select v-model="depositFilter" placeholder="筛选状态" size="small" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="待确认" value="PENDING" />
                    <el-option label="已完成" value="CONFIRMED" />
                    <el-option label="失败" value="FAILED" />
                  </el-select>
                </div>
              </div>

              <div class="history-table-container">
                <table class="history-table">
                  <thead>
                    <tr>
                      <th>{{ $t('wallet.currency') }}</th>
                      <th>{{ $t('wallet.amount') }}</th>
                      <th>{{ $t('wallet.status') }}</th>
                      <th>{{ $t('wallet.txHash') }}</th>
                      <th>{{ $t('wallet.date') }}</th>
                    </tr>
                  </thead>
                  <tbody v-if="filteredDeposits.length > 0">
                    <tr v-for="record in filteredDeposits" :key="record.id">
                      <td class="currency-cell">
                        <span class="currency-icon small">{{ getCurrencyIcon(record.currency) }}</span>
                        {{ record.currency }}
                      </td>
                      <td class="amount-cell">
                        <span class="amount-value">{{ formatBalance(record.amount) }}</span>
                      </td>
                      <td class="status-cell">
                        <el-tag :type="getStatusType(record.status)" size="small" effect="dark">
                          {{ getStatusText(record.status) }}
                        </el-tag>
                      </td>
                      <td class="hash-cell">
                        <span v-if="record.txHash" class="hash-link" @click="copyHash(record.txHash)">
                          {{ formatHash(record.txHash) }}
                        </span>
                        <span v-else class="no-hash">-</span>
                      </td>
                      <td class="date-cell">{{ formatDate(record.createdAt) }}</td>
                    </tr>
                  </tbody>
                  <tbody v-else>
                    <tr>
                      <td colspan="5" class="no-data">暂无充值记录</td>
                    </tr>
                  </tbody>
                </table>
              </div>

              <el-pagination
                v-model:current-page="depositPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="depositTotal"
                layout="total, sizes, prev, pager, next"
                class="pagination"
                @size-change="loadDepositHistory"
                @current-change="loadDepositHistory"
              />
            </div>
          </el-tab-pane>

          <!-- 提现历史 -->
          <el-tab-pane :label="$t('wallet.withdrawals')" name="withdrawals">
            <div class="history-section">
              <div class="section-header">
                <h3>提现记录</h3>
                <div class="header-actions">
                  <el-select v-model="withdrawalFilter" placeholder="筛选状态" size="small" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="待处理" value="PENDING" />
                    <el-option label="已完成" value="CONFIRMED" />
                    <el-option label="已取消" value="CANCELLED" />
                    <el-option label="失败" value="FAILED" />
                  </el-select>
                </div>
              </div>

              <div class="history-table-container">
                <table class="history-table">
                  <thead>
                    <tr>
                      <th>{{ $t('wallet.currency') }}</th>
                      <th>{{ $t('wallet.amount') }}</th>
                      <th>{{ $t('wallet.status') }}</th>
                      <th>{{ $t('wallet.address') }}</th>
                      <th>{{ $t('wallet.date') }}</th>
                      <th>{{ $t('wallet.actions') }}</th>
                    </tr>
                  </thead>
                  <tbody v-if="filteredWithdrawals.length > 0">
                    <tr v-for="record in filteredWithdrawals" :key="record.id">
                      <td class="currency-cell">
                        <span class="currency-icon small">{{ getCurrencyIcon(record.currency) }}</span>
                        {{ record.currency }}
                      </td>
                      <td class="amount-cell">
                        <span class="amount-value">{{ formatBalance(record.amount) }}</span>
                      </td>
                      <td class="status-cell">
                        <el-tag :type="getStatusType(record.status)" size="small" effect="dark">
                          {{ getStatusText(record.status) }}
                        </el-tag>
                      </td>
                      <td class="address-cell">
                        <span class="address-text" @click="copyAddress(record.address)">
                          {{ formatAddress(record.address) }}
                        </span>
                      </td>
                      <td class="date-cell">{{ formatDate(record.createdAt) }}</td>
                      <td class="action-cell">
                        <el-button
                          v-if="record.status === 'PENDING'"
                          type="danger"
                          size="small"
                          @click="cancelWithdrawal(record.id)"
                          class="cancel-btn"
                        >
                          {{ $t('wallet.cancel') }}
                        </el-button>
                        <span v-else class="no-action">-</span>
                      </td>
                    </tr>
                  </tbody>
                  <tbody v-else>
                    <tr>
                      <td colspan="6" class="no-data">暂无提现记录</td>
                    </tr>
                  </tbody>
                </table>
              </div>

              <el-pagination
                v-model:current-page="withdrawalPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="withdrawalTotal"
                layout="total, sizes, prev, pager, next"
                class="pagination"
                @size-change="loadWithdrawalHistory"
                @current-change="loadWithdrawalHistory"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 充值对话框 -->
    <el-dialog v-model="showDepositDialog" title="充值" width="500px">
      <div class="deposit-dialog">
        <el-form :model="depositForm" label-width="100px">
          <el-form-item label="选择币种">
            <el-select v-model="depositForm.currency" placeholder="请选择币种" style="width: 100%">
              <el-option
                v-for="wallet in wallets"
                :key="wallet.currency"
                :label="wallet.currency"
                :value="wallet.currency"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="充值地址">
            <el-input
              v-model="depositAddress"
              readonly
              class="address-input"
            >
              <template #append>
                <el-button @click="copyAddress(depositAddress)">复制</el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="二维码">
            <div class="qrcode-container">
              <div class="qrcode-placeholder">
                <el-icon size="80"><Picture /></el-icon>
                <p>扫码充值</p>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, inject } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, ArrowUp, ArrowDown, Search, Picture } from '@element-plus/icons-vue'
import api from '../api/http'
import type { Wallet, DepositRecord, WithdrawalRecord } from '../types'
import type { I18n } from '../i18n'
import dayjs from 'dayjs'

const i18n = inject<I18n>('i18n')!
const t = (path: string) => i18n.t(path)

const activeTab = ref('assets')
const wallets = ref<Wallet[]>([])
const deposits = ref<DepositRecord[]>([])
const withdrawals = ref<WithdrawalRecord[]>([])
const searchText = ref('')
const depositFilter = ref('')
const withdrawalFilter = ref('')

const depositPage = ref(1)
const withdrawalPage = ref(1)
const pageSize = ref(10)
const depositTotal = ref(0)
const withdrawalTotal = ref(0)

// UI状态
const showDepositDialog = ref(false)
const depositForm = ref({ currency: 'BTC' })
const depositAddress = ref('')
const valueChange = ref(2.34)

const totalAssets = computed(() => {
  return wallets.value.reduce((sum, w) => sum + Number(w.balance) * getCurrencyPrice(w.currency), 0).toFixed(2)
})

const availableAssets = computed(() => {
  return wallets.value.reduce((sum, w) => sum + Number(w.available) * getCurrencyPrice(w.currency), 0)
})

const frozenAssets = computed(() => {
  return wallets.value.reduce((sum, w) => sum + Number(w.frozen) * getCurrencyPrice(w.currency), 0)
})

const filteredWallets = computed(() => {
  if (!searchText.value) return wallets.value
  return wallets.value.filter(w =>
    w.currency.toLowerCase().includes(searchText.value.toLowerCase())
  )
})

const filteredDeposits = computed(() => {
  if (!depositFilter.value) return deposits.value
  return deposits.value.filter(d => d.status === depositFilter.value)
})

const filteredWithdrawals = computed(() => {
  if (!withdrawalFilter.value) return withdrawals.value
  return withdrawals.value.filter(w => w.status === withdrawalFilter.value)
})

// 获取币种价格
const getCurrencyPrice = (currency: string): number => {
  const prices: Record<string, number> = {
    'BTC': 68432.50,
    'ETH': 3678.90,
    'USDT': 1.0,
    'USDC': 1.0,
    'BNB': 592.34
  }
  return prices[currency] || 1.0
}

// 获取币种图标
const getCurrencyIcon = (currency: string): string => {
  const icons: Record<string, string> = {
    'BTC': '₿',
    'ETH': 'Ξ',
    'USDT': '₮',
    'USDC': '$',
    'BNB': 'B'
  }
  return icons[currency] || currency.charAt(0)
}

// 获取币种名称
const getCurrencyName = (currency: string): string => {
  const names: Record<string, string> = {
    'BTC': 'Bitcoin',
    'ETH': 'Ethereum',
    'USDT': 'Tether',
    'USDC': 'USD Coin',
    'BNB': 'Binance Coin'
  }
  return names[currency] || currency
}

// 格式化余额
const formatBalance = (balance: number | string): string => {
  const num = Number(balance)
  if (num === 0) return '0'
  if (num < 0.0001) return num.toFixed(8)
  if (num < 1) return num.toFixed(6)
  return num.toFixed(4)
}

// 格式化哈希
const formatHash = (hash: string): string => {
  if (!hash) return '-'
  return hash.length > 16 ? hash.substring(0, 8) + '...' + hash.substring(hash.length - 8) : hash
}

// 格式化地址
const formatAddress = (address: string): string => {
  if (!address) return '-'
  return address.length > 20 ? address.substring(0, 10) + '...' + address.substring(address.length - 10) : address
}

// 复制到剪贴板
const copyHash = (hash: string) => {
  navigator.clipboard.writeText(hash).then(() => {
    ElMessage.success('哈希已复制到剪贴板')
  })
}

const copyAddress = (address: string) => {
  navigator.clipboard.writeText(address).then(() => {
    ElMessage.success('地址已复制到剪贴板')
  })
}

// 获取状态文本
const getStatusText = (status: string): string => {
  const statusMap: Record<string, string> = {
    'PENDING': '待确认',
    'CONFIRMED': '已完成',
    'FAILED': '失败',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

/**
 * 刷新钱包数据
 */
const refreshWallets = () => {
  loadWallets()
  ElMessage.success('数据已刷新')
}

/**
 * 选择钱包
 */
const selectWallet = (wallet: Wallet) => {
  // 可以在这里添加选择钱包的逻辑
}

/**
 * 处理充值
 */
const handleDeposit = (currency: string) => {
  depositForm.value.currency = currency
  depositAddress.value = `1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa` // 模拟地址
  showDepositDialog.value = true
}

/**
 * 处理提现
 */
const handleWithdraw = (currency: string) => {
  // 跳转到提现页面
  window.location.href = `/withdraw?currency=${currency}`
}

/**
 * 获取用户钱包列表
 */
const loadWallets = async () => {
  try {
    const response = await api.get<Wallet[]>('/wallet/list')
    if (response.data) {
      wallets.value = response.data
    }
  } catch (error) {
    // 使用模拟数据
    wallets.value = [
      {
        id: 1,
        currency: 'BTC',
        balance: '0.12345678',
        frozen: '0.00000000',
        available: '0.12345678'
      },
      {
        id: 2,
        currency: 'ETH',
        balance: '2.34567890',
        frozen: '0.10000000',
        available: '2.24567890'
      },
      {
        id: 3,
        currency: 'USDT',
        balance: '1234.56789000',
        frozen: '100.00000000',
        available: '1134.56789000'
      },
      {
        id: 4,
        currency: 'USDC',
        balance: '567.89012300',
        frozen: '0.00000000',
        available: '567.89012300'
      }
    ]
  }
}

/**
 * 获取充值历史
 */
const loadDepositHistory = async () => {
  try {
    const response = await api.get<any>('/wallet/deposit-history', {
      params: {
        page: depositPage.value - 1,
        size: pageSize.value
      }
    })
    if (response.data) {
      deposits.value = response.data.content || []
      depositTotal.value = response.data.totalElements || 0
    }
  } catch (error) {
    // 使用模拟数据
    deposits.value = [
      {
        id: 1,
        currency: 'BTC',
        amount: '0.01234567',
        status: 'CONFIRMED',
        txHash: 'a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6',
        createdAt: Date.now() - 86400000
      },
      {
        id: 2,
        currency: 'ETH',
        amount: '1.23456789',
        status: 'PENDING',
        txHash: null,
        createdAt: Date.now() - 3600000
      }
    ]
    depositTotal.value = deposits.value.length
  }
}

/**
 * 获取提现历史
 */
const loadWithdrawalHistory = async () => {
  try {
    const response = await api.get<any>('/wallet/withdrawal-history', {
      params: {
        page: withdrawalPage.value - 1,
        size: pageSize.value
      }
    })
    if (response.data) {
      withdrawals.value = response.data.content || []
      withdrawalTotal.value = response.data.totalElements || 0
    }
  } catch (error) {
    // 使用模拟数据
    withdrawals.value = [
      {
        id: 1,
        currency: 'USDT',
        amount: '100.00000000',
        status: 'CONFIRMED',
        address: '1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa',
        createdAt: Date.now() - 172800000
      },
      {
        id: 2,
        currency: 'BTC',
        amount: '0.00500000',
        status: 'PENDING',
        address: 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh',
        createdAt: Date.now() - 7200000
      }
    ]
    withdrawalTotal.value = withdrawals.value.length
  }
}

/**
 * 取消提现
 */
const cancelWithdrawal = async (withdrawalId: number) => {
  try {
    await ElMessageBox.confirm(
      '确认要取消这笔提现吗？',
      '确认操作',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await api.post(`/wallet/withdrawal/${withdrawalId}/cancel`, {})
    ElMessage.success('提现已取消')
    loadWithdrawalHistory()
  } catch (error: any) {
    if (error === 'cancel') {
      return
    }
    ElMessage.error('取消提现失败')
  }
}

/**
 * 格式化日期
 */
const formatDate = (timestamp: number) => {
  return dayjs(timestamp).format('YYYY-MM-DD HH:mm:ss')
}

/**
 * 获取状态类型
 */
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': 'info',
    'CONFIRMED': 'success',
    'FAILED': 'danger',
    'CANCELLED': 'warning'
  }
  return statusMap[status] || 'info'
}

onMounted(() => {
  loadWallets()
  loadDepositHistory()
  loadWithdrawalHistory()

  // 模拟价格变化
  setInterval(() => {
    valueChange.value += (Math.random() - 0.5) * 0.1
  }, 5000)
})
</script>

<style scoped lang="scss">
.wallet-page {
  min-height: 100vh;
  background: var(--bg-primary);
  padding: 20px;
}

.wallet-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.wallet-overview {
  .overview-header {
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

    .overview-actions {
      display: flex;
      gap: 12px;
    }
  }

  .total-assets-card {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 16px;
    padding: 32px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: var(--gradient-primary);
    }

    .card-content {
      flex: 1;
      z-index: 2;
    }

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 16px;

      .label {
        font-size: 14px;
        color: var(--text-secondary);
        font-weight: 600;
      }

      .value-usdt {
        font-size: 16px;
        color: var(--color-primary);
        font-weight: 700;
        padding: 4px 8px;
        background: rgba(9, 105, 218, 0.1);
        border-radius: 4px;
      }
    }

    .total-value {
      font-size: 48px;
      font-weight: 700;
      color: var(--text-primary);
      font-variant-numeric: tabular-nums;
      margin-bottom: 12px;
    }

    .value-change {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      font-weight: 600;

      &.positive {
        color: var(--color-buy);
      }

      &.negative {
        color: var(--color-sell);
      }
    }

    .card-chart {
      flex: 0 0 200px;
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;

      .mini-chart {
        width: 100%;
        height: 80px;
        position: relative;

        .chart-line {
          position: absolute;
          top: 50%;
          left: 0;
          right: 0;
          height: 2px;
          background: var(--gradient-primary);
          transform: translateY(-50%);
          border-radius: 1px;

          &::before {
            content: '';
            position: absolute;
            left: 0;
            top: -10px;
            width: 30%;
            height: 20px;
            background: linear-gradient(135deg, transparent 0%, var(--color-primary) 100%);
            clip-path: polygon(0 50%, 25% 0, 50% 40%, 75% 20%, 100% 60%, 100% 80%, 0 80%);
          }
        }
      }
    }
  }
}

.wallet-content {
  .wallet-tabs {
    ::v-deep .el-tabs__header {
      background: var(--card-bg);
      border: 1px solid var(--card-border);
      border-radius: 12px 12px 0 0;
      margin: 0;

      .el-tabs__nav {
        border: none;
        padding: 0 20px;
      }

      .el-tabs__item {
        color: var(--text-secondary);
        border: none;
        padding: 16px 24px;
        font-weight: 600;
        font-size: 14px;

        &.is-active {
          color: var(--color-primary);
          background: transparent;
          border-bottom: 2px solid var(--color-primary);
        }

        &:hover {
          color: var(--text-primary);
        }
      }
    }

    ::v-deep .el-tabs__content {
      background: var(--card-bg);
      border: 1px solid var(--card-border);
      border-top: none;
      border-radius: 0 0 12px 12px;
      padding: 24px;
    }
  }
}

.assets-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    h3 {
      margin: 0;
      font-size: 18px;
      color: var(--text-primary);
      font-weight: 600;
    }

    .header-actions {
      display: flex;
      gap: 12px;
      align-items: center;

      .search-input {
        width: 200px;

        ::v-deep .el-input__inner {
          background: var(--input-bg);
          border: 1px solid var(--input-border);
          color: var(--text-primary);

          &:hover,
          &:focus {
            border-color: var(--input-focus);
          }
        }
      }
    }
  }

  .wallet-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 20px;
    margin-bottom: 32px;
  }

  .wallet-card {
    background: var(--bg-surface);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 20px;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--border-accent);
      transform: translateY(-2px);
      box-shadow: var(--shadow-md);
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      .currency-info {
        display: flex;
        align-items: center;
        gap: 12px;

        .currency-icon {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          background: var(--color-primary);
          color: var(--text-inverse);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 18px;
          font-weight: 700;
        }

        .currency-details {
          display: flex;
          flex-direction: column;

          .currency-symbol {
            font-size: 16px;
            font-weight: 700;
            color: var(--text-primary);
          }

          .currency-name {
            font-size: 12px;
            color: var(--text-tertiary);
          }
        }
      }

      .card-actions {
        display: flex;
        gap: 8px;

        .action-btn {
          padding: 6px 12px;
          font-size: 12px;
          border-radius: 6px;

          &.deposit-btn {
            background: var(--color-buy);
            border-color: var(--color-buy);
            color: var(--text-inverse);

            &:hover {
              background: var(--btn-buy-hover);
            }
          }

          &.withdraw-btn {
            background: var(--color-sell);
            border-color: var(--color-sell);
            color: var(--text-inverse);

            &:hover {
              background: var(--btn-sell-hover);
            }
          }
        }
      }
    }

    .balance-info {
      display: flex;
      flex-direction: column;
      gap: 8px;
      margin-bottom: 16px;

      .balance-row {
        display: flex;
        justify-content: space-between;
        align-items: center;

        &.available {
          .balance-value {
            color: var(--color-buy);
            font-weight: 600;
          }
        }

        .balance-label {
          font-size: 13px;
          color: var(--text-secondary);
        }

        .balance-value {
          font-size: 14px;
          color: var(--text-primary);
          font-family: 'Monaco', 'Courier New', monospace;
          font-variant-numeric: tabular-nums;

          &.frozen {
            color: var(--color-warning);
          }
        }
      }
    }

    .card-value {
      padding-top: 12px;
      border-top: 1px solid var(--border-secondary);

      .usd-value {
        font-size: 13px;
        color: var(--text-tertiary);
      }
    }
  }

  .assets-summary {
    background: var(--bg-surface);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    padding: 20px;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 24px;

    .summary-item {
      display: flex;
      flex-direction: column;
      gap: 8px;

      .label {
        font-size: 13px;
        color: var(--text-secondary);
      }

      .value {
        font-size: 20px;
        font-weight: 700;
        color: var(--text-primary);
        font-variant-numeric: tabular-nums;
      }
    }
  }
}

.history-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    h3 {
      margin: 0;
      font-size: 18px;
      color: var(--text-primary);
      font-weight: 600;
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .history-table-container {
    background: var(--bg-surface);
    border: 1px solid var(--card-border);
    border-radius: 12px;
    overflow: hidden;
    margin-bottom: 20px;
  }

  .history-table {
    width: 100%;
    border-collapse: collapse;

    thead {
      background: var(--table-header-bg);

      th {
        padding: 16px;
        text-align: left;
        font-size: 12px;
        color: var(--text-tertiary);
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        border-bottom: 1px solid var(--border-primary);
      }
    }

    tbody {
      tr {
        transition: background 0.2s ease;

        &:hover {
          background: var(--table-row-hover);
        }

        td {
          padding: 16px;
          border-bottom: 1px solid var(--border-secondary);
          color: var(--text-secondary);
          font-size: 14px;

          &.currency-cell {
            display: flex;
            align-items: center;
            gap: 8px;
            font-weight: 600;
            color: var(--text-primary);

            .currency-icon.small {
              width: 24px;
              height: 24px;
              font-size: 12px;
            }
          }

          &.amount-cell {
            font-family: 'Monaco', 'Courier New', monospace;
            font-variant-numeric: tabular-nums;
            font-weight: 600;

            .amount-value {
              color: var(--text-primary);
            }
          }

          &.hash-cell,
          &.address-cell {
            .hash-link,
            .address-text {
              font-family: 'Monaco', 'Courier New', monospace;
              font-size: 12px;
              color: var(--color-primary);
              cursor: pointer;
              transition: color 0.2s ease;

              &:hover {
                color: var(--color-primary-hover);
              }
            }

            .no-hash {
              color: var(--text-tertiary);
            }
          }

          &.date-cell {
            font-size: 13px;
            color: var(--text-tertiary);
          }

          &.action-cell {
            .cancel-btn {
              background: var(--color-sell);
              border-color: var(--color-sell);

              &:hover {
                background: var(--btn-sell-hover);
              }
            }

            .no-action {
              color: var(--text-tertiary);
            }
          }
        }
      }
    }

    .no-data {
      text-align: center;
      padding: 40px;
      color: var(--text-tertiary);
      font-size: 14px;
    }
  }

  .pagination {
    display: flex;
    justify-content: center;

    ::v-deep .el-pagination {
      --el-pagination-button-bg-color: var(--bg-surface);
      --el-pagination-hover-color: var(--color-primary);
      --el-pagination-text-color: var(--text-secondary);
    }
  }
}

.deposit-dialog {
  .address-input {
    ::v-deep .el-input__inner {
      font-family: 'Monaco', 'Courier New', monospace;
      font-variant-numeric: tabular-nums;
    }
  }

  .qrcode-container {
    display: flex;
    justify-content: center;

    .qrcode-placeholder {
      text-align: center;
      color: var(--text-tertiary);

      .el-icon {
        color: var(--color-primary);
      }
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .wallet-page {
    padding: 16px;
  }

  .total-assets-card {
    flex-direction: column;
    text-align: center;
    gap: 20px;

    .card-chart {
      flex: none;
      width: 100%;
    }
  }

  .wallet-grid {
    grid-template-columns: 1fr;
  }

  .assets-summary {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .history-table {
    font-size: 12px;

    thead th,
    tbody td {
      padding: 12px 8px;
    }
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch !important;

    .header-actions {
      justify-content: space-between;
    }
  }

  .wallet-card {
    .card-header {
      flex-direction: column;
      gap: 16px;
      align-items: flex-start;

      .card-actions {
        width: 100%;
        justify-content: center;
      }
    }
  }

  .history-table {
    thead th,
    tbody td {
      padding: 8px 4px;
      font-size: 12px;

      &.hash-cell,
      &.address-cell {
        .hash-link,
        .address-text {
          font-size: 10px;
        }
      }
    }
  }
}
</style>