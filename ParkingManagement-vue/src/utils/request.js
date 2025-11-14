/**
 * axios 请求封装
 * 统一处理请求和响应，添加token认证
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from './auth'
import router from '@/router'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 所有请求都会自动加上 /api 前缀，通过vite代理转发到后端
  timeout: 10000 // 请求超时时间 10秒
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从本地存储获取token
    const token = getToken()
    
    // 如果token存在，添加到请求头
    // 注意：格式为 "Bearer token"，Bearer后面有空格
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    return config
  },
  error => {
    // 请求错误处理
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 获取响应数据
    const res = response.data
    
    // 如果响应码不是200，说明请求出错
    if (res.code !== 200) {
      // 显示错误消息
      ElMessage({
        message: res.message || '请求失败',
        type: 'error',
        duration: 3000
      })
      
      // 如果是token相关错误（401未授权、2001token无效、2002token过期）
      if (res.code === 401 || res.code === 2001 || res.code === 2002) {
        // 清除本地token
        removeToken()
        // 跳转到登录页
        router.push('/login')
      }
      
      // 返回错误，让调用方可以继续处理
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    // 请求成功，返回data数据
    return res.data
  },
  error => {
    // HTTP错误处理
    console.error('响应错误:', error)
    
    let message = '网络错误，请稍后重试'
    
    if (error.response) {
      // 服务器返回了错误状态码
      switch (error.response.status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未授权，请先登录'
          removeToken()
          router.push('/login')
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = error.response.data.message || '请求失败'
      }
    } else if (error.message.includes('timeout')) {
      message = '请求超时，请检查网络'
    } else if (error.message.includes('Network Error')) {
      message = '网络连接失败，请检查网络'
    }
    
    ElMessage({
      message: message,
      type: 'error',
      duration: 3000
    })
    
    return Promise.reject(error)
  }
)

export default service

