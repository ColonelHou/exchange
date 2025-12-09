import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { Order, TradingPair } from '../types'
import api from '../api/http'

interface OrderStats {
  total_orders: number
  active_orders: number
  completed_orders: number
  cancelled_orders: number
}

interface OrderFilter {
  status?: string
  tradingPairId?: number
  page?: number
  size?: number
}

export const useOrderStore = defineStore('order', () => {
  // State
  const orders = ref<Order[]>([])
  const activeOrders = ref<Order[]>([])
  const currentOrder = ref<Order | null>(null)
  const stats = ref<OrderStats>({
    total_orders: 0,
    active_orders: 0,
    completed_orders: 0,
    cancelled_orders: 0
  })
  const loading = ref(false)
  const totalPages = ref(0)
  const currentPage = ref(0)
  const pageSize = ref(20)

  // Computed
  const orderCount = computed(() => orders.value.length)
  const activeOrderCount = computed(() => activeOrders.value.length)
  const hasOrders = computed(() => orders.value.length > 0)
  const isLoading = computed(() => loading.value)

  /**
   * 获取订单列表
   */
  const fetchOrders = async (filters?: OrderFilter) => {
    loading.value = true
    try {
      const params: any = {
        page: filters?.page || 0,
        size: filters?.size || 20
      }

      if (filters?.status) {
        params.status = filters.status
      }
      if (filters?.tradingPairId) {
        params.tradingPairId = filters.tradingPairId
      }

      const response = await api.get<any>('/orders', { params })

      if (response.data && response.data.content) {
        orders.value = response.data.content
        totalPages.value = response.data.totalPages
        currentPage.value = response.data.number
        pageSize.value = response.data.size
      }
    } catch (error) {
      console.error('Failed to fetch orders:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取活跃订单
   */
  const fetchActiveOrders = async () => {
    loading.value = true
    try {
      const response = await api.get<Order[]>('/orders/active')

      if (response.data) {
        activeOrders.value = Array.isArray(response.data) ? response.data : []
      }
    } catch (error) {
      console.error('Failed to fetch active orders:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取订单统计
   */
  const fetchOrderStats = async () => {
    try {
      const response = await api.get<OrderStats>('/orders/stats')

      if (response.data) {
        stats.value = response.data
      }
    } catch (error) {
      console.error('Failed to fetch order stats:', error)
      throw error
    }
  }

  /**
   * 获取单个订单详情
   */
  const fetchOrder = async (orderId: number) => {
    loading.value = true
    try {
      const response = await api.get<Order>(`/orders/${orderId}`)

      if (response.data) {
        currentOrder.value = response.data
      }
    } catch (error) {
      console.error('Failed to fetch order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建订单
   */
  const createOrder = async (orderData: {
    tradingPairId: number
    orderType: 'LIMIT' | 'MARKET'
    side: 'BUY' | 'SELL'
    price?: number
    amount: number
  }) => {
    loading.value = true
    try {
      const response = await api.post<Order>('/orders', orderData)

      if (response.data) {
        // 创建成功，刷新列表
        await fetchActiveOrders()
        return response.data
      }
    } catch (error) {
      console.error('Failed to create order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 取消订单
   */
  const cancelOrder = async (orderId: number) => {
    loading.value = true
    try {
      await api.delete(`/orders/${orderId}`)

      // 取消成功，刷新列表
      await Promise.all([
        fetchOrders(),
        fetchActiveOrders(),
        fetchOrderStats()
      ])
    } catch (error) {
      console.error('Failed to cancel order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 清空订单数据
   */
  const clearOrders = () => {
    orders.value = []
    activeOrders.value = []
    currentOrder.value = null
  }

  /**
   * 初始化订单数据
   */
  const init = async () => {
    try {
      await Promise.all([
        fetchOrders(),
        fetchActiveOrders(),
        fetchOrderStats()
      ])
    } catch (error) {
      console.error('Failed to initialize order store:', error)
    }
  }

  /**
   * 格式化订单状态
   */
  const formatOrderStatus = (status: string): string => {
    const statusMap: { [key: string]: string } = {
      'PENDING': 'Pending',
      'PARTIAL': 'Partial Filled',
      'FILLED': 'Completed',
      'CANCELLED': 'Cancelled'
    }
    return statusMap[status] || status
  }

  /**
   * 格式化订单方向
   */
  const formatSide = (side: string): string => {
    return side === 'BUY' ? 'Buy' : 'Sell'
  }

  /**
   * 获取订单状态颜色
   */
  const getStatusColor = (status: string): string => {
    const colorMap: { [key: string]: string } = {
      'PENDING': '#409eff',
      'PARTIAL': '#e6a23c',
      'FILLED': '#67c23a',
      'CANCELLED': '#f56c6c'
    }
    return colorMap[status] || '#909399'
  }

  /**
   * 获取订单方向颜色
   */
  const getSideColor = (side: string): string => {
    return side === 'BUY' ? '#67c23a' : '#f56c6c'
  }

  return {
    // State
    orders,
    activeOrders,
    currentOrder,
    stats,
    loading,
    totalPages,
    currentPage,
    pageSize,

    // Computed
    orderCount,
    activeOrderCount,
    hasOrders,
    isLoading,

    // Methods
    fetchOrders,
    fetchActiveOrders,
    fetchOrderStats,
    fetchOrder,
    createOrder,
    cancelOrder,
    clearOrders,
    init,
    formatOrderStatus,
    formatSide,
    getStatusColor,
    getSideColor
  }
})
