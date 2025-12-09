import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '../types'

const BASE_URL = import.meta.env.MODE === 'production' ? '/api' : 'http://localhost:8080/api'

const instance: AxiosInstance = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    // 从 localStorage 获取 token
    const auth = localStorage.getItem('auth')
    if (auth) {
      const { accessToken } = JSON.parse(auth)
      if (accessToken) {
        config.headers.Authorization = `Bearer ${accessToken}`
      }
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const { code, message, data } = response.data

    console.log('[API Response]', { code, message, data })

    if (code === 200 || (code >= 200 && code < 300)) {
      // 返回 ApiResponse 对象，其中包含 code, message, data
      return response.data
    } else if (code === 401) {
      // 未授权，需要重新登录
      localStorage.removeItem('auth')
      window.location.href = '/login'
      return Promise.reject(new Error(message))
    } else {
      console.error('[API Error]', { code, message })
      ElMessage.error(message || 'Request failed')
      return Promise.reject(new Error(message))
    }
  },
  (error) => {
    console.error('[Network Error]', error)

    if (error.response?.status === 401) {
      localStorage.removeItem('auth')
      window.location.href = '/login'
    }

    const message = error.response?.data?.message || error.message || 'Network error'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

/**
 * API 请求方法
 */
class API {
  /**
   * GET 请求
   */
  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return instance.get(url, config)
  }

  /**
   * POST 请求
   */
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return instance.post(url, data, config)
  }

  /**
   * PUT 请求
   */
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return instance.put(url, data, config)
  }

  /**
   * DELETE 请求
   */
  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return instance.delete(url, config)
  }

  /**
   * PATCH 请求
   */
  patch<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return instance.patch(url, data, config)
  }
}

export default new API()
