/**
 * 认证相关API接口
 * 包括：登录、注册、令牌验证等
 */
import request from '@/utils/request'

/**
 * 用户登录
 * @param {Object} data - 登录信息
 * @param {string} data.phone - 手机号（11位）
 * @param {string} data.password - 密码（明文）
 * @returns {Promise} 返回登录结果，包含token和用户信息
 * 
 * 示例返回数据：
 * {
 *   token: "eyJhbGciOiJIUzUxMiJ9...",
 *   userId: "200000001",
 *   realName: "张三",
 *   phone: "13912345678",
 *   licensePlate: "京A12345",
 *   balance: 500.00,
 *   role: "user", // admin-管理员, user-普通用户
 *   status: "normal" // normal-正常, frozen-冻结
 * }
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 * @param {Object} data - 注册信息
 * @param {string} data.phone - 手机号（必填，11位）
 * @param {string} data.password - 密码（必填，明文）
 * @param {string} data.confirmPassword - 确认密码（必填，需与password一致）
 * @param {string} data.realName - 真实姓名（必填）
 * @param {string} data.idCard - 身份证号（必填，18位）
 * @param {string} data.gender - 性别（必填，男/女）
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.licensePlate - 车牌号（必填）
 * @returns {Promise} 返回注册结果，自动登录并返回token和用户信息
 * 
 * 注意：
 * 1. 系统会自动生成9位数字用户ID（从200000001开始）
 * 2. 会根据身份证号自动计算年龄
 * 3. 注册成功后自动登录
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

/**
 * JWT令牌验证测试
 * 用于测试token是否有效
 * @returns {Promise} 返回验证结果
 */
export function testToken() {
  return request({
    url: '/auth/test',
    method: 'get'
  })
}

