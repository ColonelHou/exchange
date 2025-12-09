/**
 * 多语言配置
 */

export const messages = {
  'en': {
    // Navigation
    nav: {
      market: 'Market',
      trade: 'Trade',
      leverageTrade: 'Leverage',
      wallet: 'Wallet',
      orders: 'Orders',
      positions: 'Positions',
      trades: 'Trade History',
      account: 'Account',
      security: 'Security',
      apiKeys: 'API Keys',
      logout: 'Logout',
      login: 'Login'
    },

    // Home Page
    home: {
      welcome: 'Welcome to Exchange',
      subtitle: 'The Decentralized Trading Platform',
      getStarted: 'Get Started',
      signIn: 'Sign In',
      startTrading: 'Start Trading',
      features: {
        marketData: 'Real-time Market Data',
        marketDataDesc: 'Access live market data with advanced charting tools',
        fastTrading: 'Fast Trading',
        fastTradingDesc: 'Lightning-fast order execution and matching',
        secure: 'Secure & Safe',
        secureDesc: 'Enterprise-grade security with multi-factor authentication',
        multiCurrency: 'Multi-Currency',
        multiCurrencyDesc: 'Trade multiple cryptocurrencies and fiat pairs'
      },
      stats: {
        activeUsers: 'Active Users',
        tradingVolume: '24h Trading Volume',
        tradingPairs: 'Trading Pairs',
        dailyVolume: '24h Trading Volume'
      },
      highlights: 'Trading Highlights',
      highlight1Title: '24/7 Trading',
      highlight1Desc: 'Never miss market opportunities with our continuous trading platform',
      highlight2Title: 'Bank-Grade Security',
      highlight2Desc: 'Your assets are protected with military-grade encryption',
      highlight3Title: 'Lightning Fast',
      highlight3Desc: '0.1ms execution time for optimal trading'
    },

    // Login Page
    login: {
      title: 'Sign In',
      email: 'Email',
      password: 'Password',
      signIn: 'Sign In',
      register: "Don't have an account? Register",
      testAccount: 'Test Account',
      fillFields: 'Please fill in all fields',
      loginSuccess: 'Login successful',
      loginFailed: 'Login failed'
    },

    // Common
    common: {
      search: 'Search',
      add: 'Add',
      edit: 'Edit',
      delete: 'Delete',
      cancel: 'Cancel',
      confirm: 'Confirm',
      save: 'Save',
      loading: 'Loading...',
      success: 'Success',
      error: 'Error',
      warning: 'Warning',
      info: 'Info',
      close: 'Close'
    },

    // Leverage Trading
    leverage: {
      title: 'Leverage Trading',
      openPosition: 'Open Position',
      closePosition: 'Close Position',
      openPositions: 'Open Positions',
      riskScore: 'Risk Score',
      riskSummary: 'Risk Summary',
      leverage: 'Leverage',
      margin: 'Initial Margin',
      tradingPair: 'Trading Pair',
      side: 'Side',
      long: 'Long',
      short: 'Short',
      amount: 'Amount',
      price: 'Price',
      pnl: 'P&L',
      marginRate: 'Margin Rate',
      borrowAmount: 'Borrow Amount',
      dailyInterest: 'Daily Interest',
      totalAmount: 'Total Amount',
      riskLevel: 'Risk Level',
      liquidationPrice: 'Liquidation Price',
      positionValue: 'Position Value',
      equity: 'Equity',
      openPrice: 'Open Price',
      currentPrice: 'Current Price'
    },

    // Market
    market: {
      title: 'Market',
      selectPair: 'Select trading pair',
      lastPrice: 'Last Price',
      high24h: '24h High',
      low24h: '24h Low',
      change24h: '24h Change',
      volume24h: '24h Volume',
      loading: 'Loading chart...',
      orderBook: 'Order Book',
      sellOrders: 'Sell Orders',
      buyOrders: 'Buy Orders',
      spread: 'Spread',
      mid: 'Mid',
      recentTrades: 'Recent Trades',
      time: 'Time',
      side: 'Side',
      price: 'Price',
      amount: 'Amount'
    },

    // Wallet
    wallet: {
      title: 'Wallet',
      assets: 'Assets',
      totalAssets: 'Total Assets',
      currency: 'Currency',
      balance: 'Balance',
      available: 'Available',
      frozen: 'Frozen',
      deposit: 'Deposit',
      withdraw: 'Withdraw',
      address: 'Address',
      history: 'History',
      deposits: 'Deposits',
      withdrawals: 'Withdrawals',
      status: 'Status',
      actions: 'Actions',
      txHash: 'TX Hash',
      date: 'Date',
      amount: 'Amount',
      cancel: 'Cancel',
      errors: {
        loadWallets: 'Failed to load wallets',
        loadDeposits: 'Failed to load deposit history',
        loadWithdrawals: 'Failed to load withdrawal history',
        cancelWithdrawal: 'Failed to cancel withdrawal'
      },
      messages: {
        withdrawalCancelled: 'Withdrawal cancelled'
      }
    },

    // Trade
    trade: {
      title: 'Trade',
      selectTradingPair: 'Select Trading Pair',
      lastPrice: 'Last Price',
      high24h: '24h High',
      low24h: '24h Low',
      change24h: '24h Change',
      orderBook: 'Order Book',
      sellOrders: 'Sell Orders',
      buyOrders: 'Buy Orders',
      spread: 'Spread',
      orderDirection: 'Order Direction',
      buy: 'Buy',
      sell: 'Sell',
      limitOrder: 'Limit Order',
      marketOrder: 'Market Order',
      priceLabel: 'Price (USDT)',
      enterPrice: 'Enter price',
      amountLabel: 'Amount',
      enterAmount: 'Enter amount',
      total: 'Total',
      submitBuy: 'Buy',
      submitSell: 'Sell',
      orderSubmittedSuccessfully: 'Order Submitted Successfully',
      orderId: 'Order ID',
      status: 'Status',
      activeOrders: 'Active Orders',
      close: 'Close',
      noActiveOrders: 'No active orders',
      side: 'Side',
      price: 'Price',
      amount: 'Amount',
      action: 'Action',
      cancel: 'Cancel',
      filled: 'Filled',
      remaining: 'Remaining',
      errors: {
        invalidAmount: 'Please enter a valid amount',
        invalidPrice: 'Please enter a valid price for limit orders'
      },
      messages: {
        orderSubmitted: 'order submitted successfully',
        orderCancelConfirm: 'Are you sure you want to cancel this order?',
        orderCancelled: 'Order cancelled successfully'
      }
    },

    // Orders
    orders: {
      title: 'Orders',
      symbol: 'Symbol',
      pair: 'Pair',
      side: 'Side',
      type: 'Type',
      price: 'Price',
      amount: 'Amount',
      filled: 'Filled',
      filledAmount: 'Filled Amount',
      remaining: 'Remaining',
      status: 'Status',
      date: 'Date',
      createdAt: 'Created',
      orderNumber: 'Order #',
      actions: 'Actions',
      buy: 'Buy',
      sell: 'Sell',
      limit: 'Limit',
      limitOrder: 'Limit Order',
      market: 'Market',
      marketOrder: 'Market Order',
      stats: {
        totalOrders: 'Total Orders',
        activeOrders: 'Active Orders',
        completed: 'Completed',
        cancelled: 'Cancelled'
      },
      status: {
        pending: 'Pending',
        partial: 'Partial Filled',
        filled: 'Completed',
        cancelled: 'Cancelled'
      },
      filters: {
        filterByStatus: 'Filter by status',
        filterByPair: 'Filter by pair',
        allPairs: 'All Pairs',
        refresh: 'Refresh',
        noOrders: 'No orders yet',
        startTrading: 'Start trading to see your orders here',
        startDate: 'Start date',
        endDate: 'End date',
        rangeSeparator: 'To'
      },
      actions: {
        cancel: 'Cancel',
        noAction: 'No Action',
        cancelConfirm: 'Are you sure you want to cancel this order?'
      },
      form: {
        orderDirection: 'Order Direction',
        priceLabel: 'Price (USDT)',
        amountLabel: 'Amount',
        total: 'Total',
        submit: 'Submit Order'
      },
      activeOrders: 'Active Orders',
      orderDetails: {
        orderId: 'Order ID',
        averagePrice: 'Average Price',
        totalValue: 'Total Value',
        executedValue: 'Executed Value',
        feeRate: 'Fee Rate'
      },
      errors: {
        refresh: 'Failed to refresh orders',
        loadOrders: 'Failed to load orders',
        loadOrderDetails: 'Failed to load order details',
        cancelOrder: 'Failed to cancel order'
      },
      messages: {
        refresh: 'Orders refreshed',
        cancelOrder: 'Order cancelled successfully'
      },
      dialogs: {
        confirm: 'Confirm',
        ok: 'OK',
        cancel: 'Cancel'
      }
    },

    // Messages
    messages: {
      loading: 'Loading...',
      success: 'Operation successful',
      error: 'Operation failed',
      confirm: 'Are you sure?',
      noData: 'No data'
    }
  },

  'zh': {
    // 导航
    nav: {
      market: '行情',
      trade: '交易',
      leverageTrade: '杠杆',
      wallet: '钱包',
      orders: '订单',
      positions: '头寸',
      trades: '交易历史',
      account: '账户',
      security: '安全',
      apiKeys: 'API密钥',
      logout: '退出',
      login: '登录'
    },

    // 首页
    home: {
      welcome: '欢迎来到交易所',
      subtitle: '中心化交易平台',
      getStarted: '开始使用',
      signIn: '登录',
      startTrading: '开始交易',
      features: {
        marketData: '实时行情数据',
        marketDataDesc: '访问实时行情数据和高级图表工具',
        fastTrading: '快速交易',
        fastTradingDesc: '闪电般的订单执行和撮合',
        secure: '安全可靠',
        secureDesc: '企业级安全性和多因素认证',
        multiCurrency: '多币种',
        multiCurrencyDesc: '交易多种加密货币和法币交易对'
      },
      stats: {
        activeUsers: '活跃用户',
        tradingVolume: '24小时交易量',
        tradingPairs: '交易对数量',
        dailyVolume: '24小时交易量'
      },
      highlights: '交易亮点',
      highlight1Title: '7×24小时交易',
      highlight1Desc: '全天候交易平台，永不错过市场机会',
      highlight2Title: '银行级安全',
      highlight2Desc: '军用级加密技术，全方位保护您的资产',
      highlight3Title: '闪电速度',
      highlight3Desc: '0.1毫秒执行时间，实现最优交易'
    },

    // 登录页面
    login: {
      title: '登录',
      email: '邮箱',
      password: '密码',
      signIn: '登录',
      register: '没有账户? 立即注册',
      testAccount: '测试账户',
      fillFields: '请填写所有字段',
      loginSuccess: '登录成功',
      loginFailed: '登录失败'
    },

    // 常用
    common: {
      search: '搜索',
      add: '添加',
      edit: '编辑',
      delete: '删除',
      cancel: '取消',
      confirm: '确认',
      save: '保存',
      loading: '加载中...',
      success: '成功',
      error: '错误',
      warning: '警告',
      info: '信息',
      close: '关闭'
    },

    // 杠杆交易
    leverage: {
      title: '杠杆交易',
      openPosition: '开仓',
      closePosition: '平仓',
      openPositions: '开仓头寸',
      riskScore: '风险评分',
      riskSummary: '风险概览',
      leverage: '杠杆',
      margin: '初始保证金',
      tradingPair: '交易对',
      side: '方向',
      long: '做多',
      short: '做空',
      amount: '数量',
      price: '价格',
      pnl: '盈亏',
      marginRate: '保证金率',
      borrowAmount: '借贷金额',
      dailyInterest: '日利息',
      totalAmount: '总头寸',
      riskLevel: '风险等级',
      liquidationPrice: '清算价格',
      positionValue: '头寸价值',
      equity: '权益',
      openPrice: '开仓价格',
      currentPrice: '当前价格'
    },

    // 行情
    market: {
      title: '行情',
      selectPair: '选择交易对',
      lastPrice: '最新价格',
      high24h: '24小时最高',
      low24h: '24小时最低',
      change24h: '24小时涨跌',
      volume24h: '24小时成交量',
      loading: '加载图表中...',
      orderBook: '订单簿',
      sellOrders: '卖单',
      buyOrders: '买单',
      spread: '价差',
      mid: '中间价',
      recentTrades: '最近成交',
      time: '时间',
      side: '方向',
      price: '价格',
      amount: '数量'
    },

    // 钱包
    wallet: {
      title: '钱包',
      assets: '资产',
      totalAssets: '总资产',
      currency: '货币',
      balance: '余额',
      available: '可用',
      frozen: '冻结',
      deposit: '充值',
      withdraw: '提现',
      address: '地址',
      history: '历史',
      deposits: '充值记录',
      withdrawals: '提现记录',
      status: '状态',
      actions: '操作',
      txHash: '交易哈希',
      date: '日期',
      amount: '金额',
      cancel: '取消',
      errors: {
        loadWallets: '加载钱包失败',
        loadDeposits: '加载充值历史失败',
        loadWithdrawals: '加载提现历史失败',
        cancelWithdrawal: '取消提现失败'
      },
      messages: {
        withdrawalCancelled: '提现已取消'
      }
    },

    // 交易
    trade: {
      title: '交易',
      selectTradingPair: '选择交易对',
      lastPrice: '最新价格',
      high24h: '24小时最高',
      low24h: '24小时最低',
      change24h: '24小时涨跌',
      orderBook: '订单簿',
      sellOrders: '卖单',
      buyOrders: '买单',
      spread: '价差',
      orderDirection: '订单方向',
      buy: '买入',
      sell: '卖出',
      limitOrder: '限价单',
      marketOrder: '市价单',
      priceLabel: '价格 (USDT)',
      enterPrice: '输入价格',
      amountLabel: '数量',
      enterAmount: '输入数量',
      total: '总计',
      submitBuy: '买入',
      submitSell: '卖出',
      orderSubmittedSuccessfully: '订单提交成功',
      orderId: '订单ID',
      status: '状态',
      activeOrders: '活跃订单',
      close: '关闭',
      noActiveOrders: '没有活跃订单',
      side: '方向',
      price: '价格',
      amount: '数量',
      action: '操作',
      cancel: '取消',
      filled: '已成交',
      remaining: '剩余',
      errors: {
        invalidAmount: '请输入有效的数量',
        invalidPrice: '请为限价单输入有效价格'
      },
      messages: {
        orderSubmitted: '订单提交成功',
        orderCancelConfirm: '确定要取消这个订单吗?',
        orderCancelled: '订单取消成功'
      }
    },

    // 订单
    orders: {
      title: '订单',
      symbol: '交易对',
      pair: '交易对',
      side: '方向',
      type: '类型',
      price: '价格',
      amount: '数量',
      filled: '已成交',
      filledAmount: '已成交数量',
      remaining: '剩余',
      status: '状态',
      date: '日期',
      createdAt: '创建时间',
      orderNumber: '订单号',
      actions: '操作',
      buy: '买入',
      sell: '卖出',
      limit: '限价',
      limitOrder: '限价单',
      market: '市价',
      marketOrder: '市价单',
      stats: {
        totalOrders: '总订单数',
        activeOrders: '活跃订单',
        completed: '已完成',
        cancelled: '已取消'
      },
      status: {
        pending: '待成交',
        partial: '部分成交',
        filled: '已成交',
        cancelled: '已取消'
      },
      filters: {
        filterByStatus: '按状态筛选',
        filterByPair: '按交易对筛选',
        allPairs: '全部交易对',
        refresh: '刷新',
        noOrders: '暂无订单',
        startTrading: '开始交易以查看您的订单',
        startDate: '开始日期',
        endDate: '结束日期',
        rangeSeparator: '至'
      },
      actions: {
        cancel: '取消',
        noAction: '无操作',
        cancelConfirm: '确定要取消这个订单吗?'
      },
      form: {
        orderDirection: '订单方向',
        priceLabel: '价格 (USDT)',
        amountLabel: '数量',
        total: '总金额',
        submit: '提交订单'
      },
      activeOrders: '活跃订单',
      orderDetails: {
        orderId: '订单号',
        averagePrice: '平均价格',
        totalValue: '总金额',
        executedValue: '已执行金额',
        feeRate: '手续费率'
      },
      errors: {
        refresh: '刷新订单失败',
        loadOrders: '加载订单失败',
        loadOrderDetails: '加载订单详情失败',
        cancelOrder: '取消订单失败'
      },
      messages: {
        refresh: '订单已刷新',
        cancelOrder: '订单取消成功'
      },
      dialogs: {
        confirm: '确认',
        ok: '确定',
        cancel: '取消'
      }
    },

    // 提示信息
    messages: {
      loading: '加载中...',
      success: '操作成功',
      error: '操作失败',
      confirm: '确认删除?',
      noData: '暂无数据'
    }
  }
}

export type MessageSchema = typeof messages['en']
