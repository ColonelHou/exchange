<template>
  <div class="leverage-trade-container">
    <el-row :gutter="20">
      <!-- Left Panel: Open Position -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="open-position-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">开仓</span>
            </div>
          </template>

          <el-form :model="openForm" label-width="100px" class="open-form">
            <!-- Trading Pair -->
            <el-form-item label="交易对">
              <el-select
                v-model="openForm.tradingPairId"
                placeholder="选择交易对"
                filterable
              >
                <el-option
                  v-for="pair in tradingPairs"
                  :key="pair.id"
                  :label="pair.symbol"
                  :value="pair.id"
                />
              </el-select>
            </el-form-item>

            <!-- Direction -->
            <el-form-item label="方向">
              <el-button-group>
                <el-button
                  :type="openForm.side === 'LONG' ? 'success' : 'info'"
                  @click="openForm.side = 'LONG'"
                >
                  多头 (LONG)
                </el-button>
                <el-button
                  :type="openForm.side === 'SHORT' ? 'danger' : 'info'"
                  @click="openForm.side = 'SHORT'"
                >
                  空头 (SHORT)
                </el-button>
              </el-button-group>
            </el-form-item>

            <!-- Leverage -->
            <el-form-item label="杠杆">
              <el-select v-model="openForm.leverage" placeholder="选择杠杆倍数">
                <el-option label="2x" :value="2" />
                <el-option label="3x" :value="3" />
                <el-option label="5x" :value="5" />
                <el-option label="10x" :value="10" />
              </el-select>
            </el-form-item>

            <!-- Margin Input -->
            <el-form-item label="保证金 (USDT)">
              <el-input
                v-model.number="openForm.margin"
                type="number"
                placeholder="输入保证金额"
                @input="updateCalculations"
              />
              <div class="help-text">最小 10 USDT</div>
            </el-form-item>

            <!-- Calculated Info -->
            <el-divider />

            <div class="calculation-info">
              <div class="info-row">
                <span class="label">借贷金额:</span>
                <span class="value">{{ borrowAmount.toFixed(2) }} USDT</span>
              </div>
              <div class="info-row">
                <span class="label">总头寸金额:</span>
                <span class="value">{{ totalAmount.toFixed(2) }} USDT</span>
              </div>
              <div class="info-row">
                <span class="label">日利息:</span>
                <span class="value">{{ dailyInterest.toFixed(4) }} USDT</span>
              </div>
              <div class="info-row">
                <span class="label">清算线:</span>
                <span class="value">5%</span>
              </div>
            </div>

            <!-- Warning -->
            <el-alert
              v-if="openForm.leverage > 5"
              title="高杠杆风险"
              type="warning"
              :closable="false"
              class="warning-alert"
              description="高杠杆可能导致快速损失。请确保了解风险。"
            />

            <!-- Order Type -->
            <el-form-item label="订单类型">
              <el-select v-model="openForm.orderType" placeholder="选择订单类型">
                <el-option label="市价单" value="MARKET" />
                <el-option label="限价单" value="LIMIT" />
              </el-select>
            </el-form-item>

            <!-- Target Price (for LIMIT orders) -->
            <el-form-item v-if="openForm.orderType === 'LIMIT'" label="目标价格">
              <el-input
                v-model.number="openForm.targetPrice"
                type="number"
                placeholder="输入限价价格"
              />
            </el-form-item>

            <!-- Stop Loss -->
            <el-form-item label="止损价格 (可选)">
              <el-input
                v-model.number="openForm.stopLossPrice"
                type="number"
                placeholder="输入止损价格"
              />
            </el-form-item>

            <!-- Take Profit -->
            <el-form-item label="止盈价格 (可选)">
              <el-input
                v-model.number="openForm.takeProfitPrice"
                type="number"
                placeholder="输入止盈价格"
              />
            </el-form-item>

            <!-- Submit Button -->
            <el-form-item>
              <el-button
                type="primary"
                @click="handleOpenPosition"
                :loading="openingPosition"
                class="submit-btn"
              >
                开仓
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- Right Panel: Risk Information -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <!-- Risk Score Card -->
        <el-card class="risk-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">风险信息</span>
            </div>
          </template>

          <div class="risk-info">
            <div class="risk-score-section">
              <div class="score-title">风险评分</div>
              <div class="score-display">
                <el-progress
                  :percentage="riskSummary.riskScore"
                  :status="getRiskScoreStatus"
                  :color="getRiskColor(riskSummary.riskScore)"
                />
                <div class="score-value">{{ riskSummary.riskScore }}/100</div>
              </div>
              <div v-if="riskSummary.riskScore > 70" class="critical-warning">
                ⚠️ 风险警告：您的风险评分很高，请谨慎操作
              </div>
            </div>

            <el-divider />

            <div class="position-stats">
              <div class="stat-item">
                <div class="stat-label">总头寸数</div>
                <div class="stat-value">{{ riskSummary.totalPositions }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">危险头寸</div>
                <div class="stat-value critical">{{ riskSummary.criticalPositions }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">高风险头寸</div>
                <div class="stat-value high">{{ riskSummary.highRiskPositions }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">中风险头寸</div>
                <div class="stat-value medium">{{ riskSummary.mediumRiskPositions }}</div>
              </div>
            </div>

            <el-divider />

            <div class="margin-info">
              <div class="info-item">
                <span class="label">保证金使用率:</span>
                <el-progress
                  :percentage="(riskSummary.marginUtilization * 100)"
                  :color="getMarginColor(riskSummary.marginUtilization)"
                />
              </div>
              <div class="info-item">
                <span class="label">总 PnL:</span>
                <span
                  :class="[
                    'value',
                    riskSummary.totalPnL >= 0 ? 'profit' : 'loss',
                  ]"
                >
                  {{ riskSummary.totalPnL >= 0 ? '+' : ''
                  }}{{ riskSummary.totalPnL.toFixed(2) }} USDT
                </span>
              </div>
              <div class="info-item">
                <span class="label">最大回撤:</span>
                <span class="value">{{ riskSummary.maxDrawdown.toFixed(4) }}</span>
              </div>
            </div>

            <el-divider />

            <div class="borrow-info">
              <div class="info-title">借贷信息</div>
              <div class="info-item">
                <span class="label">日利率:</span>
                <span class="value">0.01%</span>
              </div>
              <div class="info-item">
                <span class="label">可借额度:</span>
                <span class="value">{{ borrowLimit.toFixed(2) }} USDT</span>
              </div>
              <div class="info-item">
                <span class="label">清算线:</span>
                <span class="value">5%</span>
              </div>
              <div v-if="riskSummary.isOverLeveraged" class="over-leveraged-warning">
                ⚠️ 警告：您已超过杠杆比例，请立即平仓部分头寸
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Open Positions Table -->
    <el-card class="positions-table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">开仓头寸 ({{ openPositions.length }})</span>
          <el-button type="primary" size="small" @click="loadOpenPositions">
            刷新
          </el-button>
        </div>
      </template>

      <el-table
        :data="openPositions"
        style="width: 100%"
        stripe
        :default-sort="{ prop: 'openedAt', order: 'descending' }"
      >
        <el-table-column prop="symbol" label="交易对" width="120" />

        <el-table-column label="方向" width="100">
          <template #default="{ row }">
            <el-tag :type="row.side === 'LONG' ? 'success' : 'danger'">
              {{ row.side === 'LONG' ? '多头' : '空头' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="leverage" label="杠杆" width="80" />

        <el-table-column label="价格" width="120">
          <template #default="{ row }">
            <div class="price-info">
              <div>开: {{ row.openPrice.toFixed(4) }}</div>
              <div>现: {{ row.currentPrice.toFixed(4) }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="amount" label="数量" width="100">
          <template #default="{ row }">
            {{ row.amount.toFixed(8) }}
          </template>
        </el-table-column>

        <el-table-column label="PnL" width="120">
          <template #default="{ row }">
            <div class="pnl-info">
              <div :class="['pnl-value', row.pnl >= 0 ? 'profit' : 'loss']">
                {{ row.pnl >= 0 ? '+' : ''}}{{ row.pnl.toFixed(2) }} USDT
              </div>
              <div :class="['pnl-rate', row.pnlRate >= 0 ? 'profit' : 'loss']">
                {{ row.pnlRate >= 0 ? '+' : ''}}{{ (row.pnlRate * 100).toFixed(2) }}%
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="保证金率" width="140">
          <template #default="{ row }">
            <el-progress
              :percentage="(row.marginRate * 100)"
              :color="getMarginRateColor(row.marginRate)"
              :status="row.marginRate < 0.1 ? 'exception' : undefined"
            />
          </template>
        </el-table-column>

        <el-table-column label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">
              {{ translateRiskLevel(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="showCloseDialog(row)"
            >
              平仓
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="showDetailsDialog(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Close Position Dialog -->
    <el-dialog
      v-model="closeDialogVisible"
      title="平仓"
      width="500px"
      @close="resetCloseForm"
    >
      <el-form v-if="selectedPosition" :model="closeForm" label-width="100px">
        <el-form-item label="交易对">
          <el-input :value="selectedPosition.symbol" disabled />
        </el-form-item>

        <el-form-item label="当前价格">
          <el-input
            :value="selectedPosition.currentPrice.toFixed(4)"
            disabled
          />
        </el-form-item>

        <el-form-item label="当前 PnL">
          <el-input
            :value="`${selectedPosition.pnl >= 0 ? '+' : ''}${selectedPosition.pnl.toFixed(2)} USDT`"
            disabled
          />
        </el-form-item>

        <el-divider />

        <el-form-item label="平仓数量">
          <el-input-number
            v-model="closeForm.amount"
            :max="selectedPosition.amount"
            :min="0.00000001"
            :step="selectedPosition.amount / 100"
            controls-position="right"
          />
          <div class="help-text">
            最大: {{ selectedPosition.amount.toFixed(8) }}
          </div>
        </el-form-item>

        <el-form-item label="订单类型">
          <el-select v-model="closeForm.type" placeholder="选择订单类型">
            <el-option label="市价单" value="MARKET" />
            <el-option label="限价单" value="LIMIT" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="closeForm.type === 'LIMIT'" label="平仓价格">
          <el-input
            v-model.number="closeForm.targetPrice"
            type="number"
            placeholder="输入限价价格"
          />
        </el-form-item>

        <el-checkbox v-model="closeForm.isLiquidation">
          强制清算
        </el-checkbox>
      </el-form>

      <template #footer>
        <el-button @click="closeDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleClosePosition"
          :loading="closingPosition"
        >
          确认平仓
        </el-button>
      </template>
    </el-dialog>

    <!-- Position Details Dialog -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="头寸详情"
      width="600px"
    >
      <el-descriptions v-if="selectedPosition" :column="2" border>
        <el-descriptions-item label="头寸 ID">
          {{ selectedPosition.id }}
        </el-descriptions-item>
        <el-descriptions-item label="交易对">
          {{ selectedPosition.symbol }}
        </el-descriptions-item>

        <el-descriptions-item label="方向">
          <el-tag :type="selectedPosition.side === 'LONG' ? 'success' : 'danger'">
            {{ selectedPosition.side === 'LONG' ? '多头' : '空头' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="杠杆">
          {{ selectedPosition.leverage }}x
        </el-descriptions-item>

        <el-descriptions-item label="开仓价格">
          {{ selectedPosition.openPrice.toFixed(8) }}
        </el-descriptions-item>
        <el-descriptions-item label="当前价格">
          {{ selectedPosition.currentPrice.toFixed(8) }}
        </el-descriptions-item>

        <el-descriptions-item label="头寸数量">
          {{ selectedPosition.amount.toFixed(8) }}
        </el-descriptions-item>
        <el-descriptions-item label="头寸价值">
          {{ selectedPosition.positionValue.toFixed(2) }} USDT
        </el-descriptions-item>

        <el-descriptions-item label="初始保证金">
          {{ selectedPosition.initialMargin.toFixed(2) }} USDT
        </el-descriptions-item>
        <el-descriptions-item label="权益">
          {{ selectedPosition.equity.toFixed(2) }} USDT
        </el-descriptions-item>

        <el-descriptions-item label="借贷金额">
          {{ selectedPosition.loanAmount.toFixed(2) }} USDT
        </el-descriptions-item>
        <el-descriptions-item label="已计利息">
          {{ selectedPosition.interest.toFixed(4) }} USDT
        </el-descriptions-item>

        <el-descriptions-item label="已实现 PnL">
          <span
            :class="[
              selectedPosition.pnl >= 0 ? 'profit' : 'loss',
            ]"
          >
            {{ selectedPosition.pnl >= 0 ? '+' : ''
            }}{{ selectedPosition.pnl.toFixed(2) }} USDT
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="PnL 比率">
          <span
            :class="[
              selectedPosition.pnlRate >= 0 ? 'profit' : 'loss',
            ]"
          >
            {{ selectedPosition.pnlRate >= 0 ? '+' : ''
            }}{{ (selectedPosition.pnlRate * 100).toFixed(2) }}%
          </span>
        </el-descriptions-item>

        <el-descriptions-item label="保证金率">
          {{ (selectedPosition.marginRate * 100).toFixed(2) }}%
        </el-descriptions-item>
        <el-descriptions-item label="维持保证金率">
          5%
        </el-descriptions-item>

        <el-descriptions-item label="清算价格">
          {{ selectedPosition.liquidationPrice.toFixed(8) }}
        </el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskTagType(selectedPosition.riskLevel)">
            {{ translateRiskLevel(selectedPosition.riskLevel) }}
          </el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="开仓时间" :span="2">
          {{ formatTime(selectedPosition.openedAt) }}
        </el-descriptions-item>

        <el-descriptions-item label="状态" :span="2">
          <el-tag>{{ translateStatus(selectedPosition.status) }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import api from '../api/http';

// Types
interface TradingPair {
  id: number;
  symbol: string;
  lastPrice: number;
  amountPrecision: number;
}

interface LeveragePosition {
  id: number;
  userId: number;
  tradingPairId: number;
  symbol: string;
  leverage: number;
  side: string;
  openPrice: number;
  currentPrice: number;
  amount: number;
  loanAmount: number;
  interest: number;
  status: string;
  marginRate: number;
  initialMargin: number;
  maintenanceMarginRate: number;
  liquidationPrice: number;
  pnl: number;
  pnlRate: number;
  openedAt: number;
  closedAt: number | null;
  liquidatedAt: number | null;
  positionValue: number;
  equity: number;
  riskLevel: string;
}

interface RiskSummary {
  riskScore: number;
  totalPositions: number;
  criticalPositions: number;
  highRiskPositions: number;
  mediumRiskPositions: number;
  totalPnL: number;
  maxDrawdown: number;
  marginUtilization: number;
  isOverLeveraged: boolean;
}

// State
const tradingPairs = ref<TradingPair[]>([]);
const openPositions = ref<LeveragePosition[]>([]);
const riskSummary = ref<RiskSummary>({
  riskScore: 0,
  totalPositions: 0,
  criticalPositions: 0,
  highRiskPositions: 0,
  mediumRiskPositions: 0,
  totalPnL: 0,
  maxDrawdown: 0,
  marginUtilization: 0,
  isOverLeveraged: false,
});
const borrowLimit = ref(1000000);

const openingPosition = ref(false);
const closingPosition = ref(false);
const closeDialogVisible = ref(false);
const detailsDialogVisible = ref(false);
const selectedPosition = ref<LeveragePosition | null>(null);

// Form Data
const openForm = reactive({
  tradingPairId: null as number | null,
  leverage: 2,
  side: 'LONG',
  margin: 100,
  orderType: 'MARKET',
  targetPrice: null as number | null,
  stopLossPrice: null as number | null,
  takeProfitPrice: null as number | null,
});

const closeForm = reactive({
  amount: 0,
  type: 'MARKET',
  targetPrice: null as number | null,
  isLiquidation: false,
});

// Computed Properties
const borrowAmount = computed(() => {
  if (!openForm.margin) return 0;
  return openForm.margin * (openForm.leverage - 1);
});

const totalAmount = computed(() => {
  return openForm.margin + borrowAmount.value;
});

const dailyInterest = computed(() => {
  return borrowAmount.value * 0.0001; // 0.01% daily
});

const getRiskScoreStatus = computed(() => {
  if (riskSummary.value.riskScore < 30) return 'success';
  if (riskSummary.value.riskScore < 70) return undefined;
  return 'exception';
});

// Methods
function updateCalculations() {
  // Trigger reactivity
}

function getRiskColor(score: number): string {
  if (score < 30) return '#67C23A';
  if (score < 70) return '#E6A23C';
  return '#F56C6C';
}

function getMarginColor(utilization: number): string {
  if (utilization < 0.5) return '#67C23A';
  if (utilization < 0.8) return '#E6A23C';
  return '#F56C6C';
}

function getMarginRateColor(rate: number): string {
  if (rate > 0.25) return '#67C23A';
  if (rate > 0.15) return '#E6A23C';
  if (rate > 0.1) return '#F56C6C';
  return '#F56C6C';
}

function getRiskTagType(level: string): string {
  switch (level) {
    case 'LOW':
      return 'success';
    case 'MEDIUM':
      return 'warning';
    case 'HIGH':
      return 'danger';
    case 'CRITICAL':
      return 'danger';
    default:
      return 'info';
  }
}

function translateRiskLevel(level: string): string {
  const map: Record<string, string> = {
    LOW: '低风险',
    MEDIUM: '中风险',
    HIGH: '高风险',
    CRITICAL: '危险',
  };
  return map[level] || level;
}

function translateStatus(status: string): string {
  const map: Record<string, string> = {
    OPEN: '开仓',
    CLOSING: '平仓中',
    CLOSED: '已平仓',
    LIQUIDATED: '已清算',
  };
  return map[status] || status;
}

function formatTime(timestamp: number): string {
  if (!timestamp) return '';
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN');
}

async function loadTradingPairs() {
  try {
    const response = await api.get('/market/trading-pairs');
    tradingPairs.value = response.data;
  } catch (error) {
    console.error('Failed to load trading pairs:', error);
  }
}

async function loadOpenPositions() {
  try {
    const response = await api.get('/leverage/positions/open');
    openPositions.value = response.data;
  } catch (error) {
    console.error('Failed to load open positions:', error);
    ElMessage.error('加载开仓头寸失败');
  }
}

async function loadRiskSummary() {
  try {
    const response = await api.get('/leverage/risk/summary');
    riskSummary.value = response.data;
  } catch (error) {
    console.error('Failed to load risk summary:', error);
  }
}

async function loadBorrowLimit() {
  try {
    const response = await api.get('/leverage/borrow-limit');
    borrowLimit.value = response.data;
  } catch (error) {
    console.error('Failed to load borrow limit:', error);
  }
}

async function handleOpenPosition() {
  if (!openForm.tradingPairId) {
    ElMessage.error('请选择交易对');
    return;
  }

  if (!openForm.margin || openForm.margin < 10) {
    ElMessage.error('保证金不能少于 10 USDT');
    return;
  }

  openingPosition.value = true;

  try {
    const response = await api.post('/leverage/positions/open', {
      trading_pair_id: openForm.tradingPairId,
      leverage: openForm.leverage,
      side: openForm.side,
      margin: openForm.margin,
      order_type: openForm.orderType,
      target_price: openForm.targetPrice,
      stop_loss_price: openForm.stopLossPrice,
      take_profit_price: openForm.takeProfitPrice,
    });

    ElMessage.success('头寸开仓成功');

    // Reset form
    openForm.margin = 100;
    openForm.leverage = 2;
    openForm.side = 'LONG';
    openForm.targetPrice = null;
    openForm.stopLossPrice = null;
    openForm.takeProfitPrice = null;

    // Reload data
    await loadOpenPositions();
    await loadRiskSummary();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '开仓失败');
  } finally {
    openingPosition.value = false;
  }
}

function showCloseDialog(position: LeveragePosition) {
  selectedPosition.value = position;
  closeForm.amount = position.amount;
  closeForm.type = 'MARKET';
  closeForm.targetPrice = null;
  closeForm.isLiquidation = false;
  closeDialogVisible.value = true;
}

function resetCloseForm() {
  closeForm.amount = 0;
  closeForm.type = 'MARKET';
  closeForm.targetPrice = null;
  closeForm.isLiquidation = false;
  selectedPosition.value = null;
}

async function handleClosePosition() {
  if (!selectedPosition.value) return;

  if (!closeForm.amount || closeForm.amount <= 0) {
    ElMessage.error('平仓数量必须大于 0');
    return;
  }

  closingPosition.value = true;

  try {
    const response = await api.post('/leverage/positions/close', {
      position_id: selectedPosition.value.id,
      amount: closeForm.amount,
      target_price: closeForm.targetPrice,
      type: closeForm.type,
      is_liquidation: closeForm.isLiquidation,
    });

    ElMessage.success('平仓成功');
    closeDialogVisible.value = false;

    // Reload data
    await loadOpenPositions();
    await loadRiskSummary();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '平仓失败');
  } finally {
    closingPosition.value = false;
  }
}

function showDetailsDialog(position: LeveragePosition) {
  selectedPosition.value = position;
  detailsDialogVisible.value = true;
}

// Lifecycle
onMounted(() => {
  loadTradingPairs();
  loadOpenPositions();
  loadRiskSummary();
  loadBorrowLimit();
});
</script>

<style scoped lang="scss">
.leverage-trade-container {
  padding: 20px;

  .open-position-card,
  .risk-card,
  .positions-table-card {
    margin-bottom: 20px;
    border-radius: 4px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title {
      font-size: 16px;
      font-weight: 500;
    }
  }

  .open-form {
    .help-text {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }

    .calculation-info {
      padding: 0 12px;

      .info-row {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;
        font-size: 14px;

        .label {
          color: #606266;
        }

        .value {
          font-weight: 500;
          color: #303133;
        }
      }
    }

    .warning-alert {
      margin-bottom: 12px;
    }

    .submit-btn {
      width: 100%;
    }
  }

  .risk-info {
    .risk-score-section {
      .score-title {
        font-size: 14px;
        color: #606266;
        margin-bottom: 12px;
      }

      .score-display {
        margin-bottom: 12px;

        .score-value {
          text-align: center;
          font-size: 24px;
          font-weight: bold;
          margin-top: 8px;
        }
      }

      .critical-warning {
        color: #f56c6c;
        font-size: 12px;
        margin-top: 8px;
      }
    }

    .position-stats {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
      margin-bottom: 12px;

      .stat-item {
        text-align: center;
        padding: 12px;
        background: #f5f7fa;
        border-radius: 4px;

        .stat-label {
          font-size: 12px;
          color: #909399;
        }

        .stat-value {
          font-size: 20px;
          font-weight: bold;
          color: #303133;
          margin-top: 4px;

          &.critical {
            color: #f56c6c;
          }

          &.high {
            color: #e6a23c;
          }

          &.medium {
            color: #e6a23c;
          }
        }
      }
    }

    .margin-info,
    .borrow-info {
      .info-title {
        font-size: 14px;
        color: #606266;
        margin-bottom: 12px;
        font-weight: 500;
      }

      .info-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        font-size: 13px;

        .label {
          color: #606266;
        }

        .value {
          font-weight: 500;

          &.profit {
            color: #67c23a;
          }

          &.loss {
            color: #f56c6c;
          }
        }
      }
    }

    .over-leveraged-warning {
      color: #f56c6c;
      font-size: 12px;
      margin-top: 8px;
    }
  }

  .positions-table-card {
    .price-info {
      font-size: 12px;

      div {
        line-height: 1.5;
      }
    }

    .pnl-info {
      font-size: 12px;

      .pnl-value {
        font-weight: 500;

        &.profit {
          color: #67c23a;
        }

        &.loss {
          color: #f56c6c;
        }
      }

      .pnl-rate {
        color: #909399;

        &.profit {
          color: #67c23a;
        }

        &.loss {
          color: #f56c6c;
        }
      }
    }
  }

  .profit {
    color: #67c23a;
  }

  .loss {
    color: #f56c6c;
  }
}

@media (max-width: 768px) {
  .leverage-trade-container {
    padding: 12px;

    .risk-info {
      .position-stats {
        grid-template-columns: repeat(2, 1fr);
      }
    }
  }
}
</style>
