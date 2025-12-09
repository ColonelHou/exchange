/**
 * i18n 国际化管理
 */

import { ref, watch, computed } from 'vue'
import { messages } from './locales'

export type Locale = 'en' | 'zh'

// 创建全局响应式的语言状态
export const currentLocale = ref<Locale>('en')

// 初始化语言设置
const initLocale = () => {
  const saved = localStorage.getItem('app-locale') as Locale
  if (saved && (saved === 'en' || saved === 'zh')) {
    currentLocale.value = saved
  } else {
    // 根据浏览器语言设置默认语言
    const browserLang = navigator.language.toLowerCase()
    if (browserLang.startsWith('zh')) {
      currentLocale.value = 'zh'
    } else {
      currentLocale.value = 'en'
    }
  }
}

// 监听语言变化
watch(currentLocale, (newLocale) => {
  localStorage.setItem('app-locale', newLocale)
  document.documentElement.lang = newLocale
})

// 翻译函数
const t = (path: string, defaultValue?: string): string => {
  const keys = path.split('.')
  let value: any = messages[currentLocale.value]

  for (const key of keys) {
    if (value && typeof value === 'object') {
      value = value[key]
    } else {
      return defaultValue || path
    }
  }

  return typeof value === 'string' ? value : (defaultValue || path)
}

export class I18n {
  getLocale(): Locale {
    return currentLocale.value
  }

  setLocale(locale: Locale) {
    currentLocale.value = locale
  }

  t(path: string, defaultValue?: string): string {
    return t(path, defaultValue)
  }

  toggleLocale() {
    this.setLocale(this.getLocale() === 'en' ? 'zh' : 'en')
  }
}

export const i18n = new I18n()

// 初始化
initLocale()

// Vue 3 插件
const plugin = {
  install(app: any) {
    // 全局翻译函数，会响应式追踪 currentLocale 变化
    app.config.globalProperties.$t = function(path: string) {
      // 在this上下文中访问 currentLocale.value 以建立响应式依赖
      const locale = currentLocale.value
      const keys = path.split('.')
      let value: any = messages[locale]

      for (const key of keys) {
        if (value && typeof value === 'object') {
          value = value[key]
        } else {
          return path
        }
      }

      return typeof value === 'string' ? value : path
    }
    app.config.globalProperties.$i18n = i18n
    app.provide('i18n', i18n)
    app.provide('currentLocale', currentLocale)
  }
}

export default plugin
