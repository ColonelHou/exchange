<template>
  <div class="apikeys-page">
    <div class="page-header">
      <div class="header-content">
        <div>
          <h1>{{ $t('nav.apiKeys') }}</h1>
          <p class="page-description">创建和管理用于程序化交易的API密钥</p>
        </div>
        <el-button
          type="primary"
          size="large"
          @click="dialogVisible.createKey = true"
        >
          <el-icon><Plus /></el-icon>
          创建API密钥
        </el-button>
      </div>
    </div>

    <!-- Security Notice -->
    <el-alert
      title="安全提示"
      type="warning"
      :closable="false"
      show-icon
    >
      <p>• API密钥相当于您的账户密码，请妥善保管，切勿泄露给他人</p>
      <p>• 建议为不同用途创建不同的API密钥，并设置适当的权限</p>
      <p>• 如果您怀疑API密钥泄露，请立即删除并创建新的密钥</p>
    </el-alert>

    <!-- API Keys List -->
    <div class="apikeys-section">
      <div class="section-header">
        <h2>我的API密钥</h2>
        <div class="key-count">
          <span>已创建 {{ apiKeys.length }} / {{ maxApiKeys }} 个密钥</span>
        </div>
      </div>

      <div v-if="apiKeys.length === 0" class="empty-state">
        <el-empty description="暂无API密钥">
          <el-button type="primary" @click="dialogVisible.createKey = true">
            创建第一个API密钥
          </el-button>
        </el-empty>
      </div>

      <div v-else class="apikeys-list">
        <div
          v-for="apiKey in apiKeys"
          :key="apiKey.id"
          class="apikey-card"
        >
          <div class="apikey-header">
            <div class="apikey-title">
              <h3>{{ apiKey.label }}</h3>
              <el-tag
                :type="apiKey.status === 'active' ? 'success' : 'info'"
                size="small"
              >
                {{ apiKey.status === 'active' ? '启用' : '禁用' }}
              </el-tag>
            </div>
            <div class="apikey-actions">
              <el-tooltip content="查看详情">
                <el-button
                  type="primary"
                  text
                  @click="viewApiKeyDetails(apiKey)"
                >
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="编辑权限">
                <el-button
                  type="warning"
                  text
                  @click="editApiKey(apiKey)"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除">
                <el-button
                  type="danger"
                  text
                  @click="deleteApiKey(apiKey)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </div>

          <div class="apikey-info">
            <div class="info-item">
              <span class="label">API Key:</span>
              <span class="value monospace">{{ apiKey.apiKey }}</span>
              <el-button
                size="small"
                text
                @click="copyToClipboard(apiKey.apiKey, 'API Key')"
              >
                <el-icon><CopyDocument /></el-icon>
              </el-button>
            </div>

            <div class="info-item">
              <span class="label">创建时间:</span>
              <span class="value">{{ apiKey.createdAt }}</span>
            </div>

            <div class="info-item">
              <span class="label">最后使用:</span>
              <span class="value">{{ apiKey.lastUsed || '从未使用' }}</span>
            </div>
          </div>

          <div class="apikey-permissions">
            <span class="label">权限:</span>
            <div class="permissions-tags">
              <el-tag
                v-if="apiKey.permissions.read"
                type="info"
                size="small"
              >
                读取
              </el-tag>
              <el-tag
                v-if="apiKey.permissions.trade"
                type="warning"
                size="small"
              >
                交易
              </el-tag>
              <el-tag
                v-if="apiKey.permissions.withdraw"
                type="danger"
                size="small"
              >
                提现
              </el-tag>
            </div>
          </div>

          <div v-if="apiKey.ipWhitelist && apiKey.ipWhitelist.length > 0" class="apikey-ip">
            <span class="label">IP白名单:</span>
            <div class="ip-list">
              <el-tag
                v-for="ip in apiKey.ipWhitelist"
                :key="ip"
                size="small"
              >
                {{ ip }}
              </el-tag>
            </div>
          </div>

          <div class="apikey-stats">
            <div class="stat-item">
              <span class="stat-label">今日调用:</span>
              <span class="stat-value">{{ apiKey.stats.todayCalls }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">总调用:</span>
              <span class="stat-value">{{ apiKey.stats.totalCalls }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">成功率:</span>
              <span class="stat-value">{{ apiKey.stats.successRate }}%</span>
            </div>
          </div>

          <div class="apikey-footer">
            <el-switch
              v-model="apiKey.status"
              active-value="active"
              inactive-value="inactive"
              active-text="启用"
              inactive-text="禁用"
              @change="toggleApiKeyStatus(apiKey)"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- API Documentation Section -->
    <div class="documentation-section">
      <div class="section-header">
        <h2>API文档</h2>
      </div>

      <div class="doc-cards">
        <div class="doc-card">
          <div class="doc-icon">
            <el-icon size="32"><Document /></el-icon>
          </div>
          <h3>REST API文档</h3>
          <p>查看详细的REST API接口文档和使用示例</p>
          <el-button type="primary" plain>查看文档</el-button>
        </div>

        <div class="doc-card">
          <div class="doc-icon">
            <el-icon size="32"><Connection /></el-icon>
          </div>
          <h3>WebSocket API</h3>
          <p>实时市场数据和账户更新的WebSocket连接</p>
          <el-button type="primary" plain>查看文档</el-button>
        </div>

        <div class="doc-card">
          <div class="doc-icon">
            <el-icon size="32"><Download /></el-icon>
          </div>
          <h3>SDK下载</h3>
          <p>下载各种编程语言的官方SDK和示例代码</p>
          <el-button type="primary" plain>下载SDK</el-button>
        </div>
      </div>
    </div>

    <!-- Create API Key Dialog -->
    <el-dialog
      v-model="dialogVisible.createKey"
      title="创建API密钥"
      width="600px"
      @close="resetCreateForm"
    >
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-width="120px"
      >
        <el-form-item label="密钥标签" prop="label">
          <el-input
            v-model="createForm.label"
            placeholder="例如: 量化交易机器人"
            maxlength="50"
          />
          <div class="form-tip">为密钥设置一个容易识别的名称</div>
        </el-form-item>

        <el-form-item label="权限设置" prop="permissions">
          <el-checkbox-group v-model="createForm.permissions">
            <el-checkbox label="read">
              <span>读取权限</span>
              <div class="permission-desc">查看账户余额、订单历史等信息</div>
            </el-checkbox>
            <el-checkbox label="trade">
              <span>交易权限</span>
              <div class="permission-desc">创建、取消订单等交易操作</div>
            </el-checkbox>
            <el-checkbox label="withdraw">
              <span>提现权限</span>
              <div class="permission-desc danger">提现资金（高风险，请谨慎授权）</div>
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="IP白名单">
          <el-input
            v-model="ipInput"
            placeholder="输入IP地址，例如: 192.168.1.100"
            @keyup.enter="addIpToWhitelist"
          >
            <template #append>
              <el-button @click="addIpToWhitelist">添加</el-button>
            </template>
          </el-input>
          <div class="form-tip">留空表示不限制IP地址（不推荐）</div>

          <div v-if="createForm.ipWhitelist.length > 0" class="ip-whitelist">
            <el-tag
              v-for="(ip, index) in createForm.ipWhitelist"
              :key="ip"
              closable
              @close="removeIpFromWhitelist(index)"
            >
              {{ ip }}
            </el-tag>
          </div>
        </el-form-item>

        <el-form-item label="验证码" prop="code">
          <el-input
            v-model="createForm.code"
            placeholder="请输入邮箱验证码"
          >
            <template #append>
              <el-button
                :disabled="codeCountdown > 0"
                @click="sendVerificationCode"
              >
                {{ codeCountdown > 0 ? `${codeCountdown}s` : '发送验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.createKey = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading.create"
          @click="handleCreateApiKey"
        >
          创建
        </el-button>
      </template>
    </el-dialog>

    <!-- API Key Created Successfully Dialog -->
    <el-dialog
      v-model="dialogVisible.keyCreated"
      title="API密钥创建成功"
      width="600px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-alert
        title="重要提示"
        type="error"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <p>请立即保存您的API密钥和密钥对。此信息只会显示一次，关闭后将无法再次查看。</p>
      </el-alert>

      <div class="created-key-info">
        <div class="key-item">
          <label>API Key:</label>
          <div class="key-value">
            <span class="monospace">{{ createdApiKey.apiKey }}</span>
            <el-button
              size="small"
              @click="copyToClipboard(createdApiKey.apiKey, 'API Key')"
            >
              <el-icon><CopyDocument /></el-icon>
              复制
            </el-button>
          </div>
        </div>

        <div class="key-item">
          <label>Secret Key:</label>
          <div class="key-value">
            <span class="monospace secret">{{ createdApiKey.secretKey }}</span>
            <el-button
              size="small"
              @click="copyToClipboard(createdApiKey.secretKey, 'Secret Key')"
            >
              <el-icon><CopyDocument /></el-icon>
              复制
            </el-button>
          </div>
        </div>
      </div>

      <div class="download-section">
        <el-button type="primary" @click="downloadApiKeyInfo">
          <el-icon><Download /></el-icon>
          下载密钥信息
        </el-button>
      </div>

      <el-checkbox v-model="confirmSaved" style="margin-top: 20px;">
        我已安全保存了API密钥和密钥对
      </el-checkbox>

      <template #footer>
        <el-button
          type="primary"
          :disabled="!confirmSaved"
          @click="closeCreatedDialog"
        >
          确认
        </el-button>
      </template>
    </el-dialog>

    <!-- Edit API Key Dialog -->
    <el-dialog
      v-model="dialogVisible.editKey"
      title="编辑API密钥"
      width="600px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        label-width="120px"
      >
        <el-form-item label="密钥标签">
          <el-input
            v-model="editForm.label"
            placeholder="为密钥设置一个名称"
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="权限设置">
          <el-checkbox-group v-model="editForm.permissions">
            <el-checkbox label="read">
              <span>读取权限</span>
              <div class="permission-desc">查看账户余额、订单历史等信息</div>
            </el-checkbox>
            <el-checkbox label="trade">
              <span>交易权限</span>
              <div class="permission-desc">创建、取消订单等交易操作</div>
            </el-checkbox>
            <el-checkbox label="withdraw">
              <span>提现权限</span>
              <div class="permission-desc danger">提现资金（高风险，请谨慎授权）</div>
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="IP白名单">
          <el-input
            v-model="editIpInput"
            placeholder="输入IP地址"
            @keyup.enter="addEditIpToWhitelist"
          >
            <template #append>
              <el-button @click="addEditIpToWhitelist">添加</el-button>
            </template>
          </el-input>

          <div v-if="editForm.ipWhitelist.length > 0" class="ip-whitelist">
            <el-tag
              v-for="(ip, index) in editForm.ipWhitelist"
              :key="ip"
              closable
              @close="removeEditIpFromWhitelist(index)"
            >
              {{ ip }}
            </el-tag>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible.editKey = false">取消</el-button>
        <el-button
          type="primary"
          :loading="loading.edit"
          @click="handleEditApiKey"
        >
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- API Key Details Dialog -->
    <el-dialog
      v-model="dialogVisible.details"
      title="API密钥详情"
      width="700px"
    >
      <div v-if="selectedApiKey" class="details-content">
        <div class="detail-section">
          <h3>基本信息</h3>
          <div class="detail-grid">
            <div class="detail-item">
              <label>密钥标签:</label>
              <span>{{ selectedApiKey.label }}</span>
            </div>
            <div class="detail-item">
              <label>状态:</label>
              <el-tag
                :type="selectedApiKey.status === 'active' ? 'success' : 'info'"
                size="small"
              >
                {{ selectedApiKey.status === 'active' ? '启用' : '禁用' }}
              </el-tag>
            </div>
            <div class="detail-item">
              <label>API Key:</label>
              <span class="monospace">{{ selectedApiKey.apiKey }}</span>
            </div>
            <div class="detail-item">
              <label>创建时间:</label>
              <span>{{ selectedApiKey.createdAt }}</span>
            </div>
            <div class="detail-item">
              <label>最后使用:</label>
              <span>{{ selectedApiKey.lastUsed || '从未使用' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h3>权限</h3>
          <div class="permissions-grid">
            <div class="permission-item">
              <el-icon :color="selectedApiKey.permissions.read ? '#67C23A' : '#909399'">
                <CircleCheck v-if="selectedApiKey.permissions.read" />
                <CircleClose v-else />
              </el-icon>
              <span>读取权限</span>
            </div>
            <div class="permission-item">
              <el-icon :color="selectedApiKey.permissions.trade ? '#67C23A' : '#909399'">
                <CircleCheck v-if="selectedApiKey.permissions.trade" />
                <CircleClose v-else />
              </el-icon>
              <span>交易权限</span>
            </div>
            <div class="permission-item">
              <el-icon :color="selectedApiKey.permissions.withdraw ? '#67C23A' : '#909399'">
                <CircleCheck v-if="selectedApiKey.permissions.withdraw" />
                <CircleClose v-else />
              </el-icon>
              <span>提现权限</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h3>使用统计</h3>
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-value">{{ selectedApiKey.stats.todayCalls }}</div>
              <div class="stat-label">今日调用</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ selectedApiKey.stats.totalCalls }}</div>
              <div class="stat-label">总调用次数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ selectedApiKey.stats.successRate }}%</div>
              <div class="stat-label">成功率</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ selectedApiKey.stats.lastCallTime || '-' }}</div>
              <div class="stat-label">最后调用时间</div>
            </div>
          </div>
        </div>

        <div v-if="selectedApiKey.ipWhitelist && selectedApiKey.ipWhitelist.length > 0" class="detail-section">
          <h3>IP白名单</h3>
          <div class="ip-list">
            <el-tag
              v-for="ip in selectedApiKey.ipWhitelist"
              :key="ip"
              size="large"
            >
              {{ ip }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus,
  View,
  Edit,
  Delete,
  CopyDocument,
  Document,
  Connection,
  Download,
  CircleCheck,
  CircleClose
} from '@element-plus/icons-vue'

