<template>
  <div id="app">
    <nav class="navbar">
      <div class="navbar-brand">
        <router-link to="/" class="brand-name">
          <span class="logo">💹</span>
          <span class="brand-text">CryptoExchange</span>
        </router-link>
      </div>
      <div class="navbar-menu">
        <ul class="menu-list">
          <li><router-link to="/market">{{ $t('nav.market') }}</router-link></li>
          <li><router-link to="/trade">{{ $t('nav.trade') }}</router-link></li>
          <li><router-link to="/leverage-trade">{{ $t('nav.leverageTrade') }}</router-link></li>
          <li><router-link to="/wallet">{{ $t('nav.wallet') }}</router-link></li>
          <li><router-link to="/orders">{{ $t('nav.orders') }}</router-link></li>
          <li><router-link to="/positions">{{ $t('nav.positions') }}</router-link></li>
          <li><router-link to="/trades">{{ $t('nav.trades') }}</router-link></li>
        </ul>
      </div>
      <div class="navbar-user">
        <!-- Language Switcher -->
        <div class="language-switcher">
          <button
            :class="['lang-btn', { active: $i18n.getLocale() === 'en' }]"
            @click="setLocale('en')"
          >
            EN
          </button>
          <span class="separator">|</span>
          <button
            :class="['lang-btn', { active: $i18n.getLocale() === 'zh' }]"
            @click="setLocale('zh')"
          >
            中文
          </button>
        </div>

        <el-dropdown v-if="isAuthenticated" trigger="click">
          <span class="user-profile">
            {{ userEmail }}
            <el-icon class="is-icon"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <router-link to="/account">{{ $t('nav.account') }}</router-link>
              </el-dropdown-item>
              <el-dropdown-item>
                <router-link to="/security">{{ $t('nav.security') }}</router-link>
              </el-dropdown-item>
              <el-dropdown-item>
                <router-link to="/api-keys">{{ $t('nav.apiKeys') }}</router-link>
              </el-dropdown-item>
              <el-dropdown-item divided @click="logout">{{ $t('nav.logout') }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <router-link v-else to="/login" class="btn-login">{{ $t('nav.login') }}</router-link>
      </div>
    </nav>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'
import { i18n, currentLocale, type Locale } from './i18n'
import { ElIcon, ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const isAuthenticated = computed(() => authStore.isAuthenticated)
const userEmail = computed(() => authStore.user?.email || '')

const setLocale = (locale: Locale) => {
  i18n.setLocale(locale)
}

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
#app {
  min-height: 100vh;
  background: var(--bg-primary);
  color: var(--text-primary);
}

.navbar {
  background: var(--nav-bg);
  border-bottom: 1px solid var(--nav-border);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: var(--shadow-md);

  .navbar-brand {
    .brand-name {
      display: flex;
      align-items: center;
      font-size: 24px;
      font-weight: 700;
      color: var(--text-primary);
      text-decoration: none;
      gap: 12px;
      transition: all 0.3s ease;

      .logo {
        font-size: 28px;
        transition: transform 0.3s ease;
      }

      .brand-text {
        background: var(--gradient-primary);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }

      &:hover {
        transform: scale(1.02);

        .logo {
          transform: scale(1.1);
        }
      }
    }
  }

  .navbar-menu {
    flex: 1;
    margin-left: 48px;

    .menu-list {
      display: flex;
      list-style: none;
      margin: 0;
      padding: 0;
      gap: 8px;

      li {
        a {
          color: var(--text-secondary);
          text-decoration: none;
          font-size: 16px;
          font-weight: 500;
          padding: 8px 16px;
          border-radius: 6px;
          transition: all 0.3s ease;
          display: block;
          position: relative;

          &:hover {
            color: var(--text-primary);
            background: var(--hover-bg);
            transform: translateY(-1px);
          }

          &.router-link-active {
            color: var(--text-primary);
            background: var(--color-primary);
            font-weight: 600;
            box-shadow: var(--shadow-sm);
          }
        }
      }
    }
  }

  .navbar-user {
    display: flex;
    align-items: center;
    gap: 16px;

    .language-switcher {
      display: flex;
      align-items: center;
      gap: 8px;
      background: var(--bg-secondary);
      padding: 4px;
      border-radius: 8px;
      border: 1px solid var(--border-primary);
      transition: all 0.3s ease;

      .lang-btn {
        background: none;
        border: none;
        color: var(--text-secondary);
        font-size: 14px;
        cursor: pointer;
        padding: 6px 12px;
        border-radius: 4px;
        transition: all 0.3s ease;
        font-weight: 500;

        &:hover {
          color: var(--text-primary);
          background: var(--hover-bg);
        }

        &.active {
          color: var(--text-primary);
          background: var(--color-primary);
          font-weight: 600;
        }
      }

      .separator {
        color: var(--text-tertiary);
        font-size: 12px;
      }
    }

    .user-profile {
      cursor: pointer;
      color: var(--text-primary);
      font-size: 14px;
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 500;
      transition: all 0.3s ease;
      padding: 8px 16px;
      border-radius: 6px;
      background: var(--bg-secondary);
      border: 1px solid var(--border-primary);

      &:hover {
        background: var(--bg-tertiary);
        transform: translateY(-1px);
        box-shadow: var(--shadow-sm);
      }
    }

    .btn-login {
      background: var(--gradient-primary);
      color: var(--text-inverse);
      padding: 10px 24px;
      border-radius: 6px;
      text-decoration: none;
      font-size: 14px;
      font-weight: 600;
      transition: all 0.3s ease;
      box-shadow: var(--shadow-sm);
      border: 1px solid var(--border-accent);

      &:hover {
        transform: translateY(-2px);
        box-shadow: var(--shadow-md);
        filter: brightness(1.1);
      }

      &:active {
        transform: translateY(0);
      }
    }
  }
}

// Element Plus dropdown menu样式覆盖
::v-deep(.el-dropdown-menu) {
  background: var(--bg-secondary);
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-lg);
  border-radius: 8px;
  padding: 4px;

  .el-dropdown-menu__item {
    color: var(--text-secondary);
    background: transparent;
    border-radius: 4px;
    margin: 2px 0;
    padding: 8px 16px;
    transition: all 0.3s ease;

    a {
      color: inherit;
      text-decoration: none;
      display: block;
    }

    &:hover {
      background: var(--hover-bg);
      color: var(--text-primary);
    }

    &.is-divided {
      border-top: 1px solid var(--border-primary);
    }
  }
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  min-height: calc(100vh - 64px);
}

// 响应式设计
@media (max-width: 768px) {
  .navbar {
    padding: 0 16px;

    .navbar-menu {
      margin-left: 24px;

      .menu-list {
        gap: 4px;

        li a {
          font-size: 14px;
          padding: 6px 12px;
        }
      }
    }

    .navbar-user {
      gap: 12px;

      .language-switcher {
        .lang-btn {
          font-size: 12px;
          padding: 4px 8px;
        }
      }

      .user-profile {
        font-size: 12px;
        padding: 6px 12px;
      }

      .btn-login {
        font-size: 12px;
        padding: 8px 16px;
      }
    }
  }

  .main-content {
    padding: 16px;
  }
}
</style>