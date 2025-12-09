<template>
  <div class="home-page">
    <!-- 金融主题背景 -->
    <div class="trading-bg"></div>

    <!-- Hero Section -->
    <div class="hero-section">
      <div class="hero-content">
        <div class="hero-title">{{ $t('home.welcome') }}</div>
        <div class="hero-subtitle">{{ $t('home.subtitle') }}</div>

        <div class="cta-buttons">
          <router-link v-if="!isAuthenticated" to="/register" class="btn btn-buy">
            <span class="btn-text">{{ $t('home.getStarted') }}</span>
          </router-link>
          <router-link v-if="!isAuthenticated" to="/login" class="btn btn-sell">
            <span class="btn-text">{{ $t('home.signIn') }}</span>
          </router-link>
          <router-link v-if="isAuthenticated" to="/trade" class="btn btn-primary">
            <span class="btn-text">{{ $t('home.startTrading') }}</span>
          </router-link>
        </div>

        <!-- 市场数据展示 -->
        <div class="market-ticker">
          <div class="ticker-item">
            <span class="ticker-label">BTC/USDT</span>
            <span class="ticker-price text-buy">68,432.50</span>
            <span class="ticker-change text-buy">+2.34%</span>
          </div>
          <div class="ticker-item">
            <span class="ticker-label">ETH/USDT</span>
            <span class="ticker-price">3,678.90</span>
            <span class="ticker-change text-sell">-1.21%</span>
          </div>
          <div class="ticker-item">
            <span class="ticker-label">SOL/USDT</span>
            <span class="ticker-price">142.65</span>
            <span class="ticker-change text-buy">+5.67%</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Features Section -->
    <div class="features-section">
      <div v-for="(feature, index) in features" :key="index" class="feature-card">
        <div class="card-header">
          <div class="feature-icon">{{ feature.icon }}</div>
          <h3>{{ $t(feature.titleKey) }}</h3>
        </div>
        <div class="card-content">
          <p>{{ $t(feature.descKey) }}</p>
        </div>
      </div>
    </div>

    <!-- Stats Section -->
    <div class="stats-section">
      <div v-for="(stat, index) in stats" :key="index" class="stat-card">
        <div class="stat-header">
          <div class="stat-icon">{{ stat.icon }}</div>
          <h4>{{ $t(statsLabels[index]) }}</h4>
        </div>
        <div class="stat-value">
          <span class="stat-number">{{ stat.value }}</span>
          <span class="stat-change" :class="stat.changeClass">{{ stat.change }}</span>
        </div>
      </div>
    </div>

    <!-- Trading Highlights -->
    <div class="highlights-section">
      <h2 class="section-title">{{ $t('home.highlights') }}</h2>
      <div class="highlights-grid">
        <div class="highlight-card">
          <div class="highlight-icon">📈</div>
          <h3>{{ $t('home.highlight1Title') }}</h3>
          <p>{{ $t('home.highlight1Desc') }}</p>
        </div>
        <div class="highlight-card">
          <div class="highlight-icon">🔒</div>
          <h3>{{ $t('home.highlight2Title') }}</h3>
          <p>{{ $t('home.highlight2Desc') }}</p>
        </div>
        <div class="highlight-card">
          <div class="highlight-icon">⚡</div>
          <h3>{{ $t('home.highlight3Title') }}</h3>
          <p>{{ $t('home.highlight3Desc') }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const isAuthenticated = computed(() => authStore.isAuthenticated)

const features = [
  { icon: '📊', titleKey: 'home.features.marketData', descKey: 'home.features.marketDataDesc' },
  { icon: '⚡', titleKey: 'home.features.fastTrading', descKey: 'home.features.fastTradingDesc' },
  { icon: '🔒', titleKey: 'home.features.secure', descKey: 'home.features.secureDesc' },
  { icon: '💰', titleKey: 'home.features.multiCurrency', descKey: 'home.features.multiCurrencyDesc' }
]

const statsLabels = [
  'home.stats.activeUsers',
  'home.stats.dailyVolume',
  'home.stats.tradingPairs'
]

const stats = ref([
  { icon: '👥', value: '10,234', change: '+12.5%', changeClass: 'text-buy' },
  { icon: '💹', value: '$523.4M', change: '+8.7%', changeClass: 'text-buy' },
  { icon: '🔄', value: '127', change: '+15.3%', changeClass: 'text-buy' }
])

// 模拟实时价格更新
onMounted(() => {
  startPriceUpdates()
})

const startPriceUpdates = () => {
  setInterval(() => {
    // 模拟价格更新
    updatePrices()
  }, 3000)
}

const updatePrices = () => {
  // 这里可以调用真实的API获取实时价���数据
  // 目前使用模拟数据
}
</script>

<style scoped lang="scss">
// 使用金融主题变量
.home-page {
  min-height: 100vh;
  background: var(--bg-primary);
  color: var(--text-primary);
}

// 交易主题背景
.trading-bg {
  position: fixed;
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

@keyframes tradingPulse {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.5; }
}

// Hero Section
.hero-section {
  text-align: center;
  padding: 80px 20px;
  position: relative;
  background: var(--bg-surface);
  border-radius: 12px;
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-lg);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: var(--gradient-primary);
    opacity: 0.8;
    border-radius: 12px 12px 0 0;
  }
}