interface ApiKeyPermissions {
  read: boolean
  trade: boolean
  withdraw: boolean
}

interface ApiKeyStats {
  todayCalls: number
  totalCalls: number
  successRate: number
  lastCallTime?: string
}

interface ApiKey {
  id: string
  label: string
  apiKey: string
  status: 'active' | 'inactive'
  permissions: ApiKeyPermissions
  ipWhitelist: string[]
  createdAt: string
  lastUsed?: string
  stats: ApiKeyStats
}

// Form refs
const createFormRef = ref<FormInstance>()
const editFormRef = ref<FormInstance>()

// Dialog visibility
const dialogVisible = reactive({
  createKey: false,
  keyCreated: false,
  editKey: false,
  details: false
})

// Loading states
const loading = reactive({
  create: false,
  edit: false
})

// Max API keys
const maxApiKeys = ref(10)

// API Keys data
const apiKeys = ref<ApiKey[]>([
  {
    id: '1',
    label: '量化交易机器人',
    apiKey: 'ak_1234567890abcdefghijklmnopqrstuv',
    status: 'active',
    permissions: {
      read: true,
      trade: true,
      withdraw: false
    },
    ipWhitelist: ['192.168.1.100', '192.168.1.101'],
    createdAt: '2025-11-01 10:30:00',
    lastUsed: '2025-12-07 09:45:23',
    stats: {
      todayCalls: 1247,
      totalCalls: 45632,
      successRate: 99.8,
      lastCallTime: '2025-12-07 09:45:23'
    }
  },
  {
    id: '2',
    label: '行情监控',
    apiKey: 'ak_abcdefghijklmnopqrstuvwxyz123456',
    status: 'active',
    permissions: {
      read: true,
      trade: false,
      withdraw: false
    },
    ipWhitelist: [],
    createdAt: '2025-11-15 14:20:00',
    lastUsed: '2025-12-07 10:12:45',
    stats: {
      todayCalls: 342,
      totalCalls: 12456,
      successRate: 99.9,
      lastCallTime: '2025-12-07 10:12:45'
    }
  },
  {
    id: '3',
    label: '备用密钥',
    apiKey: 'ak_xyz9876543210fedcba0987654321abc',
    status: 'inactive',
    permissions: {
      read: true,
      trade: true,
      withdraw: true
    },
    ipWhitelist: ['10.0.0.50'],
    createdAt: '2025-10-20 16:45:00',
    stats: {
      todayCalls: 0,
      totalCalls: 3421,
      successRate: 98.5
    }
  }
])

