/**
 * 用户主界面相关API接口
 * 包括：首页数据、车位查看、停车管理、个人中心、充值、公告等
 */
import request from '@/utils/request'

// ==================== 用户首页 ====================

/**
 * 获取用户首页数据
 * 包括用户基本信息、账户余额、当前停车状态等
 * @returns {Promise} 返回首页数据
 */
export function getUserHome() {
  return request({
    url: '/user/home',
    method: 'get'
  })
}

// ==================== 车位查看 ====================

/**
 * 查询车位列表（支持筛选）
 * @param {Object} params - 查询参数
 * @param {string} params.area - 所属区域（可选）: A区、B区、地下车库、VIP区
 * @param {string} params.status - 车位状态（可选）: available、occupied、fault、maintenance
 * @param {string} params.spaceType - 车位类型（可选）: standard、large、disabled、vip
 * @param {number} params.minPrice - 最低价格（可选）
 * @param {number} params.maxPrice - 最高价格（可选）
 * @returns {Promise} 返回车位列表
 */
export function getParkingSpaces(params) {
  return request({
    url: '/user/parking-spaces',
    method: 'get',
    params
  })
}

/**
 * 查询所有空闲车位
 * @returns {Promise} 返回空闲车位列表
 */
export function getAvailableSpaces() {
  return request({
    url: '/user/parking-spaces/available',
    method: 'get'
  })
}

/**
 * 查询车位详情
 * @param {string} spaceNo - 车位编号
 * @returns {Promise} 返回车位详情
 */
export function getSpaceDetail(spaceNo) {
  return request({
    url: `/user/parking-spaces/${spaceNo}`,
    method: 'get'
  })
}

// ==================== 停车管理 ====================

/**
 * 开始停车
 * @param {Object} data - 停车信息
 * @param {string} data.spaceNo - 车位编号
 * @param {number} data.plannedHours - 计划停车时长（小时），最少1小时
 * @returns {Promise} 返回停车结果
 */
export function startParking(data) {
  return request({
    url: '/user/parking/start',
    method: 'post',
    data
  })
}

/**
 * 查询当前停车状态
 * @returns {Promise} 返回当前停车记录，如果没有则返回null
 */
export function getCurrentParking() {
  return request({
    url: '/user/parking/current',
    method: 'get'
  })
}

/**
 * 续费停车
 * @param {Object} data - 续费信息
 * @param {number} data.renewHours - 续费时长（小时），最少1小时
 * @returns {Promise} 返回续费结果
 */
export function renewParking(data) {
  return request({
    url: '/user/parking/renew',
    method: 'post',
    data
  })
}

/**
 * 离场
 * @returns {Promise} 返回离场结果
 */
export function leaveParking() {
  return request({
    url: '/user/parking/leave',
    method: 'post'
  })
}

// ==================== 个人中心 ====================

/**
 * 获取用户详细信息
 * @returns {Promise} 返回用户详细信息
 */
export function getUserProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息
 * @param {string} data.realName - 真实姓名
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.licensePlate - 车牌号
 * @returns {Promise} 返回更新结果
 */
export function updateUserProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {Object} data - 密码信息
 * @param {string} data.oldPassword - 旧密码
 * @param {string} data.newPassword - 新密码
 * @param {string} data.confirmPassword - 确认新密码
 * @returns {Promise} 返回修改结果
 */
export function updatePassword(data) {
  return request({
    url: '/user/profile/password',
    method: 'put',
    data
  })
}

/**
 * 查询停车记录
 * @returns {Promise} 返回停车记录列表
 */
export function getParkingRecords() {
  return request({
    url: '/user/profile/parking-records',
    method: 'get'
  })
}

/**
 * 查询充值记录
 * @returns {Promise} 返回充值记录列表
 */
export function getRechargeRecords() {
  return request({
    url: '/user/profile/recharge-records',
    method: 'get'
  })
}

// ==================== 账户充值 ====================

/**
 * 查询充值卡信息
 * @param {string} cardNo - 充值卡卡号
 * @returns {Promise} 返回充值卡信息
 */
export function getRechargeCard(cardNo) {
  return request({
    url: `/user/recharge/card/${cardNo}`,
    method: 'get'
  })
}

/**
 * 充值
 * @param {Object} data - 充值信息
 * @param {string} data.cardNo - 充值卡卡号
 * @returns {Promise} 返回充值结果
 */
export function recharge(data) {
  return request({
    url: '/user/recharge',
    method: 'post',
    data
  })
}

// ==================== 公告查看 ====================

/**
 * 查询公告列表
 * @returns {Promise} 返回公告列表
 */
export function getAnnouncements() {
  return request({
    url: '/user/announcements',
    method: 'get'
  })
}

