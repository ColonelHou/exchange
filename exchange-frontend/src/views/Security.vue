<template>
  <div class="security-page">
    <div class="page-header">
      <h1>{{ $t('nav.security') }}</h1>
      <p class="page-description">管理您的账户安全设置，保护您的资产安全</p>
    </div>

    <!-- Password Change Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><Lock /></el-icon>
          密码管理
        </h2>
        <p class="section-desc">定期更改密码可以提高账户安全性</p>
      </div>

      <div class="section-content">
        <div class="security-item">
          <div class="item-info">
            <div class="item-title">登录密码</div>
            <div class="item-desc">上次修改时间：{{ lastPasswordChange }}</div>
          </div>
          <el-button type="primary" @click="dialogVisible.password = true">
            修改密码
          </el-button>
        </div>
      </div>
    </div>

    <!-- Two-Factor Authentication Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><Unlock /></el-icon>
          双重认证 (2FA)
        </h2>
        <p class="section-desc">添加额外的安全层，防止未经授权的访问</p>
      </div>

      <div class="section-content">
        <div class="security-item">
          <div class="item-info">
            <div class="item-title">
              Google Authenticator
              <el-tag v-if="twoFactorEnabled" type="success" size="small">已启用</el-tag>
              <el-tag v-else type="info" size="small">未启用</el-tag>
            </div>
            <div class="item-desc">
              {{ twoFactorEnabled ? '使用Google Authenticator进行双重验证' : '建议启用双重认证以提高安全性' }}
            </div>
          </div>
          <el-button
            v-if="!twoFactorEnabled"
            type="primary"
            @click="dialogVisible.enable2FA = true"
          >
            启用2FA
          </el-button>
          <el-button
            v-else
            type="danger"
            plain
            @click="dialogVisible.disable2FA = true"
          >
            禁用2FA
          </el-button>
        </div>

        <div v-if="twoFactorEnabled" class="security-item">
          <div class="item-info">
            <div class="item-title">备用代码</div>
            <div class="item-desc">保存这些代码，以便在丢失验证器时恢复访问</div>
          </div>
          <el-button @click="generateBackupCodes">
            生成备用代码
          </el-button>
        </div>
      </div>
    </div>

    <!-- Login Devices Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><Monitor /></el-icon>
          登录设备管理
        </h2>
        <p class="section-desc">管理已授权的登录设备</p>
      </div>

      <div class="section-content">
        <div class="devices-list">
          <div
            v-for="device in loginDevices"
            :key="device.id"
            class="device-card"
            :class="{ 'current-device': device.isCurrent }"
          >
            <div class="device-icon">
              <el-icon size="24">
                <Monitor v-if="device.type === 'desktop'" />
                <Iphone v-else-if="device.type === 'mobile'" />
                <Laptop v-else />
              </el-icon>
            </div>
            <div class="device-info">
              <div class="device-name">
                {{ device.name }}
                <el-tag v-if="device.isCurrent" type="success" size="small">当前设备</el-tag>
              </div>
              <div class="device-meta">
                <span>{{ device.location }}</span>
                <span>{{ device.ip }}</span>
              </div>
              <div class="device-time">最后活动：{{ device.lastActive }}</div>
            </div>
            <div class="device-actions">
              <el-button
                v-if="!device.isCurrent"
                type="danger"
                text
                @click="logoutDevice(device.id)"
              >
                注销
              </el-button>
            </div>
          </div>
        </div>

        <div class="section-footer">
          <el-button type="danger" plain @click="logoutAllDevices">
            注销所有其他设备
          </el-button>
        </div>
      </div>
    </div>

    <!-- Security Logs Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><Document /></el-icon>
          安全日志
        </h2>
        <p class="section-desc">查看最近的账户活动记录</p>
      </div>

      <div class="section-content">
        <el-table :data="securityLogs" style="width: 100%">
          <el-table-column prop="time" label="时间" width="180" />
          <el-table-column prop="action" label="操作" width="200">
            <template #default="{ row }">
              <el-tag :type="getLogType(row.action)" size="small">
                {{ row.action }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="ip" label="IP地址" width="150" />
          <el-table-column prop="location" label="位置" width="150" />
          <el-table-column prop="device" label="设备" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '成功' ? 'success' : 'danger'" size="small">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div class="table-pagination">
          <el-pagination
            v-model:current-page="logsCurrentPage"
            v-model:page-size="logsPageSize"
            :total="securityLogs.length"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleLogsSizeChange"
            @current-change="handleLogsCurrentChange"
          />
        </div>
      </div>
    </div>

    <!-- Whitelist Address Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><List /></el-icon>
          提现地址白名单
        </h2>
        <p class="section-desc">只允许向白名单地址提现，提高资金安全性</p>
      </div>

      <div class="section-content">
        <div class="security-item">
          <div class="item-info">
            <div class="item-title">
              白名单功能
              <el-tag v-if="whitelistEnabled" type="success" size="small">已启用</el-tag>
              <el-tag v-else type="info" size="small">未启用</el-tag>
            </div>
            <div class="item-desc">
              {{ whitelistEnabled ? '启用后只能向白名单地址提现' : '启用白名单后可以防止资金被提现到未知地址' }}
            </div>
          </div>
          <el-switch
            v-model="whitelistEnabled"
            @change="handleWhitelistToggle"
          />
        </div>

        <div v-if="whitelistEnabled" class="whitelist-section">
          <div class="whitelist-header">
            <h3>白名单地址列表</h3>
            <el-button type="primary" @click="dialogVisible.addAddress = true">
              添加地址
            </el-button>
          </div>

          <div class="whitelist-list">
            <div
              v-for="address in whitelistAddresses"
              :key="address.id"
              class="whitelist-item"
            >
              <div class="address-info">
                <div class="address-label">{{ address.label }}</div>
                <div class="address-value">
                  <el-tag>{{ address.coin }}</el-tag>
                  <span class="address-hash">{{ address.address }}</span>
                </div>
                <div class="address-meta">
                  添加时间：{{ address.addedAt }} |
                  最后使用：{{ address.lastUsed || '从未使用' }}
                </div>
              </div>
              <div class="address-actions">
                <el-button
                  type="danger"
                  text
                  @click="removeWhitelistAddress(address.id)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Anti-Phishing Code Section -->
    <div class="security-section">
      <div class="section-header">
        <h2>
          <el-icon><Warning /></el-icon>
          防钓鱼码
        </h2>
        <p class="section-desc">设置防钓鱼码，帮助您识别真实的平台邮件</p>
      </div>

      <div class="section-content">
        <div class="security-item">
          <div class="item-info">
            <div class="item-title">
              防钓鱼码
              <el-tag v-if="antiPhishingCode" type="success" size="small">已设置</el-tag>
              <el-tag v-else type="warning" size="small">未设置</el-tag>
            </div>
            <div class="item-desc">
              {{ antiPhishingCode ? `当前防钓鱼码：${antiPhishingCode}` : '设置防钓鱼码后，平台发送的所有邮件都会包含此码' }}
            </div>
          </div>
          <el-button type="primary" @click="dialogVisible.antiPhishing = true">
            {{ antiPhishingCode ? '修改' : '设置' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- Password Change Dialog -->
    <el-dialog
      v-model="dialogVisible.password"
      title="修改密码"
      width="500px"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="120px"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input
            v-model="passwordForm.currentPassword"
            type="password"
            placeholder="请输入当前密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
          <div class="password-strength">
            <span>密码强度：</span>
            <el-tag :type="getPasswordStrengthType(passwordStrength)" size="small">
              {{ getPasswordStrengthText(passwordStrength) }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.password = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading.password"
          @click="handleChangePassword"
        >
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <!-- Enable 2FA Dialog -->
    <el-dialog
      v-model="dialogVisible.enable2FA"
      title="启用双重认证"
      width="500px"
    >
      <div class="twofa-setup">
        <el-steps :active="twoFAStep" align-center>
          <el-step title="扫描二维码" />
          <el-step title="输入验证码" />
          <el-step title="保存备用码" />
        </el-steps>

        <div v-if="twoFAStep === 0" class="twofa-step">
          <p>使用Google Authenticator扫描下方二维码：</p>
          <div class="qrcode-container">
            <el-image :src="twoFAQRCode" style="width: 200px; height: 200px;" />
          </div>
          <div class="secret-key">
            <span>手动输入密钥：</span>
            <el-input v-model="twoFASecret" readonly>
              <template #append>
                <el-button @click="copyToClipboard(twoFASecret)">复制</el-button>
              </template>
            </el-input>
          </div>
          <el-button type="primary" @click="twoFAStep = 1">下一步</el-button>
        </div>

        <div v-if="twoFAStep === 1" class="twofa-step">
          <p>请输入Google Authenticator生成的6位验证码：</p>
          <el-input
            v-model="twoFACode"
            placeholder="请输入6位验证码"
            maxlength="6"
            style="width: 200px;"
          />
          <div class="step-actions">
            <el-button @click="twoFAStep = 0">上一步</el-button>
            <el-button
              type="primary"
              :loading="loading.twoFA"
              @click="handleEnable2FA"
            >
              验证并启用
            </el-button>
          </div>
        </div>

        <div v-if="twoFAStep === 2" class="twofa-step">
          <p>请妥善保管以下备用代码，每个代码只能使用一次：</p>
          <div class="backup-codes">
            <div v-for="code in backupCodes" :key="code" class="backup-code">
              {{ code }}
            </div>
          </div>
          <el-button type="primary" @click="downloadBackupCodes">
            下载备用代码
          </el-button>
          <el-button @click="dialogVisible.enable2FA = false">
            完成
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- Disable 2FA Dialog -->
    <el-dialog
      v-model="dialogVisible.disable2FA"
      title="禁用双重认证"
      width="500px"
    >
      <el-alert
        title="警告"
        type="warning"
        description="禁用双重认证会降低您账户的安全性，请谨慎操作。"
        :closable="false"
        style="margin-bottom: 20px;"
      />

      <el-form label-width="120px">
        <el-form-item label="验证码">
          <el-input
            v-model="disable2FACode"
            placeholder="请输入6位验证码"
            maxlength="6"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.disable2FA = false">取消</el-button>
        <el-button
          type="danger"
          :loading="loading.disable2FA"
          @click="handleDisable2FA"
        >
          确认禁用
        </el-button>
      </template>
    </el-dialog>

    <!-- Add Whitelist Address Dialog -->
    <el-dialog
      v-model="dialogVisible.addAddress"
      title="添加白名单地址"
      width="500px"
    >
      <el-form
        ref="addressFormRef"
        :model="addressForm"
        :rules="addressRules"
        label-width="100px"
      >
        <el-form-item label="币种" prop="coin">
          <el-select v-model="addressForm.coin" placeholder="请选择币种">
            <el-option label="BTC" value="BTC" />
            <el-option label="ETH" value="ETH" />
            <el-option label="USDT" value="USDT" />
            <el-option label="BNB" value="BNB" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址标签" prop="label">
          <el-input
            v-model="addressForm.label"
            placeholder="为地址设置一个备注名称"
          />
        </el-form-item>
        <el-form-item label="提现地址" prop="address">
          <el-input
            v-model="addressForm.address"
            placeholder="请输入提现地址"
          />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <el-input
            v-model="addressForm.code"
            placeholder="请输入邮箱验证码"
          >
            <template #append>
              <el-button
                :disabled="addressCodeCountdown > 0"
                @click="sendAddressVerificationCode"
              >
                {{ addressCodeCountdown > 0 ? `${addressCodeCountdown}s` : '发送验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.addAddress = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading.addAddress"
          @click="handleAddAddress"
        >
          添加
        </el-button>
      </template>
    </el-dialog>

    <!-- Anti-Phishing Code Dialog -->
    <el-dialog
      v-model="dialogVisible.antiPhishing"
      title="设置防钓鱼码"
      width="500px"
    >
      <el-form label-width="120px">
        <el-form-item label="防钓鱼码">
          <el-input
            v-model="newAntiPhishingCode"
            placeholder="请输入4-20个字符"
            maxlength="20"
          />
          <div class="form-tip">
            建议使用字母和数字的组合，便于识别
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.antiPhishing = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading.antiPhishing"
          @click="handleSetAntiPhishing"
        >
          确认设置
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Lock,
  Unlock,
  Monitor,
  Iphone,
  Laptop,
  Document,
  List,
  Warning
} from '@element-plus/icons-vue'

interface LoginDevice {
  id: string
  name: string
  type: 'desktop' | 'mobile' | 'tablet'
  location: string
  ip: string
  lastActive: string
  isCurrent: boolean
}

interface SecurityLog {
  id: string
  time: string
  action: string
  ip: string
  location: string
  device: string
  status: string
}

interface WhitelistAddress {
  id: string
  coin: string
  label: string
  address: string
  addedAt: string
  lastUsed?: string
}

// Form refs
const passwordFormRef = ref<FormInstance>()
const addressFormRef = ref<FormInstance>()

// Dialog visibility
const dialogVisible = reactive({
  password: false,
  enable2FA: false,
  disable2FA: false,
  addAddress: false,
  antiPhishing: false
})

// Loading states
const loading = reactive({
  password: false,
  twoFA: false,
  disable2FA: false,
  addAddress: false,
  antiPhishing: false
})

// Password management
const lastPasswordChange = ref('2025-11-15 14:30:00')
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordStrength = computed(() => {
  const password = passwordForm.newPassword
  if (!password) return 0

  let strength = 0
  if (password.length >= 8) strength++
  if (password.length >= 12) strength++
  if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++
  if (/\d/.test(password)) strength++
  if (/[^a-zA-Z0-9]/.test(password)) strength++

  return strength
})

const passwordRules: FormRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少为8位', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value === passwordForm.currentPassword) {
          callback(new Error('新密码不能与当前密码相同'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const getPasswordStrengthType = (strength: number) => {
  if (strength <= 2) return 'danger'
  if (strength <= 3) return 'warning'
  return 'success'
}

const getPasswordStrengthText = (strength: number) => {
  if (strength <= 2) return '弱'
  if (strength <= 3) return '中'
  return '强'
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate((valid) => {
    if (valid) {
      loading.password = true

      // Simulate API call
      setTimeout(() => {
        loading.password = false
        dialogVisible.password = false
        ElMessage.success('密码修改成功')

        // Reset form
        passwordForm.currentPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
        passwordFormRef.value?.resetFields()

        // Update last change time
        lastPasswordChange.value = new Date().toLocaleString('zh-CN')
      }, 1500)
    }
  })
}

// Two-factor authentication
const twoFactorEnabled = ref(false)
const twoFAStep = ref(0)
const twoFAQRCode = ref('https://via.placeholder.com/200x200?text=QR+Code')
const twoFASecret = ref('JBSWY3DPEHPK3PXP')
const twoFACode = ref('')
const disable2FACode = ref('')
const backupCodes = ref<string[]>([])

const handleEnable2FA = async () => {
  if (twoFACode.value.length !== 6) {
    ElMessage.warning('请输入6位验证码')
    return
  }

  loading.twoFA = true

  // Simulate API call
  setTimeout(() => {
    loading.twoFA = false
    twoFactorEnabled.value = true
    twoFAStep.value = 2

    // Generate backup codes
    backupCodes.value = Array.from({ length: 8 }, () =>
      Math.random().toString(36).substring(2, 10).toUpperCase()
    )

    ElMessage.success('双重认证已启用')
  }, 1500)
}

const handleDisable2FA = async () => {
  if (disable2FACode.value.length !== 6) {
    ElMessage.warning('请输入6位验证码')
    return
  }

  loading.disable2FA = true

  // Simulate API call
  setTimeout(() => {
    loading.disable2FA = false
    dialogVisible.disable2FA = false
    twoFactorEnabled.value = false
    ElMessage.success('双重认证已禁用')
    disable2FACode.value = ''
  }, 1500)
}

const generateBackupCodes = () => {
  ElMessageBox.confirm(
    '生成新的备用代码将使旧代码失效，是否继续？',
    '确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    backupCodes.value = Array.from({ length: 8 }, () =>
      Math.random().toString(36).substring(2, 10).toUpperCase()
    )

    // Show backup codes in a dialog
    ElMessage.success('备用代码已生成')
  })
}

const downloadBackupCodes = () => {
  const content = backupCodes.value.join('\n')
  const blob = new Blob([content], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '2fa-backup-codes.txt'
  a.click()
  URL.revokeObjectURL(url)

  ElMessage.success('备用代码已下载')
}

// Login devices
const loginDevices = ref<LoginDevice[]>([
  {
    id: '1',
    name: 'MacBook Pro',
    type: 'desktop',
    location: '上海, 中国',
    ip: '112.80.248.76',
    lastActive: '刚刚',
    isCurrent: true
  },
  {
    id: '2',
    name: 'iPhone 15 Pro',
    type: 'mobile',
    location: '上海, 中国',
    ip: '112.80.248.77',
    lastActive: '2小时前',
    isCurrent: false
  },
  {
    id: '3',
    name: 'Windows PC',
    type: 'desktop',
    location: '北京, 中国',
    ip: '123.125.114.144',
    lastActive: '1天前',
    isCurrent: false
  }
])

const logoutDevice = (deviceId: string) => {
  ElMessageBox.confirm(
    '确定要注销该设备吗？注销后该设备需要重新登录。',
    '确认注销',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    loginDevices.value = loginDevices.value.filter(d => d.id !== deviceId)
    ElMessage.success('设备已注销')
  })
}

const logoutAllDevices = () => {
  ElMessageBox.confirm(
    '确定要注销所有其他设备吗？这将强制所有其他设备重新登录。',
    '确认注销',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    loginDevices.value = loginDevices.value.filter(d => d.isCurrent)
    ElMessage.success('已注销所有其他设备')
  })
}

// Security logs
const logsCurrentPage = ref(1)
const logsPageSize = ref(10)
const securityLogs = ref<SecurityLog[]>([
  {
    id: '1',
    time: '2025-12-07 10:30:15',
    action: '登录成功',
    ip: '112.80.248.76',
    location: '上海',
    device: 'MacBook Pro',
    status: '成功'
  },
  {
    id: '2',
    time: '2025-12-07 08:15:42',
    action: '修改密码',
    ip: '112.80.248.76',
    location: '上海',
    device: 'MacBook Pro',
    status: '成功'
  },
  {
    id: '3',
    time: '2025-12-06 23:45:30',
    action: '登录失败',
    ip: '192.168.1.100',
    location: '未知',
    device: 'Unknown',
    status: '失败'
  },
  {
    id: '4',
    time: '2025-12-06 18:20:10',
    action: '提现',
    ip: '112.80.248.77',
    location: '上海',
    device: 'iPhone 15 Pro',
    status: '成功'
  },
  {
    id: '5',
    time: '2025-12-06 15:30:00',
    action: '充值',
    ip: '112.80.248.76',
    location: '上海',
    device: 'MacBook Pro',
    status: '成功'
  },
  {
    id: '6',
    time: '2025-12-06 12:10:25',
    action: '启用2FA',
    ip: '112.80.248.76',
    location: '上海',
    device: 'MacBook Pro',
    status: '成功'
  },
  {
    id: '7',
    time: '2025-12-05 20:15:40',
    action: '添加白名单地址',
    ip: '112.80.248.76',
    location: '上海',
    device: 'MacBook Pro',
    status: '成功'
  },
  {
    id: '8',
    time: '2025-12-05 16:45:20',
    action: '登录成功',
    ip: '123.125.114.144',
    location: '北京',
    device: 'Windows PC',
    status: '成功'
  }
])

const getLogType = (action: string) => {
  const typeMap: Record<string, string> = {
    '登录成功': 'success',
    '登录失败': 'danger',
    '修改密码': 'warning',
    '提现': 'info',
    '充值': 'info',
    '启用2FA': 'success',
    '添加白名单地址': 'info'
  }
  return typeMap[action] || 'info'
}

const handleLogsSizeChange = (val: number) => {
  logsPageSize.value = val
}

const handleLogsCurrentChange = (val: number) => {
  logsCurrentPage.value = val
}

// Whitelist addresses
const whitelistEnabled = ref(false)
const whitelistAddresses = ref<WhitelistAddress[]>([
  {
    id: '1',
    coin: 'BTC',
    label: '我的冷钱包',
    address: 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh',
    addedAt: '2025-12-01 10:00:00',
    lastUsed: '2025-12-05 18:30:00'
  },
  {
    id: '2',
    coin: 'ETH',
    label: '交易所账户',
    address: '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb',
    addedAt: '2025-12-02 14:20:00'
  }
])

const addressForm = reactive({
  coin: '',
  label: '',
  address: '',
  code: ''
})

const addressRules: FormRules = {
  coin: [
    { required: true, message: '请选择币种', trigger: 'change' }
  ],
  label: [
    { required: true, message: '请输入地址标签', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入提现地址', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const addressCodeCountdown = ref(0)

const handleWhitelistToggle = (value: boolean) => {
  if (value) {
    ElMessage.success('白名单功能已启用')
  } else {
    ElMessageBox.confirm(
      '关闭白名单功能后，可以向任何地址提现，是否确认关闭？',
      '确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      ElMessage.success('白名单功能已关闭')
    }).catch(() => {
      whitelistEnabled.value = true
    })
  }
}

const sendAddressVerificationCode = () => {
  addressCodeCountdown.value = 60

  const timer = setInterval(() => {
    addressCodeCountdown.value--
    if (addressCodeCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)

  ElMessage.success('验证码已发送到您的邮箱')
}

const handleAddAddress = async () => {
  if (!addressFormRef.value) return

  await addressFormRef.value.validate((valid) => {
    if (valid) {
      loading.addAddress = true

      // Simulate API call
      setTimeout(() => {
        loading.addAddress = false
        dialogVisible.addAddress = false

        whitelistAddresses.value.push({
          id: String(whitelistAddresses.value.length + 1),
          coin: addressForm.coin,
          label: addressForm.label,
          address: addressForm.address,
          addedAt: new Date().toLocaleString('zh-CN')
        })

        ElMessage.success('白名单地址添加成功')

        // Reset form
        addressForm.coin = ''
        addressForm.label = ''
        addressForm.address = ''
        addressForm.code = ''
        addressFormRef.value?.resetFields()
      }, 1500)
    }
  })
}

const removeWhitelistAddress = (id: string) => {
  ElMessageBox.confirm(
    '确定要删除该白名单地址吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    whitelistAddresses.value = whitelistAddresses.value.filter(a => a.id !== id)
    ElMessage.success('白名单地址已删除')
  })
}

// Anti-phishing code
const antiPhishingCode = ref('SAFE2025')
const newAntiPhishingCode = ref('')

const handleSetAntiPhishing = () => {
  if (!newAntiPhishingCode.value || newAntiPhishingCode.value.length < 4) {
    ElMessage.warning('请输入4-20个字符的防钓鱼码')
    return
  }

  loading.antiPhishing = true

  // Simulate API call
  setTimeout(() => {
    loading.antiPhishing = false
    dialogVisible.antiPhishing = false
    antiPhishingCode.value = newAntiPhishingCode.value
    ElMessage.success('防钓鱼码设置成功')
    newAntiPhishingCode.value = ''
  }, 1500)
}

// Utility functions
const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
}

onMounted(() => {
  // Initialize component
})
</script>

<style scoped lang="scss">
.security-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 32px;

  h1 {
    font-size: 28px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 8px;
  }

  .page-description {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

.security-section {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid var(--el-border-color);

  .section-header {
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    h2 {
      font-size: 18px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin-bottom: 8px;
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .section-desc {
      font-size: 13px;
      color: var(--el-text-color-secondary);
      margin: 0;
    }
  }

  .section-content {
    .security-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16px;
      border-radius: 6px;
      background: var(--el-fill-color-blank);
      margin-bottom: 12px;

      &:last-child {
        margin-bottom: 0;
      }

      .item-info {
        flex: 1;

        .item-title {
          font-size: 15px;
          font-weight: 500;
          color: var(--el-text-color-primary);
          margin-bottom: 6px;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .item-desc {
          font-size: 13px;
          color: var(--el-text-color-secondary);
        }
      }
    }
  }

  .section-footer {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid var(--el-border-color-lighter);
  }
}

.danger-section {
  border-color: var(--el-color-danger-light-5);
  background: var(--el-color-danger-light-9);
}

// Devices
.devices-list {
  .device-card {
    display: flex;
    align-items: center;
    padding: 16px;
    border-radius: 8px;
    background: var(--el-fill-color-blank);
    margin-bottom: 12px;
    border: 1px solid var(--el-border-color-lighter);
    transition: all 0.3s;

    &:hover {
      border-color: var(--el-color-primary);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    &.current-device {
      border-color: var(--el-color-success);
      background: var(--el-color-success-light-9);
    }

    .device-icon {
      margin-right: 16px;
      color: var(--el-color-primary);
    }

    .device-info {
      flex: 1;

      .device-name {
        font-size: 15px;
        font-weight: 500;
        color: var(--el-text-color-primary);
        margin-bottom: 8px;
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .device-meta {
        font-size: 13px;
        color: var(--el-text-color-secondary);
        margin-bottom: 4px;

        span {
          margin-right: 12px;
        }
      }

      .device-time {
        font-size: 12px;
        color: var(--el-text-color-placeholder);
      }
    }

    .device-actions {
      margin-left: 16px;
    }
  }
}

// Whitelist
.whitelist-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-lighter);

  .whitelist-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      font-size: 16px;
      font-weight: 500;
      color: var(--el-text-color-primary);
      margin: 0;
    }
  }

  .whitelist-list {
    .whitelist-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16px;
      border-radius: 6px;
      background: var(--el-fill-color-blank);
      border: 1px solid var(--el-border-color-lighter);
      margin-bottom: 12px;

      .address-info {
        flex: 1;

        .address-label {
          font-size: 15px;
          font-weight: 500;
          color: var(--el-text-color-primary);
          margin-bottom: 8px;
        }

        .address-value {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 6px;

          .address-hash {
            font-family: 'Courier New', monospace;
            font-size: 13px;
            color: var(--el-text-color-regular);
          }
        }

        .address-meta {
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }
      }

      .address-actions {
        margin-left: 16px;
      }
    }
  }
}

// 2FA Setup
.twofa-setup {
  padding: 20px 0;

  .twofa-step {
    margin-top: 30px;
    text-align: center;

    p {
      margin-bottom: 20px;
      color: var(--el-text-color-regular);
    }

    .qrcode-container {
      display: flex;
      justify-content: center;
      margin: 20px 0;
    }

    .secret-key {
      margin: 20px 0;
      text-align: left;

      span {
        display: block;
        margin-bottom: 8px;
        font-size: 14px;
        color: var(--el-text-color-secondary);
      }
    }

    .backup-codes {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
      margin: 20px 0;
      max-width: 400px;
      margin-left: auto;
      margin-right: auto;

      .backup-code {
        padding: 12px;
        background: var(--el-fill-color-light);
        border-radius: 6px;
        font-family: 'Courier New', monospace;
        font-size: 14px;
        font-weight: 600;
        color: var(--el-text-color-primary);
        border: 1px solid var(--el-border-color);
      }
    }

    .step-actions {
      margin-top: 20px;
      display: flex;
      justify-content: center;
      gap: 12px;
    }
  }
}

// Password strength
.password-strength {
  margin-top: 8px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 8px;

  span {
    color: var(--el-text-color-secondary);
  }
}

// Form tips
.form-tip {
  margin-top: 6px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

// Table pagination
.table-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