// Create form
const createForm = reactive({
  label: '',
  permissions: [] as string[],
  ipWhitelist: [] as string[],
  code: ''
})

const createRules: FormRules = {
  label: [
    { required: true, message: '请输入密钥标签', trigger: 'blur' }
  ],
  permissions: [
    { required: true, message: '请至少选择一个权限', trigger: 'change' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const ipInput = ref('')
const codeCountdown = ref(0)

// Created API key info
const createdApiKey = reactive({
  apiKey: '',
  secretKey: ''
})
const confirmSaved = ref(false)

// Edit form
const editForm = reactive({
  id: '',
  label: '',
  permissions: [] as string[],
  ipWhitelist: [] as string[]
})
const editIpInput = ref('')

// Selected API key for details view
const selectedApiKey = ref<ApiKey | null>(null)

// Add IP to whitelist
const addIpToWhitelist = () => {
  if (!ipInput.value.trim()) {
    ElMessage.warning('请输入IP地址')
    return
  }

  // Simple IP validation
  const ipPattern = /^(\d{1,3}\.){3}\d{1,3}$/
  if (!ipPattern.test(ipInput.value.trim())) {
    ElMessage.error('请输入有效的IP地址')
    return
  }

  if (createForm.ipWhitelist.includes(ipInput.value.trim())) {
    ElMessage.warning('该IP地址已存在')
    return
  }

  createForm.ipWhitelist.push(ipInput.value.trim())
  ipInput.value = ''
}

const removeIpFromWhitelist = (index: number) => {
  createForm.ipWhitelist.splice(index, 1)
}

// Add IP to edit whitelist
const addEditIpToWhitelist = () => {
  if (!editIpInput.value.trim()) {
    ElMessage.warning('请输入IP地址')
    return
  }

  const ipPattern = /^(\d{1,3}\.){3}\d{1,3}$/
  if (!ipPattern.test(editIpInput.value.trim())) {
    ElMessage.error('请输入有效的IP地址')
    return
  }

  if (editForm.ipWhitelist.includes(editIpInput.value.trim())) {
    ElMessage.warning('该IP地址已存在')
    return
  }

  editForm.ipWhitelist.push(editIpInput.value.trim())
  editIpInput.value = ''
}

const removeEditIpFromWhitelist = (index: number) => {
  editForm.ipWhitelist.splice(index, 1)
}

// Send verification code
const sendVerificationCode = () => {
  codeCountdown.value = 60

  const timer = setInterval(() => {
    codeCountdown.value--
    if (codeCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)

  ElMessage.success('验证码已发送到您的邮箱')
}

// Create API key
const handleCreateApiKey = async () => {
  if (!createFormRef.value) return

  await createFormRef.value.validate((valid) => {
    if (valid) {
      if (apiKeys.value.length >= maxApiKeys.value) {
        ElMessage.error(`最多只能创建${maxApiKeys.value}个API密钥`)
        return
      }

      loading.create = true

      // Simulate API call
      setTimeout(() => {
        loading.create = false
        dialogVisible.createKey = false

        // Generate random API key and secret
        const newApiKey = 'ak_' + Math.random().toString(36).substring(2, 32)
        const secretKey = 'sk_' + Math.random().toString(36).substring(2, 48)

        // Convert permissions array to object
        const permissionsObj: ApiKeyPermissions = {
          read: createForm.permissions.includes('read'),
          trade: createForm.permissions.includes('trade'),
          withdraw: createForm.permissions.includes('withdraw')
        }

        // Add new API key
        apiKeys.value.unshift({
          id: String(apiKeys.value.length + 1),
          label: createForm.label,
          apiKey: newApiKey,
          status: 'active',
          permissions: permissionsObj,
          ipWhitelist: [...createForm.ipWhitelist],
          createdAt: new Date().toLocaleString('zh-CN'),
          stats: {
            todayCalls: 0,
            totalCalls: 0,
            successRate: 100
          }
        })

        // Show created key info
        createdApiKey.apiKey = newApiKey
        createdApiKey.secretKey = secretKey
        confirmSaved.value = false
        dialogVisible.keyCreated = true

        ElMessage.success('API密钥创建成功')
      }, 1500)
    }
  })
}

// Reset create form
const resetCreateForm = () => {
  createForm.label = ''
  createForm.permissions = []
  createForm.ipWhitelist = []
  createForm.code = ''
  ipInput.value = ''
  createFormRef.value?.resetFields()
}

// Close created dialog
const closeCreatedDialog = () => {
  dialogVisible.keyCreated = false
  createdApiKey.apiKey = ''
  createdApiKey.secretKey = ''
  confirmSaved.value = false
}

// Download API key info
const downloadApiKeyInfo = () => {
  const content = `API Key: ${createdApiKey.apiKey}\nSecret Key: ${createdApiKey.secretKey}\n\n请妥善保管此信息，切勿泄露给他人。\n生成时间: ${new Date().toLocaleString('zh-CN')}`
  const blob = new Blob([content], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `api-key-${Date.now()}.txt`
  a.click()
  URL.revokeObjectURL(url)

  ElMessage.success('密钥信息已下载')
}

// Edit API key
const editApiKey = (apiKey: ApiKey) => {
  editForm.id = apiKey.id
  editForm.label = apiKey.label
  editForm.permissions = []
  if (apiKey.permissions.read) editForm.permissions.push('read')
  if (apiKey.permissions.trade) editForm.permissions.push('trade')
  if (apiKey.permissions.withdraw) editForm.permissions.push('withdraw')
  editForm.ipWhitelist = [...apiKey.ipWhitelist]

  dialogVisible.editKey = true
}

const handleEditApiKey = async () => {
  loading.edit = true

  // Simulate API call
  setTimeout(() => {
    loading.edit = false
    dialogVisible.editKey = false

    const index = apiKeys.value.findIndex(k => k.id === editForm.id)
    if (index !== -1) {
      apiKeys.value[index].label = editForm.label
      apiKeys.value[index].permissions = {
        read: editForm.permissions.includes('read'),
        trade: editForm.permissions.includes('trade'),
        withdraw: editForm.permissions.includes('withdraw')
      }
      apiKeys.value[index].ipWhitelist = [...editForm.ipWhitelist]
    }

    ElMessage.success('API密钥更新成功')
  }, 1500)
}

// Delete API key
const deleteApiKey = (apiKey: ApiKey) => {
  ElMessageBox.confirm(
    `确定要删除API密钥"${apiKey.label}"吗？删除后该密钥将立即失效，无法恢复。`,
    '确认删除',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    apiKeys.value = apiKeys.value.filter(k => k.id !== apiKey.id)
    ElMessage.success('API密钥已删除')
  })
}

// View API key details
const viewApiKeyDetails = (apiKey: ApiKey) => {
  selectedApiKey.value = apiKey
  dialogVisible.details = true
}

// Toggle API key status
const toggleApiKeyStatus = (apiKey: ApiKey) => {
  const status = apiKey.status === 'active' ? '启用' : '禁用'
  ElMessage.success(`API密钥已${status}`)
}

// Copy to clipboard
const copyToClipboard = (text: string, label: string = '内容') => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success(`${label}已复制到剪贴板`)
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}
</script>

<style scoped lang="scss">
.apikeys-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h1 {
      font-size: 28px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin-bottom: 8px;
    }

    .page-description {
      font-size: 14px;
      color: var(--el-text-color-secondary);
      margin: 0;
    }
  }
}

.el-alert {
  margin-bottom: 24px;

  p {
    margin: 4px 0;
  }
}

.apikeys-section {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid var(--el-border-color);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    h2 {
      font-size: 18px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0;
    }

    .key-count {
      font-size: 14px;
      color: var(--el-text-color-secondary);
    }
  }
}

.empty-state {
  padding: 40px 0;
}

.apikeys-list {
  display: grid;
  gap: 16px;
}

.apikey-card {
  background: var(--el-fill-color-blank);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;

  &:hover {
    border-color: var(--el-color-primary);
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }

  .apikey-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    .apikey-title {
      display: flex;
      align-items: center;
      gap: 12px;

      h3 {
        font-size: 16px;
        font-weight: 600;
        color: var(--el-text-color-primary);
        margin: 0;
      }
    }

    .apikey-actions {
      display: flex;
      gap: 8px;
    }
  }

  .apikey-info {
    margin-bottom: 12px;

    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 8px;
      font-size: 14px;

      .label {
        color: var(--el-text-color-secondary);
        margin-right: 8px;
        min-width: 80px;
      }

      .value {
        color: var(--el-text-color-primary);
        flex: 1;

        &.monospace {
          font-family: 'Courier New', monospace;
          font-size: 13px;
        }
      }
    }
  }

  .apikey-permissions {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    font-size: 14px;

    .label {
      color: var(--el-text-color-secondary);
      margin-right: 12px;
    }

    .permissions-tags {
      display: flex;
      gap: 8px;
    }
  }

  .apikey-ip {
    display: flex;
    align-items: flex-start;
    margin-bottom: 12px;
    font-size: 14px;

    .label {
      color: var(--el-text-color-secondary);
      margin-right: 12px;
      margin-top: 4px;
    }

    .ip-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
  }

  .apikey-stats {
    display: flex;
    gap: 24px;
    padding: 12px 0;
    border-top: 1px solid var(--el-border-color-lighter);
    border-bottom: 1px solid var(--el-border-color-lighter);
    margin-bottom: 12px;

    .stat-item {
      .stat-label {
        font-size: 12px;
        color: var(--el-text-color-secondary);
        margin-right: 8px;
      }

      .stat-value {
        font-size: 14px;
        font-weight: 600;
        color: var(--el-color-primary);
      }
    }
  }

  .apikey-footer {
    display: flex;
    justify-content: flex-end;
  }
}

