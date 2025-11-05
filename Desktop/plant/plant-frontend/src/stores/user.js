import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../utils/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const login = async (username, password) => {
    const res = await api.post('/user/login', { username, password })
    if (res.code === 200) {
      token.value = res.data.token
      localStorage.setItem('token', res.data.token)
      await getUserInfo()
      return true
    }
    return false
  }

  const register = async (username, password, phone, nickname) => {
    const res = await api.post('/user/register', { username, password, phone, nickname })
    if (res.code === 200) {
      token.value = res.data.token
      localStorage.setItem('token', res.data.token)
      await getUserInfo()
      return true
    }
    return false
  }

  const getUserInfo = async () => {
    try {
      const res = await api.get('/user/info')
      if (res.code === 200) {
        userInfo.value = res.data
      }
    } catch (error) {
      console.error('获取用户信息失败', error)
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const isAdmin = () => {
    if (!userInfo.value) return false
    // 检查role字段或username是否为admin
    return userInfo.value.role === 'ADMIN' || userInfo.value.username === 'admin'
  }

  return {
    token,
    userInfo,
    login,
    register,
    getUserInfo,
    logout,
    isAdmin
  }
})

