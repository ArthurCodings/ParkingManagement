/**
 * 用户状态管理
 * 使用Pinia管理用户登录状态、用户信息等
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, register } from '@/api/auth'
import { setToken, removeToken, getToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // 用户信息状态
  const token = ref(getToken() || '') // JWT令牌
  const userId = ref('') // 用户ID（9位数字）
  const realName = ref('') // 真实姓名
  const phone = ref('') // 手机号
  const licensePlate = ref('') // 车牌号
  const balance = ref(0) // 账户余额
  const role = ref('') // 角色：admin-管理员, user-普通用户
  const status = ref('') // 状态：normal-正常, frozen-冻结

  // 从token中恢复用户信息（页面刷新时使用）
  const restoreFromToken = () => {
    const tokenValue = getToken()
    if (tokenValue) {
      try {
        const payload = JSON.parse(atob(tokenValue.split('.')[1]))
        console.log('Token payload:', payload)
        if (payload.role) {
          role.value = payload.role
          userId.value = payload.userId || ''
          realName.value = payload.realName || ''
          phone.value = payload.phone || ''
          licensePlate.value = payload.licensePlate || ''
          console.log('从token恢复的用户信息:', {
            userId: userId.value,
            realName: realName.value,
            phone: phone.value,
            role: role.value
          })
        }
      } catch (error) {
        console.error('从token恢复用户信息失败:', error)
      }
    }
  }

  // 初始化时尝试从token恢复信息
  restoreFromToken()

  /**
   * 登录操作
   * @param {Object} loginForm - 登录表单数据
   * @param {string} loginForm.phone - 手机号
   * @param {string} loginForm.password - 密码
   * @returns {Promise}
   */
  const userLogin = async (loginForm) => {
    try {
      // 调用登录接口
      const data = await login(loginForm)
      
      // 保存token到localStorage
      setToken(data.token)
      
      // 保存用户信息到store
      token.value = data.token
      userId.value = data.userId
      realName.value = data.realName
      phone.value = data.phone
      licensePlate.value = data.licensePlate
      balance.value = data.balance
      role.value = data.role
      status.value = data.status
      
      return data
    } catch (error) {
      // 登录失败，清除token
      removeToken()
      throw error
    }
  }

  /**
   * 注册操作
   * @param {Object} registerForm - 注册表单数据
   * @returns {Promise}
   */
  const userRegister = async (registerForm) => {
    try {
      // 调用注册接口（注册成功后自动登录）
      const data = await register(registerForm)
      
      // 保存token到localStorage
      setToken(data.token)
      
      // 保存用户信息到store
      token.value = data.token
      userId.value = data.userId
      realName.value = data.realName
      phone.value = data.phone
      licensePlate.value = data.licensePlate
      balance.value = data.balance
      role.value = data.role
      status.value = data.status
      
      return data
    } catch (error) {
      // 注册失败，清除token
      removeToken()
      throw error
    }
  }

  /**
   * 退出登录
   */
  const logout = () => {
    // 清除token
    removeToken()
    
    // 清空用户信息
    token.value = ''
    userId.value = ''
    realName.value = ''
    phone.value = ''
    licensePlate.value = ''
    balance.value = 0
    role.value = ''
    status.value = ''
  }

  /**
   * 判断用户是否为管理员
   * @returns {boolean}
   */
  const isAdmin = () => {
    return role.value === 'admin'
  }

  /**
   * 判断用户是否为普通用户
   * @returns {boolean}
   */
  const isUser = () => {
    return role.value === 'user'
  }

  /**
   * 判断用户是否已登录
   * @returns {boolean}
   */
  const isLoggedIn = () => {
    return !!token.value
  }

  return {
    // 状态
    token,
    userId,
    realName,
    phone,
    licensePlate,
    balance,
    role,
    status,
    
    // 方法
    userLogin,
    userRegister,
    logout,
    isAdmin,
    isUser,
    isLoggedIn,
    restoreFromToken
  }
})

