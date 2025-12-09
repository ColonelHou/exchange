import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { User, LoginResponse } from '../types'
import api from '../api/http'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const accessToken = ref<string>('')
  const refreshToken = ref<string>('')
  const expiresIn = ref<number>(0)

  const isAuthenticated = computed(() => !!accessToken.value)

  /**
   * 从 localStorage 加载认证信息
   */
  const loadFromStorage = () => {
    const stored = localStorage.getItem('auth')
    if (stored) {
      const { user: storedUser, accessToken: token, refreshToken: refresh, expiresIn: expires } = JSON.parse(stored)
      user.value = storedUser
      accessToken.value = token
      refreshToken.value = refresh
      expiresIn.value = expires
    }
  }

  /**
   * 保存认证信息到 localStorage
   */
  const saveToStorage = (response: LoginResponse) => {
    const authData = {
      user: response.user,
      accessToken: response.access_token || response.token || '',
      refreshToken: response.refresh_token || '',
      expiresIn: response.expires_in || 3600
    }
    localStorage.setItem('auth', JSON.stringify(authData))
  }

  /**
   * 用户登录
   */
  const login = async (email: string, password: string) => {
    try {
      console.log('[Auth] Attempting login with email:', email)
      const response = await api.post<LoginResponse>('/auth/login', {
        email,
        password
      })

      console.log('[Auth] Login response:', response)

      // response 是 { code, message, data: LoginResponse }
      if (response && response.code === 200 && response.data) {
        const loginResponse = response.data as LoginResponse
        console.log('[Auth] Login response data:', loginResponse)

        user.value = loginResponse.user
        accessToken.value = loginResponse.access_token || loginResponse.token || ''
        refreshToken.value = loginResponse.refresh_token || ''
        expiresIn.value = loginResponse.expires_in || 3600

        console.log('[Auth] Login successful, token:', accessToken.value.substring(0, 20) + '...')
        saveToStorage(loginResponse)
        return true
      } else {
        console.error('[Auth] Login response invalid:', response)
        return false
      }
    } catch (error) {
      console.error('[Auth] Login error:', error)
      return false
    }
  }

  /**
   * 用户注册
   */
  const register = async (email: string, password: string, nickname?: string) => {
    try {
      const response = await api.post<LoginResponse>('/auth/register', {
        email,
        password,
        nickname
      })

      if (response && response.data) {
        const loginResponse = response.data as LoginResponse
        user.value = loginResponse.user
        accessToken.value = loginResponse.access_token || loginResponse.token || ''
        refreshToken.value = loginResponse.refresh_token || ''
        expiresIn.value = loginResponse.expires_in || 3600

        saveToStorage(loginResponse)
        return true
      }
      return false
    } catch (error) {
      console.error('Register failed:', error)
      return false
    }
  }

  /**
   * 刷新 Token
   */
  const refreshAccessToken = async () => {
    try {
      const response = await api.post<LoginResponse>('/auth/refresh', {
        refresh_token: refreshToken.value
      })

      if (response.data) {
        const loginResponse = response.data
        accessToken.value = loginResponse.access_token
        expiresIn.value = loginResponse.expires_in

        saveToStorage(loginResponse)
        return true
      }
      return false
    } catch (error) {
      console.error('Refresh token failed:', error)
      logout()
      return false
    }
  }

  /**
   * 用户注销
   */
  const logout = () => {
    user.value = null
    accessToken.value = ''
    refreshToken.value = ''
    expiresIn.value = 0
    localStorage.removeItem('auth')
  }

  /**
   * 初始化认证状态（从 localStorage）
   */
  const init = () => {
    loadFromStorage()
  }

  return {
    user,
    accessToken,
    refreshToken,
    expiresIn,
    isAuthenticated,
    login,
    register,
    logout,
    refreshAccessToken,
    init
  }
})
