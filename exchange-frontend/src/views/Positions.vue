<template>
  <div class="positions-container">
    <!-- Header -->
    <div class="page-header">
      <h1>头寸管理</h1>
      <el-button type="primary" @click="loadPositions">刷新</el-button>
    </div>

    <!-- Summary Cards -->
    <el-row :gutter="20" class="summary-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="总头寸数">
          <template #default>
            <div class="stat-value">{{ totalPositions }}</div>
          </template>
        </el-statistic>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="开仓头寸">
          <template #default>
            <div class="stat-value">{{ openCount }}</div>
          </template>
        </el-statistic>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="已平仓">
          <template #default>
            <div class="stat-value">{{ closedCount }}</div>
          </template>
        </el-statistic>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="已清算">
          <template #default>
            <div class="stat-value">{{ liquidatedCount }}</div>
          </template>
        </el-statistic>
      </el-col>
    </el-row>

    <!-- Filters -->
    <el-card class="filter-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>筛选条件</span>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-select
            v-model="filters.status"
            placeholder="选择状态"
            clearable
            @change="loadPositions"
          >
            <el-option label="全部" value="" />
            <el-option label="开仓" value="OPEN" />
            <el-option label="平仓中" value="CLOSING" />
            <el-option label="已平仓" value="CLOSED" />
            <el-option label="已清算" value="LIQUIDATED" />
          </el-select>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-select
            v-model="filters.side"
            placeholder="选择方向"
            clearable
            @change="loadPositions"
          >
            <el-option label="全部" value="" />
            <el-option label="多头 (LONG)" value="LONG" />
            <el-option label="空头 (SHORT)" value="SHORT" />
          </el-select>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-input
            v-model="filters.symbol"
            placeholder="交易对"
            clearable
            @change="loadPositions"
          />
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-button type="primary" @click="loadPositions">
            应用筛选
          </el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Positions Table -->
    <el-card class="table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>头寸列表</span>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @change="loadPositions"
          />
        </div>
      </template>

      <el-table
        :data="positions"
        style="width: 100%"
        stripe
        :default-sort="{ prop: 'openedAt', order: 'descending' }"
        v-loading="loading"
      >
        <!-- ID -->
        <el-table-column prop="id" label="ID" width="80" />

        <!-- Trading Pair & Direction -->
        <el-table-column label="交易对" width="120">
          <template #default="{ row }">
            <div>
              <div class="symbol-text">{{ row.symbol }}</div>
              <el-tag
                :type="row.side === 'LONG' ? 'success' : 'danger'"
                size="small"
                class="side-tag"
              >
                {{ row.side === 'LONG' ? '多头' : '空头' }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <!-- Leverage -->
        <el-table-column prop="leverage" label="杠杆" width="80">
          <template #default="{ row }">
            {{ row.leverage }}x
          </template>
        </el-table-column>

        <!-- Open Price -->
        <el-table-column label="开仓价格" width="120">
          <template #default="{ row }">
            {{ row.openPrice.toFixed(4) }}
          </template>
        </el-table-column>

        <!-- Current Price -->
        <el-table-column label="当前价格" width="120">
          <template #default="{ row }">
            <span v-if="row.status === 'OPEN'">
              {{ row.currentPrice.toFixed(4) }}
            </span>
            <span v-else-if="row.status === 'CLOSED'">
              {{ row.currentPrice.toFixed(4) }}
            </span>
            <span v-else-if="row.status === 'LIQUIDATED'">
              {{ row.liquidationPrice.toFixed(4) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <!-- Amount -->
        <el-table-column label="头寸数量" width="140">
          <template #default="{ row }">
            {{ row.amount.toFixed(8) }}
          </template>
        </el-table-column>

        <!-- Position Value -->
        <el-table-column label="头寸价值" width="120">
          <template #default="{ row }">
            {{ row.positionValue.toFixed(2) }} USDT
          </template>
        </el-table-column>

        <!-- Margin -->
        <el-table-column label="保证金" width="120">
          <template #default="{ row }">
            {{ row.initialMargin.toFixed(2) }} USDT
          </template>
        </el-table-column>

        <!-- Loan Amount -->
        <el-table-column label="借贷金额" width="120">
          <template #default="{ row }">
            {{ row.loanAmount.toFixed(2) }} USDT
          </template>
        </el-table-column>

        <!-- Interest -->
        <el-table-column label="已计利息" width="120">
          <template #default="{ row }">
            {{ row.interest.toFixed(4) }} USDT
          </template>
        </el-table-column>

        <!-- PnL -->
        <el-table-column label="PnL" width="140">
          <template #default="{ row }">
            <div class="pnl-display">
              <div :class="['pnl-value', row.pnl >= 0 ? 'profit' : 'loss']">
                {{ row.pnl >= 0 ? '+' : '' }}{{ row.pnl.toFixed(2) }} USDT
              </div>
              <div :class="['pnl-rate', row.pnlRate >= 0 ? 'profit' : 'loss']">
                {{ row.pnlRate >= 0 ? '+' : '' }}{{ (row.pnlRate * 100).toFixed(2) }}%
              </div>
            </div>
          </template>
        </el-table-column>

        <!-- Margin Rate -->
        <el-table-column label="保证金率" width="140">
          <template #default="{ row }">
            <el-progress
              v-if="row.status === 'OPEN'"
              :percentage="(row.marginRate * 100)"
              :color="getMarginRateColor(row.marginRate)"
              :status="row.marginRate < 0.1 ? 'exception' : undefined"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>

        <!-- Status -->
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ translateStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- Risk Level -->
        <el-table-column label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'OPEN'" :type="getRiskTagType(row.riskLevel)">
              {{ translateRiskLevel(row.riskLevel) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <!-- Opened At -->
        <el-table-column label="开仓时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.openedAt) }}
          </template>
        </el-table-column>

        <!-- Closed At -->
        <el-table-column label="平仓时间" width="180">
          <template #default="{ row }">
            {{ row.closedAt ? formatTime(row.closedAt) : '-' }}
          </template>
        </el-table-column>

        <!-- Actions -->
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'OPEN'"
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
      width="700px"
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
          <span :class="selectedPosition.pnl >= 0 ? 'profit' : 'loss'">
            {{ selectedPosition.pnl >= 0 ? '+' : ''
            }}{{ selectedPosition.pnl.toFixed(2) }} USDT
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="PnL 比率">
          <span :class="selectedPosition.pnlRate >= 0 ? 'profit' : 'loss'">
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
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedPosition.status)">
            {{ translateStatus(selectedPosition.status) }}
          </el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="开仓时间" :span="2">
          {{ formatTime(selectedPosition.openedAt) }}
        </el-descriptions-item>

        <el-descriptions-item v-if="selectedPosition.closedAt" label="平仓时间" :span="2">
          {{ formatTime(selectedPosition.closedAt) }}
        </el-descriptions-item>

        <el-descriptions-item
          v-if="selectedPosition.liquidatedAt"
          label="清算时间"
          :span="2"
        >
          {{ formatTime(selectedPosition.liquidatedAt) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import api from '../api/http';

// Types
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

// State
const positions = ref<LeveragePosition[]>([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const closingPosition = ref(false);
const closeDialogVisible = ref(false);
const detailsDialogVisible = ref(false);
const selectedPosition = ref<LeveragePosition | null>(null);

// Filters
const filters = ref({
  status: '',
  side: '',
  symbol: '',
});

// Form Data
const closeForm = ref({
  amount: 0,
  type: 'MARKET',
  targetPrice: null as number | null,
});

// Computed Properties
const totalPositions = computed(() => total.value);
const openCount = computed(() =>
  positions.value.filter((p) => p.status === 'OPEN').length
);
const closedCount = computed(() =>
  positions.value.filter((p) => p.status === 'CLOSED').length
);
const liquidatedCount = computed(() =>
  positions.value.filter((p) => p.status === 'LIQUIDATED').length
);

// Methods
function getStatusType(status: string): string {
  const map: Record<string, string> = {
    OPEN: 'success',
    CLOSING: 'warning',
    CLOSED: 'info',
    LIQUIDATED: 'danger',
  };
  return map[status] || 'info';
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

function translateRiskLevel(level: string): string {
  const map: Record<string, string> = {
    LOW: '低风险',
    MEDIUM: '中风险',
    HIGH: '高风险',
    CRITICAL: '危险',
  };
  return map[level] || level;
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

function getMarginRateColor(rate: number): string {
  if (rate > 0.25) return '#67C23A';
  if (rate > 0.15) return '#E6A23C';
  if (rate > 0.1) return '#F56C6C';
  return '#F56C6C';
}

function formatTime(timestamp: number): string {
  if (!timestamp) return '';
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN');
}

async function loadPositions() {
  loading.value = true;

  try {
    const params: any = {
      page: currentPage.value - 1,
      size: pageSize.value,
    };

    if (filters.value.status) {
      params.status = filters.value.status;
    }
    if (filters.value.side) {
      params.side = filters.value.side;
    }
    if (filters.value.symbol) {
      params.symbol = filters.value.symbol;
    }

    const response = await api.get('/leverage/positions', {
      params,
    });

    positions.value = response.data.content || [];
    total.value = response.data.totalElements || 0;
  } catch (error) {
    console.error('Failed to load positions:', error);
    ElMessage.error('加载头寸列表失败');
  } finally {
    loading.value = false;
  }
}

function resetFilters() {
  filters.value.status = '';
  filters.value.side = '';
  filters.value.symbol = '';
  currentPage.value = 1;
  loadPositions();
}

function showCloseDialog(position: LeveragePosition) {
  selectedPosition.value = position;
  closeForm.value.amount = position.amount;
  closeForm.value.type = 'MARKET';
  closeForm.value.targetPrice = null;
  closeDialogVisible.value = true;
}

function resetCloseForm() {
  closeForm.value.amount = 0;
  closeForm.value.type = 'MARKET';
  closeForm.value.targetPrice = null;
  selectedPosition.value = null;
}

async function handleClosePosition() {
  if (!selectedPosition.value) return;

  if (!closeForm.value.amount || closeForm.value.amount <= 0) {
    ElMessage.error('平仓数量必须大于 0');
    return;
  }

  closingPosition.value = true;

  try {
    await api.post('/leverage/positions/close', {
      position_id: selectedPosition.value.id,
      amount: closeForm.value.amount,
      target_price: closeForm.value.targetPrice,
      type: closeForm.value.type,
    });

    ElMessage.success('平仓成功');
    closeDialogVisible.value = false;

    // Reload data
    await loadPositions();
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
  loadPositions();
});
</script>

<style scoped lang="scss">
.positions-container {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h1 {
      margin: 0;
      font-size: 24px;
    }
  }

  .summary-cards {
    margin-bottom: 20px;

    :deep(.el-statistic) {
      padding: 20px;
      background: #f5f7fa;
      border-radius: 4px;
    }

    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #303133;
    }
  }

  .filter-card,
  .table-card {
    margin-bottom: 20px;
    border-radius: 4px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .symbol-text {
    font-weight: 500;
    margin-bottom: 4px;
  }

  .side-tag {
    margin-top: 4px;
  }

  .pnl-display {
    .pnl-value {
      font-weight: 500;
      margin-bottom: 4px;

      &.profit {
        color: #67c23a;
      }

      &.loss {
        color: #f56c6c;
      }
    }

    .pnl-rate {
      font-size: 12px;
      color: #909399;

      &.profit {
        color: #67c23a;
      }

      &.loss {
        color: #f56c6c;
      }
    }
  }

  .help-text {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }

  .profit {
    color: #67c23a;
  }

  .loss {
    color: #f56c6c;
  }
}
</style>
