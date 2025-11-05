import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    // 如果返回的code不是200，也当作错误处理
    if (response.data && response.data.code && response.data.code !== 200) {
      return Promise.reject(new Error(response.data.message || '请求失败'))
    }
    return response.data
  },
  error => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        // 401错误，清除token并跳转登录
        localStorage.removeItem('token')
        ElMessage.error(data?.message || '未登录或登录已过期')
        // 避免在路由守卫中重复跳转
        if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
          router.push('/login')
        }
      } else {
        ElMessage.error(data?.message || data?.data || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      ElMessage.error(error.message || '请求失败，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default api

