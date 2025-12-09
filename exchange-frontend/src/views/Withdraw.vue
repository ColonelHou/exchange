<template>
  <div class="withdraw-page">
    <div class="withdraw-card">
      <h1>Withdraw</h1>
      <el-form :model="form" label-width="120px" @submit.prevent="handleWithdraw">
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

        <el-form-item label="Address">
          <el-input
            v-model="form.address"
            placeholder="Enter withdrawal address"
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="form.confirmed">
            I confirm the withdrawal address
          </el-checkbox>
        </el-form-item>

        <el-form-item>
          <el-button
            type="danger"
            @click="handleWithdraw"
            :loading="loading"
            :disabled="!form.confirmed"
          >
            Withdraw
          </el-button>
        </el-form-item>
      </el-form>

      <div v-if="withdrawalInfo" class="withdrawal-info">
        <h3>Withdrawal Information</h3>
        <p><strong>Status:</strong> {{ withdrawalInfo.status }}</p>
        <p><strong>Amount:</strong> {{ withdrawalInfo.amount }} {{ withdrawalInfo.currency }}</p>
        <p><strong>Address:</strong> <code>{{ withdrawalInfo.address }}</code></p>
        <p v-if="withdrawalInfo.fee"><strong>Fee:</strong> {{ withdrawalInfo.fee }} {{ withdrawalInfo.currency }}</p>
        <p><strong>Created:</strong> {{ formatDate(withdrawalInfo.createdAt) }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton, ElCheckbox } from 'element-plus'
import { ElMessage } from 'element-plus'
import api from '../api/http'
import type { WithdrawalRecord } from '../types'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const form = ref({
  currency: (route.query.currency as string) || 'BTC',
  amount: 0,
  address: '',
  confirmed: false
})

const loading = ref(false)
const withdrawalInfo = ref<WithdrawalRecord | null>(null)

/**
 * 创建提现
 */
const handleWithdraw = async () => {
  if (!form.value.currency || !form.value.amount || !form.value.address) {
    ElMessage.error('Please fill in all required fields')
    return
  }

  if (form.value.amount <= 0) {
    ElMessage.error('Amount must be greater than 0')
    return
  }

  if (!form.value.confirmed) {
    ElMessage.error('Please confirm the withdrawal address')
    return
  }

  loading.value = true
  try {
    const response = await api.post<WithdrawalRecord>('/wallet/withdrawal', {
      currency: form.value.currency,
      amount: form.value.amount,
      address: form.value.address
    })

    if (response.data) {
      withdrawalInfo.value = response.data
      ElMessage.success('Withdrawal created successfully')
      form.value.amount = 0
      form.value.address = ''
      form.value.confirmed = false
    }
  } catch (error: any) {
    ElMessage.error(error.message || 'Failed to create withdrawal')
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
.withdraw-page {
  padding: 40px 20px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  min-height: 60vh;
}

.withdraw-card {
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

  .withdrawal-info {
    background: #fff7e6;
    border-left: 4px solid #e6a23c;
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
