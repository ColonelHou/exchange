<template>
  <div class="login-page">
    <div class="login-card">
      <h1>{{ $t('login.title') }}</h1>

      <!-- Test Account Info -->
      <div class="test-account-info">
        <div class="info-header">{{ $t('login.testAccount') }}</div>
        <div class="test-accounts">
          <div
            v-for="(account, index) in testAccounts"
            :key="index"
            class="account-item"
            @click="useTestAccount(account)"
          >
            <span class="account-email">{{ account.email }}</span>
            <span class="account-password">{{ account.password }}</span>
          </div>
        </div>
      </div>

      <el-divider></el-divider>

      <el-form :model="form" @submit.prevent="handleLogin" label-width="100px">
        <el-form-item :label="$t('login.email')">
          <el-input
            v-model="form.email"
            type="email"
            :placeholder="$t('login.email')"
          />
        </el-form-item>
        <el-form-item :label="$t('login.password')">
          <el-input
            v-model="form.password"
            type="password"
            :placeholder="$t('login.password')"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            style="width: 100%"
          >
            {{ $t('login.signIn') }}
          </el-button>
        </el-form-item>
        <div class="links">
          <router-link to="/register">{{ $t('login.register') }}</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  email: '',
  password: ''
})
const loading = ref(false)

// 测试账号列表
const testAccounts = ref([
  { email: 'user1@exchange.local', password: 'password123' },
  { email: 'user2@exchange.local', password: 'password123' },
  { email: 'test@exchange.local', password: 'password123' }
])

// 使用测试账号
const useTestAccount = (account: { email: string; password: string }) => {
  form.value.email = account.email
  form.value.password = account.password
}

const handleLogin = async () => {
  if (!form.value.email || !form.value.password) {
    ElMessage.error('Please fill in all fields')
    return
  }

  loading.value = true
  try {
    const success = await authStore.login(form.value.email, form.value.password)
    if (success) {
      ElMessage.success('Login successful')
      router.push('/')
    } else {
      ElMessage.error('Login failed')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.02); }
}

.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
  background: var(--bg-primary);
  position: relative;
  overflow: hidden;

  // 金融主题背景
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: var(--bg-chart-area);
    background-image:
      radial-gradient(circle at 20% 80%, rgba(9, 105, 218, 0.05) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(118, 75, 162, 0.05) 0%, transparent 50%),
      linear-gradient(135deg, var(--bg-primary) 0%, var(--bg-secondary) 100%);
    z-index: -1;
    animation: tradingPulse 10s ease-in-out infinite;
  }

  &::after {
    content: '';
    position: absolute;
    top: -30%;
    right: -10%;
    width: 600px;
    height: 600px;
    background: radial-gradient(circle, rgba(0, 212, 170, 0.03) 0%, transparent 70%);
    border-radius: 50%;
    animation: float 8s ease-in-out infinite reverse;
  }

  .login-card {
    width: 100%;
    max-width: 480px;
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    border-radius: 16px;
    padding: 50px 40px;
    box-shadow: var(--shadow-xl);
    position: relative;
    z-index: 2;
    animation: slideIn 0.8s cubic-bezier(0.34, 1.56, 0.64, 1);
    backdrop-filter: blur(10px);

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 2px;
      background: var(--gradient-primary);
      opacity: 0.8;
      border-radius: 16px 16px 0 0;
    }

    h1 {
      text-align: center;
      margin-bottom: 30px;
      color: var(--text-primary);
      font-size: 32px;
      font-weight: 800;
      letter-spacing: -0.5px;
      background: var(--gradient-primary);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }

    .test-account-info {
      background: var(--bg-secondary);
      border: 1px solid var(--border-primary);
      border-radius: 12px;
      padding: 20px;
      margin-bottom: 25px;
      animation: fadeIn 0.8s ease-out 0.2s both;

      .info-header {
        font-weight: 700;
        color: var(--color-primary);
        font-size: 13px;
        margin-bottom: 12px;
        text-transform: uppercase;
        letter-spacing: 0.5px;
      }

      .test-accounts {
        display: flex;
        flex-direction: column;
        gap: 10px;

        .account-item {
          background: var(--bg-elevated);
          border: 1px solid var(--border-primary);
          border-radius: 10px;
          padding: 12px 16px;
          cursor: pointer;
          transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 12px;
          position: relative;
          overflow: hidden;

          &::before {
            content: '';
            position: absolute;
            top: 0;
            left: -100%;
            right: 0;
            height: 100%;
            background: var(--gradient-primary);
            opacity: 0.1;
            transition: left 0.6s ease;
          }

          &:hover {
            background: var(--hover-bg);
            border-color: var(--border-accent);
            box-shadow: var(--shadow-md);
            transform: translateY(-2px);

            &::before {
              left: 100%;
            }
          }

          .account-email {
            color: var(--text-primary);
            flex: 1;
            font-weight: 500;
          }

          .account-password {
            color: var(--text-tertiary);
            font-size: 11px;
            font-weight: 500;
          }
        }
      }
    }

    :deep(.el-form) {
      .el-form-item {
        margin-bottom: 20px;
        animation: fadeIn 0.8s ease-out;

        &:nth-child(1) { animation-delay: 0.3s; }
        &:nth-child(2) { animation-delay: 0.4s; }
        &:nth-child(3) { animation-delay: 0.5s; }

        :deep(.el-input__wrapper) {
          background: var(--input-bg);
          border: 1px solid var(--border-primary);
          border-radius: 10px;
          transition: all 0.3s ease;
          box-shadow: var(--shadow-sm);

          &:hover {
            border-color: var(--border-hover);
            background: var(--input-hover-bg);
          }
        }

        :deep(.el-input__inner:focus) {
          border-color: var(--color-primary);
          box-shadow: 0 0 0 2px rgba(9, 105, 218, 0.1);
        }

        .el-form-item__label {
          color: var(--text-secondary);
          font-weight: 600;
        }
      }

      :deep(.el-button) {
        width: 100%;
        background: var(--gradient-primary);
        border: 1px solid var(--border-accent);
        border-radius: 10px;
        font-weight: 600;
        font-size: 16px;
        height: 48px;
        margin-top: 10px;
        animation: fadeIn 0.8s ease-out 0.5s both;
        transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
        text-transform: uppercase;
        letter-spacing: 0.5px;
        position: relative;
        overflow: hidden;
        color: var(--text-inverse);

        &::before {
          content: '';
          position: absolute;
          top: 0;
          left: -100%;
          right: 0;
          height: 100%;
          background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
          transition: left 0.6s ease;
        }

        &:hover {
          transform: translateY(-2px);
          box-shadow: var(--shadow-lg);
          filter: brightness(1.1);

          &::before {
            left: 100%;
          }
        }

        &:active {
          transform: translateY(0);
        }
      }
    }

    .links {
      text-align: center;
      margin-top: 25px;
      animation: fadeIn 0.8s ease-out 0.6s both;

      a {
        color: var(--color-primary);
        text-decoration: none;
        font-size: 14px;
        font-weight: 500;
        position: relative;
        transition: all 0.3s ease;

        &::after {
          content: '';
          position: absolute;
          bottom: -2px;
          left: 0;
          right: 0;
          height: 2px;
          background: var(--gradient-primary);
          transform: scaleX(0);
          transform-origin: right;
          transition: transform 0.3s ease;
        }

        &:hover {
          color: var(--color-primary-hover);

          &::after {
            transform: scaleX(1);
            transform-origin: left;
          }
        }
      }
    }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(30px); }
}

@keyframes tradingPulse {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.5; }
}
</style>