.documentation-section {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 24px;
  border: 1px solid var(--el-border-color);

  .section-header {
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    h2 {
      font-size: 18px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0;
    }
  }

  .doc-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
    gap: 16px;
  }

  .doc-card {
    background: var(--el-fill-color-blank);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    padding: 24px;
    text-align: center;
    transition: all 0.3s;

    &:hover {
      border-color: var(--el-color-primary);
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    }

    .doc-icon {
      color: var(--el-color-primary);
      margin-bottom: 16px;
    }

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0 0 12px 0;
    }

    p {
      font-size: 14px;
      color: var(--el-text-color-secondary);
      margin: 0 0 20px 0;
      line-height: 1.5;
    }
  }
}

// Dialog styles
.permission-desc {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;

  &.danger {
    color: var(--el-color-danger);
  }
}

.form-tip {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  margin-top: 6px;
}

.ip-whitelist {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.created-key-info {
  .key-item {
    margin-bottom: 20px;

    label {
      display: block;
      font-size: 14px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin-bottom: 8px;
    }

    .key-value {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: var(--el-fill-color-light);
      border-radius: 6px;
      border: 1px solid var(--el-border-color);

      .monospace {
        font-family: 'Courier New', monospace;
        font-size: 13px;
        flex: 1;
        word-break: break-all;
        color: var(--el-text-color-primary);

        &.secret {
          color: var(--el-color-danger);
          font-weight: 600;
        }
      }
    }
  }
}

.download-section {
  text-align: center;
  margin: 20px 0;
}

.details-content {
  .detail-section {
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0 0 16px 0;
      padding-bottom: 8px;
      border-bottom: 1px solid var(--el-border-color-lighter);
    }
  }

  .detail-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;

    .detail-item {
      label {
        font-size: 13px;
        color: var(--el-text-color-secondary);
        display: block;
        margin-bottom: 4px;
      }

      span {
        font-size: 14px;
        color: var(--el-text-color-primary);

        &.monospace {
          font-family: 'Courier New', monospace;
          font-size: 13px;
        }
      }
    }
  }

  .permissions-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;

    .permission-item {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 12px;
      background: var(--el-fill-color-blank);
      border-radius: 6px;
      border: 1px solid var(--el-border-color-lighter);

      span {
        font-size: 14px;
        color: var(--el-text-color-primary);
      }
    }
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;

    .stat-card {
      text-align: center;
      padding: 16px;
      background: var(--el-fill-color-blank);
      border-radius: 6px;
      border: 1px solid var(--el-border-color-lighter);

      .stat-value {
        font-size: 20px;
        font-weight: 600;
        color: var(--el-color-primary);
        margin-bottom: 8px;
      }

      .stat-label {
        font-size: 12px;
        color: var(--el-text-color-secondary);
      }
    }
  }

  .ip-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

.monospace {
  font-family: 'Courier New', monospace;
}

// Checkbox group styling
:deep(.el-checkbox) {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;

  .el-checkbox__label {
    display: flex;
    flex-direction: column;
    white-space: normal;
  }
}
</style>
