/**
 * 管理员相关API接口
 * 包括：仪表板统计、用户管理、车位管理、停车记录管理、财务管理、公告管理
 */
import request from '@/utils/request'

// ==================== 仪表板统计 ====================

/**
 * 获取仪表板统计数据
 * @returns {Promise} 返回各项统计数据
 * 
 * 返回数据示例：
 * {
 *   todayParkingUsers: 15,        // 今日停车用户数
 *   currentOccupiedSpaces: 8,     // 当前占用车位数
 *   todayIncome: 450.00,          // 今日收入
 *   availableSpaces: 15,          // 空闲车位数
 *   occupiedSpaces: 8,            // 占用车位数
 *   faultSpaces: 1,               // 故障车位数
 *   maintenanceSpaces: 1,         // 维护中车位数
 *   totalSpaces: 25,              // 车位总数
 *   totalUsers: 100,              // 注册用户总数
 *   normalUsers: 95,              // 正常用户数
 *   frozenUsers: 5                // 冻结用户数
 * }
 */
export function getDashboardStatistics() {
  return request({
    url: '/admin/dashboard/statistics',
    method: 'get'
  })
}

// ==================== 用户管理 ====================

/**
 * 查询用户列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.userId - 用户ID
 * @param {string} params.phone - 手机号（模糊查询）
 * @param {string} params.realName - 真实姓名（模糊查询）
 * @param {string} params.licensePlate - 车牌号（模糊查询）
 * @param {string} params.status - 账户状态（normal-正常, frozen-冻结）
 * @returns {Promise} 返回用户列表
 */
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 查询用户详情
 * @param {string} userId - 用户ID
 * @returns {Promise} 返回用户详细信息
 */
export function getUserDetail(userId) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {string} userId - 用户ID
 * @param {Object} data - 更新的用户数据
 * @param {string} data.realName - 真实姓名
 * @param {string} data.email - 邮箱
 * @param {string} data.licensePlate - 车牌号
 * @param {number} data.balance - 余额
 * @param {string} data.status - 状态（normal, frozen）
 * @returns {Promise}
 */
export function updateUser(userId, data) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'put',
    data
  })
}

/**
 * 重置用户密码
 * @param {string} userId - 用户ID
 * @param {Object} data - 密码数据
 * @param {string} data.newPassword - 新密码
 * @returns {Promise}
 */
export function resetUserPassword(userId, data) {
  return request({
    url: `/admin/users/${userId}/password`,
    method: 'put',
    data
  })
}

/**
 * 冻结用户账户
 * @param {string} userId - 用户ID
 * @returns {Promise}
 */
export function freezeUser(userId) {
  return request({
    url: `/admin/users/${userId}/freeze`,
    method: 'put'
  })
}

/**
 * 解冻用户账户
 * @param {string} userId - 用户ID
 * @returns {Promise}
 */
export function unfreezeUser(userId) {
  return request({
    url: `/admin/users/${userId}/unfreeze`,
    method: 'put'
  })
}

// ==================== 车位管理 ====================

/**
 * 创建车位
 * @param {Object} data - 车位数据
 * @param {string} data.spaceNo - 车位编号（必填）
 * @param {string} data.spaceName - 车位名称（必填）
 * @param {string} data.spaceType - 车位类型（必填，standard-标准/large-大型/disabled-残疾人/vip-VIP）
 * @param {string} data.area - 所属区域（必填，A区/B区/地下车库/VIP区）
 * @param {number} data.pricePerHour - 每小时价格（必填）
 * @param {string} data.description - 描述（可选）
 * @returns {Promise}
 */
export function createParkingSpace(data) {
  return request({
    url: '/admin/parking-spaces',
    method: 'post',
    data
  })
}

/**
 * 查询车位列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.area - 所属区域
 * @param {string} params.status - 车位状态（available-空闲/occupied-占用/fault-故障/maintenance-维护）
 * @param {string} params.spaceType - 车位类型
 * @returns {Promise} 返回车位列表
 */
export function getParkingSpaceList(params) {
  return request({
    url: '/admin/parking-spaces',
    method: 'get',
    params
  })
}

/**
 * 查询车位详情
 * @param {string} spaceNo - 车位编号
 * @returns {Promise} 返回车位详细信息
 */
export function getParkingSpaceDetail(spaceNo) {
  return request({
    url: `/admin/parking-spaces/${spaceNo}`,
    method: 'get'
  })
}

/**
 * 更新车位信息
 * @param {string} spaceNo - 车位编号
 * @param {Object} data - 更新的车位数据
 * @returns {Promise}
 */
export function updateParkingSpace(spaceNo, data) {
  return request({
    url: `/admin/parking-spaces/${spaceNo}`,
    method: 'put',
    data
  })
}

/**
 * 删除车位
 * @param {string} spaceNo - 车位编号
 * @returns {Promise}
 */
export function deleteParkingSpace(spaceNo) {
  return request({
    url: `/admin/parking-spaces/${spaceNo}`,
    method: 'delete'
  })
}

/**
 * 更新车位状态
 * @param {string} spaceNo - 车位编号
 * @param {string} status - 新状态（available-空闲/occupied-占用/fault-故障/maintenance-维护）
 * @returns {Promise}
 */
export function updateParkingSpaceStatus(spaceNo, status) {
  return request({
    url: `/admin/parking-spaces/${spaceNo}/status`,
    method: 'put',
    params: { status }
  })
}

// ==================== 停车记录管理 ====================

/**
 * 查询停车记录列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.userId - 用户ID
 * @param {string} params.spaceNo - 车位编号
 * @param {string} params.licensePlate - 车牌号（模糊查询）
 * @param {string} params.status - 停车状态（parking-停车中/completed-已完成/overtime-超时/forced_leave-强制离场）
 * @param {string} params.startTimeBegin - 开始时间范围起始
 * @param {string} params.startTimeEnd - 开始时间范围结束
 * @returns {Promise} 返回停车记录列表
 */
