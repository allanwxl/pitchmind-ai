import axios, { AxiosError, type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

interface ApiResponse<T> {
  code: number
  message: string
  data: T
  traceId: string
}

const client = axios.create({
  timeout: 60000
})

client.interceptors.request.use((config) => {
  const adminToken = localStorage.getItem('football_admin_token')
  if (adminToken && config.url?.startsWith('/admin')) {
    config.headers.Authorization = `Bearer ${adminToken}`
  } else {
    const userToken = localStorage.getItem('football_user_token')
    if (userToken) {
      config.headers.Authorization = `Bearer ${userToken}`
    }
  }
  if (config.url?.startsWith('/admin') || config.url?.startsWith('/api')) {
    config.url = `/backend${config.url}`
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiResponse<unknown>
    if (typeof payload?.code === 'number' && payload.code !== 0) {
      throw new Error(payload.message || '请求失败')
    }
    return payload?.data ?? response.data
  },
  (error: AxiosError<ApiResponse<unknown>>) => {
    const message = error.response?.data?.message || error.message || '网络请求失败'
    const isAuth = error.response?.status === 401
    const silent = (error.config as (AxiosRequestConfig & { silent?: boolean }) | undefined)?.silent
    if (!isAuth && !silent) {
      ElMessage.error(message)
    }
    if (isAuth && location.pathname.startsWith('/admin')) {
      localStorage.removeItem('football_admin_token')
      location.href = '/admin/login'
    }
    return Promise.reject(new Error(message))
  }
)

export const api = {
  get<T>(url: string, config?: AxiosRequestConfig) {
    return client.get<unknown, T>(url, config)
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return client.post<unknown, T>(url, data, config)
  },
  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return client.put<unknown, T>(url, data, config)
  },
  patch<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return client.patch<unknown, T>(url, data, config)
  },
  delete<T>(url: string, config?: AxiosRequestConfig) {
    return client.delete<unknown, T>(url, config)
  }
}

export interface PageResult<T> {
  items: T[]
  page: number
  pageSize: number
  total: number
}