.hero-content {
  position: relative;
  z-index: 2;
  animation: fadeInUp 0.8s ease-out;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  margin: 0 0 16px 0;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -1px;
  color: var(--text-primary);
}

.hero-subtitle {
  font-size: 18px;
  font-weight: 400;
  color: var(--text-secondary);
  margin: 0 0 40px 0;
  line-height: 1.6;
}

.cta-buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.btn {
  padding: 12px 32px;
  border-radius: 8px;
  text-decoration: none;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  cursor: pointer;
  border: none;
  position: relative;
  overflow: hidden;
  text-transform: uppercase;
  letter-spacing: 0.5px;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }

  &.btn-buy {
    background: var(--btn-buy-bg);
    color: var(--text-inverse);
    border: 1px solid var(--btn-buy-border);

    &:hover {
      background: var(--btn-buy-hover);
    }
  }

  &.btn-sell {
    background: var(--btn-sell-bg);
    color: var(--text-inverse);
    border: 1px solid var(--btn-sell-border);

    &:hover {
      background: var(--btn-sell-hover);
    }
  }

  &.btn-primary {
    background: var(--gradient-primary);
    color: var(--text-inverse);
    border: 1px solid var(--border-accent);

    &:hover {
      background: var(--color-primary-hover);
      border-color: var(--border-focus);
    }
  }

  .btn-text {
    position: relative;
    z-index: 2;
  }
}

// 市场数据
.market-ticker {
  display: flex;
  justify-content: center;
  gap: 32px;
  padding: 24px;
  background: var(--bg-elevated);
  border-radius: 8px;
  margin: 32px 0;
  border: 1px solid var(--border-primary);
  backdrop-filter: blur(10px);
}

.ticker-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .ticker-label {
    font-size: 12px;
    color: var(--text-tertiary);
    font-weight: 500;
    text-transform: uppercase;
  }

  .ticker-price {
    font-size: 18px;
    font-weight: 700;
    font-variant-numeric: tabular-nums;
    color: var(--text-primary);
  }

  .ticker-change {
    font-size: 12px;
    font-weight: 600;
    padding: 2px 8px;
    border-radius: 4px;
  }
}

// Features Section
.features-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  padding: 0 24px 60px 24px;
}

.feature-card {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;

  &:hover {
    border-color: var(--border-accent);
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }

  .card-header {
    padding: 20px;
    background: var(--bg-secondary);
    border-bottom: 1px solid var(--card-border);
    display: flex;
    align-items: center;
    gap: 16px;

    .feature-icon {
      font-size: 24px;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
      background: var(--color-primary);
      color: var(--text-inverse);
    }

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
  }

  .card-content {
    padding: 20px;

    p {
      color: var(--text-secondary);
      font-size: 14px;
      line-height: 1.6;
      margin: 0;
    }
  }
}

// Stats Section
.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  padding: 0 24px 60px 24px;
}

.stat-card {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 24px;
  transition: all 0.3s ease;

  &:hover {
    border-color: var(--border-accent);
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }

  .stat-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;

    .stat-icon {
      font-size: 20px;
      width: 32px;
      height: 32px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 6px;
      background: var(--color-primary);
      color: var(--text-inverse);
    }

    h4 {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-tertiary);
      margin: 0;
      text-transform: uppercase;
    }
  }

  .stat-value {
    display: flex;
    align-items: baseline;
    justify-content: space-between;

    .stat-number {
      font-size: 24px;
      font-weight: 700;
      color: var(--text-primary);
      font-variant-numeric: tabular-nums;
    }

    .stat-change {
      font-size: 14px;
      font-weight: 600;
      padding: 2px 8px;
      border-radius: 4px;
    }
  }
}

// Trading Highlights
.highlights-section {
  padding: 40px 24px 60px 24px;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 32px;
  text-align: center;
}

.highlights-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.highlight-card {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: 12px;
  padding: 32px;
  text-align: center;
  transition: all 0.3s ease;

  &:hover {
    border-color: var(--border-accent);
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }

  .highlight-icon {
    font-size: 48px;
    margin-bottom: 16px;
    filter: grayscale(0) brightness(1.2);
  }

  h3 {
    font-size: 20px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 8px 0;
  }

  p {
    color: var(--text-secondary);
    font-size: 14px;
    line-height: 1.6;
    margin: 0;
  }
}

// 动画
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .hero-section {
    padding: 60px 16px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-subtitle {
    font-size: 16px;
    margin-bottom: 32px;
  }

  .market-ticker {
    flex-direction: column;
    gap: 16px;
    padding: 16px;
    align-items: center;
  }

  .ticker-item {
    flex-direction: row;
    gap: 12px;
  }

  .cta-buttons {
    flex-direction: column;
    gap: 12px;

    .btn {
      padding: 10px 24px;
    }
  }

  .features-section {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 0 16px 40px 16px;
  }

  .stats-section {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 0 16px 40px 16px;
  }

  .highlights-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}
</style>