export function getParkingRecordList(params) {
  return request({
    url: '/admin/parking-records',
    method: 'get',
    params
  })
}

/**
 * 查询当前正在停车的记录
 * @returns {Promise} 返回当前停车记录列表
 */
export function getCurrentParkingRecords() {
  return request({
    url: '/admin/parking-records/current',
    method: 'get'
  })
}

/**
 * 查询停车记录详情
 * @param {string} recordNo - 停车记录编号
 * @returns {Promise} 返回停车记录详细信息
 */
export function getParkingRecordDetail(recordNo) {
  return request({
    url: `/admin/parking-records/${recordNo}`,
    method: 'get'
  })
}

/**
 * 强制离场
 * @param {Object} data - 强制离场数据
 * @param {string} data.recordNo - 停车记录编号（必填）
 * @param {string} data.remark - 备注说明（可选）
 * @returns {Promise}
 */
export function forceLeave(data) {
  return request({
    url: '/admin/parking-records/force-leave',
    method: 'post',
    data
  })
}

// ==================== 财务管理 ====================

/**
 * 创建充值卡
 * @param {Object} data - 充值卡数据
 * @param {number} data.amount - 充值金额（必填）
 * @param {string} data.expireTime - 过期时间（必填，格式：2025-12-31T23:59:59）
 * @returns {Promise} 返回充值卡卡号
 */
export function createRechargeCard(data) {
  return request({
    url: '/admin/financial/recharge-cards',
    method: 'post',
    data
  })
}

/**
 * 查询充值卡列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.cardNo - 卡号（模糊查询）
 * @param {string} params.status - 卡片状态（unused-未使用/used-已使用/expired-已过期）
 * @param {string} params.usedByUserId - 使用者用户ID
 * @returns {Promise} 返回充值卡列表
 */
export function getRechargeCardList(params) {
  return request({
    url: '/admin/financial/recharge-cards',
    method: 'get',
    params
  })
}

/**
 * 删除充值卡
 * @param {string} cardNo - 充值卡卡号
 * @returns {Promise}
 */
export function deleteRechargeCard(cardNo) {
  return request({
    url: `/admin/financial/recharge-cards/${cardNo}`,
    method: 'delete'
  })
}

/**
 * 手动为用户充值
 * @param {Object} data - 充值数据
 * @param {string} data.userId - 用户ID（必填）
 * @param {number} data.amount - 充值金额（必填）
 * @param {string} data.remark - 备注说明（可选）
 * @returns {Promise}
 */
export function manualRecharge(data) {
  return request({
    url: '/admin/financial/manual-recharge',
    method: 'post',
    data
  })
}

/**
 * 查询充值记录列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.userId - 用户ID
 * @param {string} params.startTime - 开始时间
 * @param {string} params.endTime - 结束时间
 * @returns {Promise} 返回充值记录列表
 */
export function getRechargeRecordList(params) {
  return request({
    url: '/admin/financial/recharge-records',
    method: 'get',
    params
  })
}

/**
 * 查询消费记录列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.userId - 用户ID
 * @param {string} params.consumptionType - 消费类型（parking-停车/renew-续费/overtime-超时）
 * @param {string} params.startTime - 开始时间
 * @param {string} params.endTime - 结束时间
 * @returns {Promise} 返回消费记录列表
 */
export function getConsumptionRecordList(params) {
  return request({
    url: '/admin/financial/consumption-records',
    method: 'get',
    params
  })
}

/**
 * 统计财务数据
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.startTime - 开始时间
 * @param {string} params.endTime - 结束时间
 * @returns {Promise} 返回财务统计数据
 * 
 * 返回数据示例：
 * {
 *   count: 50,              // 充值次数
 *   total_amount: 5000,     // 充值总额
 *   consumption_count: 120, // 消费次数
 *   consumption_amount: 3000 // 消费总额
 * }
 */
export function getFinancialStatistics(params) {
  return request({
    url: '/admin/financial/statistics',
    method: 'get',
    params
  })
}

// ==================== 公告管理 ====================

/**
 * 创建公告
 * @param {Object} data - 公告数据
 * @param {string} data.title - 公告标题（必填）
 * @param {string} data.content - 公告内容（必填）
 * @param {string} data.type - 公告类型（必填，notice-通知/maintenance-维护/rule_change-规则变更）
 * @returns {Promise} 返回公告ID
 */
export function createAnnouncement(data) {
  return request({
    url: '/admin/announcements',
    method: 'post',
    data
  })
}

/**
 * 查询公告列表
 * @param {Object} params - 查询参数（可选）
 * @param {string} params.type - 公告类型
 * @param {string} params.status - 公告状态（published-已发布/draft-草稿/archived-已归档）
 * @returns {Promise} 返回公告列表
 */
export function getAnnouncementList(params) {
  return request({
    url: '/admin/announcements',
    method: 'get',
    params
  })
}

/**
 * 查询公告详情
 * @param {number} id - 公告ID
 * @returns {Promise} 返回公告详细信息
 */
export function getAnnouncementDetail(id) {
  return request({
    url: `/admin/announcements/${id}`,
    method: 'get'
  })
}

/**
 * 更新公告
 * @param {number} id - 公告ID
 * @param {Object} data - 更新的公告数据
 * @returns {Promise}
 */
export function updateAnnouncement(id, data) {
  return request({
    url: `/admin/announcements/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除公告
 * @param {number} id - 公告ID
 * @returns {Promise}
 */
export function deleteAnnouncement(id) {
  return request({
    url: `/admin/announcements/${id}`,
    method: 'delete'
  })
}

