<template>
  <div class="deposit-page">
    <div class="deposit-card">
      <h1>Deposit</h1>
      <el-form :model="form" label-width="120px" @submit.prevent="handleDeposit">
        <el-form-item label="Currency">
          <el-select v-model="form.currency" placeholder="Select currency">
            <el-option label="Bitcoin (BTC)" value="BTC" />
            <el-option label="Ethereum (ETH)" value="ETH" />
            <el-option label="USDT" value="USDT" />
            <el-option label="USDC" value="USDC" />
          </el-select>
        </el-form-item>

        <el-form-item label="Amount">
          <el-input
            v-model.number="form.amount"
            type="number"
            placeholder="Enter amount"
            step="0.00000001"
          />
        </el-form-item>

        <el-form-item label="TX Hash">
          <el-input
            v-model="form.txHash"
            placeholder="Enter transaction hash (optional)"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleDeposit" :loading="loading">
            Create Deposit
          </el-button>
        </el-form-item>
      </el-form>

      <div v-if="depositInfo" class="deposit-info">
        <h3>Deposit Information</h3>
        <p><strong>Status:</strong> {{ depositInfo.status }}</p>
        <p><strong>Amount:</strong> {{ depositInfo.amount }} {{ depositInfo.currency }}</p>
        <p v-if="depositInfo.txHash"><strong>TX Hash:</strong> <code>{{ depositInfo.txHash }}</code></p>
        <p><strong>Created:</strong> {{ formatDate(depositInfo.createdAt) }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton } from 'element-plus'
import { ElMessage } from 'element-plus'
import api from '../api/http'
import type { DepositRecord } from '../types'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const form = ref({
  currency: (route.query.currency as string) || 'BTC',
  amount: 0,
  txHash: ''
})

const loading = ref(false)
const depositInfo = ref<DepositRecord | null>(null)

/**
 * 创建充值
 */
const handleDeposit = async () => {
  if (!form.value.currency || !form.value.amount) {
    ElMessage.error('Please fill in all required fields')
    return
  }

  if (form.value.amount <= 0) {
    ElMessage.error('Amount must be greater than 0')
    return
  }

  loading.value = true
  try {
    const response = await api.post<DepositRecord>('/wallet/deposit', {
      currency: form.value.currency,
      amount: form.value.amount,
      txHash: form.value.txHash || null
    })

    if (response.data) {
      depositInfo.value = response.data
      ElMessage.success('Deposit created successfully')
      form.value.amount = 0
      form.value.txHash = ''
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to create deposit')
  } finally {
    loading.value = false
  }
}

/**
 * 格式化日期
 */
const formatDate = (timestamp: number) => {
  return dayjs(timestamp).format('YYYY-MM-DD HH:mm:ss')
}
</script>

<style scoped lang="scss">
.deposit-page {
  padding: 40px 20px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  min-height: 60vh;
}

.deposit-card {
  width: 100%;
  max-width: 500px;
  background: white;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  h1 {
    text-align: center;
    margin-bottom: 30px;
    color: #333;
  }

  .deposit-info {
    background: #f0f9ff;
    border-left: 4px solid #409eff;
    padding: 15px;
    border-radius: 4px;
    margin-top: 20px;

    h3 {
      margin: 0 0 15px 0;
      color: #333;
    }

    p {
      margin: 8px 0;
      color: #666;
      font-size: 14px;

      strong {
        color: #333;
      }

      code {
        background: #f5f5f5;
        padding: 2px 6px;
        border-radius: 3px;
        font-family: monospace;
        font-size: 12px;
        word-break: break-all;
      }
    }
  }
}
</style>
