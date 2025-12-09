<template>
  <div class="account-page">
    <div class="account-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2>账户设置</h2>
        <p class="page-description">管理您的个人信息和偏好设置</p>
      </div>

      <!-- 个人信息卡片 -->
      <div class="settings-section">
        <div class="section-header">
          <h3>
            <el-icon><User /></el-icon>
            个人信息
          </h3>
        </div>
        <div class="section-content">
          <!-- 头像 -->
          <div class="setting-item">
            <div class="item-label">
              <label>头像</label>
              <span class="item-description">推荐尺寸 200x200 像素</span>
            </div>
            <div class="item-control">
              <div class="avatar-upload">
                <el-avatar :size="80" :src="userProfile.avatar || undefined">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <el-button size="small" type="primary" @click="handleAvatarUpload">
                  上传头像
                </el-button>
              </div>
            </div>
          </div>

          <!-- 用户ID -->
          <div class="setting-item">
            <div class="item-label">
              <label>用户ID</label>
              <span class="item-description">您的唯一标识</span>
            </div>
            <div class="item-control">
              <div class="readonly-value">
                <span>{{ userProfile.userId }}</span>
                <el-button link type="primary" size="small" @click="copyToClipboard(userProfile.userId)">
                  <el-icon><DocumentCopy /></el-icon>
                  复制
                </el-button>
              </div>
            </div>
          </div>

          <!-- 昵称 -->
          <div class="setting-item">
            <div class="item-label">
              <label>昵称</label>
              <span class="item-description">用于显示的名称</span>
            </div>
            <div class="item-control">
              <el-input
                v-model="editForm.nickname"
                placeholder="请输入昵称"
                maxlength="20"
                show-word-limit
                style="max-width: 300px"
              />
              <el-button
                type="primary"
                size="small"
                @click="handleUpdateNickname"
                :loading="updating.nickname"
              >
                保存
              </el-button>
            </div>
          </div>

          <!-- 邮箱 -->
          <div class="setting-item">
            <div class="item-label">
              <label>邮箱</label>
              <span class="item-description">用于登录和接收通知</span>
            </div>
            <div class="item-control">
              <div class="verified-info">
                <span class="value">{{ userProfile.email }}</span>
                <el-tag type="success" size="small" v-if="userProfile.emailVerified">
                  <el-icon><CircleCheck /></el-icon>
                  已验证
                </el-tag>
                <el-tag type="warning" size="small" v-else>
                  未验证
                </el-tag>
              </div>
              <el-button link type="primary" size="small" @click="dialogVisible.email = true">
                修改邮箱
              </el-button>
            </div>
          </div>

          <!-- 手机号 -->
          <div class="setting-item">
            <div class="item-label">
              <label>手机号</label>
              <span class="item-description">用于安全验证</span>
            </div>
            <div class="item-control">
              <div class="verified-info">
                <span class="value">{{ userProfile.phone || '未绑定' }}</span>
                <el-tag type="success" size="small" v-if="userProfile.phoneVerified">
                  <el-icon><CircleCheck /></el-icon>
                  已验证
                </el-tag>
              </div>
              <el-button link type="primary" size="small" @click="dialogVisible.phone = true">
                {{ userProfile.phone ? '修改' : '绑定' }}手机号
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 偏好设置卡片 -->
      <div class="settings-section">
        <div class="section-header">
          <h3>
            <el-icon><Setting /></el-icon>
            偏好设置
          </h3>
        </div>
        <div class="section-content">
          <!-- 语言 -->
          <div class="setting-item">
            <div class="item-label">
              <label>语言</label>
              <span class="item-description">选择界面显示语言</span>
            </div>
            <div class="item-control">
              <el-select v-model="preferences.language" @change="handleLanguageChange" style="width: 200px">
                <el-option label="简体中文" value="zh-CN" />
                <el-option label="English" value="en-US" />
                <el-option label="繁體中文" value="zh-TW" />
                <el-option label="日本語" value="ja-JP" />
              </el-select>
            </div>
          </div>

          <!-- 时区 -->
          <div class="setting-item">
            <div class="item-label">
              <label>时区</label>
              <span class="item-description">设置时间显示时区</span>
            </div>
            <div class="item-control">
              <el-select v-model="preferences.timezone" @change="handleTimezoneChange" style="width: 200px">
                <el-option label="UTC+8 (中国标准时间)" value="Asia/Shanghai" />
                <el-option label="UTC+0 (协调世界时)" value="UTC" />
                <el-option label="UTC-5 (美国东部时间)" value="America/New_York" />
                <el-option label="UTC+9 (日本标准时间)" value="Asia/Tokyo" />
              </el-select>
            </div>
          </div>

          <!-- 主题 -->
          <div class="setting-item">
            <div class="item-label">
              <label>主题</label>
              <span class="item-description">选择界面主题</span>
            </div>
            <div class="item-control">
              <el-radio-group v-model="preferences.theme" @change="handleThemeChange">
                <el-radio-button value="dark">暗色</el-radio-button>
                <el-radio-button value="light">亮色</el-radio-button>
                <el-radio-button value="auto">跟随系统</el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <!-- 通知设置 -->
          <div class="setting-item">
            <div class="item-label">
              <label>邮件通知</label>
              <span class="item-description">接收交易和账户相关通知</span>
            </div>
            <div class="item-control">
              <el-switch
                v-model="preferences.emailNotifications"
                @change="handleNotificationChange('email')"
              />
            </div>
          </div>

          <div class="setting-item">
            <div class="item-label">
              <label>短信通知</label>
              <span class="item-description">接收重要安全通知</span>
            </div>
            <div class="item-control">
              <el-switch
                v-model="preferences.smsNotifications"
                @change="handleNotificationChange('sms')"
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 账户统计 -->
      <div class="settings-section">
        <div class="section-header">
          <h3>
            <el-icon><DataLine /></el-icon>
            账户统计
          </h3>
        </div>
        <div class="section-content">
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-label">注册时间</div>
              <div class="stat-value">{{ formatDate(userProfile.createdAt) }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">最后登录</div>
              <div class="stat-value">{{ formatDate(userProfile.lastLoginAt) }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">总交易次数</div>
              <div class="stat-value">{{ userProfile.totalTrades }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">累计交易量</div>
              <div class="stat-value">{{ formatNumber(userProfile.totalVolume) }} USDT</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 危险操作 -->
      <div class="settings-section danger-section">
        <div class="section-header">
          <h3>
            <el-icon><WarningFilled /></el-icon>
            危险操作
          </h3>
        </div>
        <div class="section-content">
          <div class="setting-item">
            <div class="item-label">
              <label>注销账户</label>
              <span class="item-description">永久删除您的账户和所有数据</span>
            </div>
            <div class="item-control">
              <el-button type="danger" plain @click="dialogVisible.deactivate = true">
                注销账户
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改邮箱对话框 -->
    <el-dialog v-model="dialogVisible.email" title="修改邮箱" width="500px">
      <el-form :model="emailForm" label-width="100px">
        <el-form-item label="新邮箱">
          <el-input v-model="emailForm.newEmail" placeholder="请输入新邮箱" />
        </el-form-item>
        <el-form-item label="验证码">
          <div style="display: flex; gap: 10px">
            <el-input v-model="emailForm.code" placeholder="请输入验证码" />
            <el-button @click="sendEmailCode" :disabled="emailCodeCountdown > 0">
              {{ emailCodeCountdown > 0 ? `${emailCodeCountdown}秒` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible.email = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateEmail" :loading="updating.email">
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <!-- 绑定手机号对话框 -->
    <el-dialog v-model="dialogVisible.phone" title="绑定手机号" width="500px">
      <el-form :model="phoneForm" label-width="100px">
        <el-form-item label="手机号">
          <el-input v-model="phoneForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="验证码">
          <div style="display: flex; gap: 10px">
            <el-input v-model="phoneForm.code" placeholder="请输入验证码" />
            <el-button @click="sendPhoneCode" :disabled="phoneCodeCountdown > 0">
              {{ phoneCodeCountdown > 0 ? `${phoneCodeCountdown}秒` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible.phone = false">取消</el-button>
        <el-button type="primary" @click="handleUpdatePhone" :loading="updating.phone">
          确认绑定
        </el-button>
      </template>
    </el-dialog>

    <!-- 注销账户确认对话框 -->
    <el-dialog v-model="dialogVisible.deactivate" title="注销账户" width="500px">
      <el-alert
        title="警告"
        type="error"
        description="注销账户将永久删除您的所有数据，此操作不可撤销！"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-form :model="deactivateForm" label-width="100px">
        <el-form-item label="确认密码">
          <el-input
            v-model="deactivateForm.password"
            type="password"
            placeholder="请输入密码以确认"
            show-password
          />
        </el-form-item>
        <el-form-item label="输入 DELETE">
          <el-input v-model="deactivateForm.confirm" placeholder="请输入 DELETE 以确认" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible.deactivate = false">取消</el-button>
        <el-button
          type="danger"
          @click="handleDeactivateAccount"
          :disabled="deactivateForm.confirm !== 'DELETE'"
          :loading="updating.deactivate"
        >
          确认注销
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  Setting,
  UserFilled,
  DocumentCopy,
  CircleCheck,
  DataLine,
  WarningFilled
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

// 用户信息
const userProfile = ref({
  userId: '10001',
  nickname: authStore.user?.nickname || '交易员',
  email: authStore.user?.email || 'user@exchange.local',
  emailVerified: true,
  phone: '+86 138****8888',
  phoneVerified: true,
  avatar: '',
  createdAt: '2024-01-01T00:00:00Z',
  lastLoginAt: new Date().toISOString(),
  totalTrades: 1234,
  totalVolume: 5678900
})

// 编辑表单
const editForm = reactive({
  nickname: userProfile.value.nickname
})

// 偏好设置
const preferences = reactive({
  language: 'zh-CN',
  timezone: 'Asia/Shanghai',
  theme: 'dark',
  emailNotifications: true,
  smsNotifications: false
})

// 对话框显示状态
const dialogVisible = reactive({
  email: false,
  phone: false,
  deactivate: false
})

// 更新状态
const updating = reactive({
  nickname: false,
  email: false,
  phone: false,
  deactivate: false
})

// 邮箱表单
const emailForm = reactive({
  newEmail: '',
  code: ''
})

const emailCodeCountdown = ref(0)

// 手机表单
const phoneForm = reactive({
  phone: '',
  code: ''
})

const phoneCodeCountdown = ref(0)

// 注销表单
const deactivateForm = reactive({
  password: '',
  confirm: ''
})

// 处理头像上传
const handleAvatarUpload = () => {
  ElMessage.info('头像上传功能开发中...')
}

// 复制到剪贴板
const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
}

// 更新昵称
const handleUpdateNickname = async () => {
  if (!editForm.nickname.trim()) {
    ElMessage.error('昵称不能为空')
    return
  }

  updating.nickname = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    userProfile.value.nickname = editForm.nickname
    ElMessage.success('昵称更新成功')
  } catch (error) {
    ElMessage.error('昵称更新失败')
  } finally {
    updating.nickname = false
  }
}

// 发送邮箱验证码
const sendEmailCode = () => {
  if (!emailForm.newEmail) {
    ElMessage.error('请输入新邮箱')
    return
  }

  emailCodeCountdown.value = 60
  const timer = setInterval(() => {
    emailCodeCountdown.value--
    if (emailCodeCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)

  ElMessage.success('验证码已发送')
}

// 更新邮箱
const handleUpdateEmail = async () => {
  if (!emailForm.newEmail || !emailForm.code) {
    ElMessage.error('请填写完整信息')
    return
  }

  updating.email = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    userProfile.value.email = emailForm.newEmail
    dialogVisible.email = false
    ElMessage.success('邮箱更新成功')
    emailForm.newEmail = ''
    emailForm.code = ''
  } catch (error) {
    ElMessage.error('邮箱更新失败')
  } finally {
    updating.email = false
  }
}

// 发送手机验证码
const sendPhoneCode = () => {
  if (!phoneForm.phone) {
    ElMessage.error('请输入手机号')
    return
  }

  phoneCodeCountdown.value = 60
  const timer = setInterval(() => {
    phoneCodeCountdown.value--
    if (phoneCodeCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)

  ElMessage.success('验证码已发送')
}

// 更新手机号
const handleUpdatePhone = async () => {
  if (!phoneForm.phone || !phoneForm.code) {
    ElMessage.error('请填写完整信息')
    return
  }

  updating.phone = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    userProfile.value.phone = phoneForm.phone
    dialogVisible.phone = false
    ElMessage.success('手机号绑定成功')
    phoneForm.phone = ''
    phoneForm.code = ''
  } catch (error) {
    ElMessage.error('手机号绑定失败')
  } finally {
    updating.phone = false
  }
}

// 语言切换
const handleLanguageChange = () => {
  ElMessage.success('语言设置已保存')
}

// 时区切换
const handleTimezoneChange = () => {
  ElMessage.success('时区设置已保存')
}

// 主题切换
const handleThemeChange = () => {
  ElMessage.success('主题设置已保存')
}

// 通知设置
const handleNotificationChange = (type: string) => {
  ElMessage.success(`${type === 'email' ? '邮件' : '短信'}通知设置已更新`)
}

// 注销账户
const handleDeactivateAccount = async () => {
  if (deactivateForm.confirm !== 'DELETE') {
    ElMessage.error('请输入 DELETE 以确认')
    return
  }

  updating.deactivate = true
  try {
    await new Promise(resolve => setTimeout(resolve, 2000))
    ElMessage.success('账户已注销')
    // 这里应该跳转到登录页
  } catch (error) {
    ElMessage.error('账户注销失败')
  } finally {
    updating.deactivate = false
  }
}

// 格式化日期
const formatDate = (dateStr: string) => {
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm:ss')
}

// 格式化数字
const formatNumber = (num: number) => {
  return num.toLocaleString('en-US', { maximumFractionDigits: 2 })
}

onMounted(() => {
  // 加载用户设置
})
</script>

<style scoped lang="scss">
.account-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f1419 0%, #1a1f2e 100%);
  padding: 20px;
}

.account-container {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;

  h2 {
    color: #fff;
    font-size: 28px;
    font-weight: 600;
    margin: 0 0 8px 0;
  }

  .page-description {
    color: rgba(255, 255, 255, 0.6);
    font-size: 14px;
    margin: 0;
  }
}

.settings-section {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(59, 130, 246, 0.2);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;

  &.danger-section {
    border-color: rgba(239, 68, 68, 0.3);
    background: rgba(239, 68, 68, 0.05);
  }

  .section-header {
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(59, 130, 246, 0.1);

    h3 {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
      margin: 0;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .section-content {
    .setting-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid rgba(255, 255, 255, 0.05);

      &:last-child {
        border-bottom: none;
      }

      .item-label {
        flex: 1;

        label {
          display: block;
          color: #fff;
          font-size: 15px;
          font-weight: 500;
          margin-bottom: 4px;
        }

        .item-description {
          display: block;
          color: rgba(255, 255, 255, 0.5);
          font-size: 13px;
        }
      }

      .item-control {
        display: flex;
        align-items: center;
        gap: 12px;

        .avatar-upload {
          display: flex;
          align-items: center;
          gap: 16px;
        }

        .readonly-value {
          display: flex;
          align-items: center;
          gap: 8px;
          color: rgba(255, 255, 255, 0.8);
          font-family: 'Monaco', 'Courier New', monospace;
        }

        .verified-info {
          display: flex;
          align-items: center;
          gap: 8px;

          .value {
            color: rgba(255, 255, 255, 0.8);
          }
        }
      }
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 20px;

      .stat-item {
        .stat-label {
          color: rgba(255, 255, 255, 0.6);
          font-size: 13px;
          margin-bottom: 8px;
        }

        .stat-value {
          color: #fff;
          font-size: 18px;
          font-weight: 600;
        }
      }
    }
  }
}
</style>
