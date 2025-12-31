import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    console.log('API response:', res) // 调试用
    token.value = res.data.token
    user.value = res.data.user
    localStorage.setItem('token', res.data.token)
    // 同时保存用户信息到 localStorage
    localStorage.setItem('user', JSON.stringify(res.data.user))
    return res.data
  }

  const register = async (data) => {
    await request.post('/auth/register', data)
  }

  const getInfo = async () => {
    const res = await request.get('/auth/info')
    user.value = res.data
    return res.data
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
  }

  return { user, token, login, register, getInfo, logout }
})
