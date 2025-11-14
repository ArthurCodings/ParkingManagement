/**
 * Token管理工具
 * 负责JWT token的存储、获取和删除
 */

// Token在localStorage中的key名称
const TOKEN_KEY = 'parking_token'

/**
 * 获取本地存储的token
 * @returns {string|null} token字符串，如果不存在返回null
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 保存token到本地存储
 * @param {string} token - JWT token字符串
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 删除本地存储的token（用于退出登录）
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 检查用户是否已登录（是否有token）
 * @returns {boolean} true表示已登录，false表示未登录
 */
export function isLoggedIn() {
  return !!getToken()
}

