<!--
  停车管理页面
  管理当前停车、续费、离场
-->
<template>
  <div class="parking-page">
    <!-- 当前停车状态 -->
    <el-card v-if="currentParking" class="tech-card parking-status-card">
      <div class="status-header">
        <h2>
          <el-icon color="#ff9800"><Position /></el-icon>
          正在停车
        </h2>
        <el-tag type="warning" size="large">进行中</el-tag>
      </div>

      <!-- 停车信息网格 -->
      <div class="parking-grid">
        <!-- 车位信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Location /></el-icon>
            车位信息
          </div>
          <div class="info-content">
            <div class="info-row">
              <span class="label">车位编号：</span>
              <span class="value">{{ currentParking.spaceNo }}</span>
            </div>
            <div class="info-row">
              <span class="label">车牌号：</span>
              <span class="value">{{ currentParking.licensePlate }}</span>
            </div>
            <div class="info-row">
              <span class="label">记录编号：</span>
              <span class="value">{{ currentParking.recordNo }}</span>
            </div>
          </div>
        </div>

        <!-- 时间信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Clock /></el-icon>
            时间信息
          </div>
          <div class="info-content">
            <div class="info-row">
              <span class="label">开始时间：</span>
              <span class="value">{{ formatDateTime(currentParking.startTime) }}</span>
            </div>
            <div class="info-row">
              <span class="label">计划时长：</span>
              <span class="value highlight">{{ currentParking.plannedHours }} 小时</span>
            </div>
            <div class="info-row">
              <span class="label">实际时长：</span>
              <span class="value">{{ currentParking.actualHours || '-' }} 小时</span>
            </div>
            <div class="info-row">
              <span class="label">已停时长：</span>
              <span class="value">{{ getElapsedHours() }} 小时</span>
            </div>
            <div v-if="isOverdue()" class="info-row overdue-warning">
              <span class="label">超时状态：</span>
              <span class="value overdue">已超时 {{ getOverdueHours() }} 小时</span>
            </div>
          </div>
        </div>

        <!-- 费用信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Money /></el-icon>
            费用信息
          </div>
          <div class="info-content">
            <div class="info-row">
              <span class="label">计划费用：</span>
              <span class="value price">¥{{ currentParking.plannedFee.toFixed(2) }}</span>
            </div>
            <div class="info-row">
              <span class="label">实际费用：</span>
              <span class="value price">{{ currentParking.actualFee ? `¥${currentParking.actualFee.toFixed(2)}` : '-' }}</span>
            </div>
            <div class="info-row">
              <span class="label">超时费用：</span>
              <span class="value">{{ currentParking.overtimeFee.toFixed(2) }}</span>
            </div>
            <div v-if="isOverdue()" class="info-row">
              <span class="label">预计超时费用：</span>
              <span class="value overdue-fee">¥{{ getEstimatedOvertimeFee().toFixed(2) }}</span>
            </div>
            <div v-if="isOverdue()" class="info-row">
              <span class="label">总费用预估：</span>
              <span class="value total-fee">¥{{ getTotalEstimatedFee().toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <!-- 备注信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Document /></el-icon>
            备注信息
          </div>
          <div class="info-content">
            <div class="remark-text">
              {{ currentParking.remark || '暂无备注' }}
            </div>
            <div class="status-info">
              <span class="label">状态：</span>
              <el-tag :type="getStatusType(currentParking.status)">
                {{ getStatusName(currentParking.status) }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="parking-actions">
        <el-button 
          type="primary" 
          size="large" 
          @click="showRenewDialog"
          :loading="renewLoading"
        >
          <el-icon><Plus /></el-icon>
          续费停车
        </el-button>
        <el-button 
          type="danger" 
          size="large" 
          @click="handleLeave"
          :loading="leaveLoading"
        >
          <el-icon><SwitchButton /></el-icon>
          离场结算
        </el-button>
        <el-button 
          size="large" 
          @click="refreshParking"
          :loading="loading"
        >
          <el-icon><RefreshRight /></el-icon>
          刷新状态
        </el-button>
      </div>
    </el-card>

    <!-- 未停车状态 -->
    <el-card v-else class="tech-card no-parking-card">
      <el-empty description="当前没有停车">
        <template #image>
          <el-icon :size="100" color="#909399">
            <Position />
          </el-icon>
        </template>
        <el-button type="primary" @click="goToSpaces">
          <el-icon><LocationInformation /></el-icon>
          前往车位查看
        </el-button>
      </el-empty>
    </el-card>

    <!-- 续费对话框 -->
    <el-dialog 
      v-model="renewDialogVisible" 
      title="续费停车" 
      width="500px"
    >
      <el-alert 
        title="续费说明" 
        type="info" 
        :closable="false"
        style="margin-bottom: 20px;"
      >
        续费将延长您的停车时间，费用将从账户余额中扣除
      </el-alert>

      <el-form :model="renewForm" label-width="100px">
        <el-form-item label="当前记录">
          <el-input :value="currentParking?.recordNo" disabled />
        </el-form-item>
        
        <el-form-item label="续费时长">
          <el-input-number 
            v-model="renewForm.renewHours" 
            :min="1" 
            :max="24"
            @change="calculateRenewFee"
          />
          <span style="margin-left: 10px;">小时</span>
        </el-form-item>
        
        <el-form-item label="续费金额">
          <div class="fee-display">
            <span class="fee-amount">¥{{ renewFee.toFixed(2) }}</span>
          </div>
        </el-form-item>
        
        <el-form-item label="账户余额">
          <div class="balance-display">
            <span :class="renewBalanceEnough ? 'balance-enough' : 'balance-not-enough'">
              ¥{{ userBalance.toFixed(2) }}
            </span>
            <span v-if="!renewBalanceEnough" class="insufficient-tip">
              （余额不足，请先充值）
            </span>
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="renewDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="confirmRenew"
          :disabled="!renewBalanceEnough"
          :loading="renewLoading"
        >
          确认续费
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCurrentParking, renewParking, leaveParking } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 定义emit
const emit = defineEmits(['refresh', 'navigate'])

// 加载状态
const loading = ref(false)
const renewLoading = ref(false)
const leaveLoading = ref(false)

// 当前停车记录
const currentParking = ref(null)

// 续费对话框
const renewDialogVisible = ref(false)
const renewForm = reactive({
  renewHours: 2
})

// 续费金额（需要根据车位单价计算，这里暂时假设5元/小时）
const renewFee = ref(0)

// 用户余额
const userBalance = computed(() => userStore.balance)

// 续费余额是否充足
const renewBalanceEnough = computed(() => userBalance.value >= renewFee.value)

/**
 * 加载当前停车状态
 */
const loadCurrentParking = async () => {
  loading.value = true
  try {
    const data = await getCurrentParking()
    currentParking.value = data
  } catch (error) {
    console.error('加载停车状态失败:', error)
    ElMessage.error('加载停车状态失败')
  } finally {
    loading.value = false
  }
}

/**
 * 刷新停车状态
 */
const refreshParking = () => {
  loadCurrentParking()
  ElMessage.success('刷新成功')
}

/**
 * 格式化日期时间
 */
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '-'
  const date = new Date(dateTimeStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/**
 * 计算已停时长（小时）
 */
const getElapsedHours = () => {
  if (!currentParking.value?.startTime) return 0
  const startTime = new Date(currentParking.value.startTime)
  const now = new Date()
  const diffMs = now.getTime() - startTime.getTime()
  return Math.max(0, Math.floor(diffMs / (1000 * 60 * 60))) // 向下取整到小时
}

/**
 * 判断是否超时
 */
const isOverdue = () => {
  if (!currentParking.value?.plannedHours) return false
  const elapsedHours = getElapsedHours()
  return elapsedHours > currentParking.value.plannedHours
}

/**
 * 计算超时时长（小时）
 */
const getOverdueHours = () => {
  if (!isOverdue()) return 0
  const elapsedHours = getElapsedHours()
  return elapsedHours - currentParking.value.plannedHours
}

/**
 * 计算预计超时费用
 * 注意：这里需要知道车位单价，暂时假设5元/小时
 */
const getEstimatedOvertimeFee = () => {
  if (!isOverdue()) return 0
  const overdueHours = getOverdueHours()
  // 简化处理：假设超时费用为每小时5元
  // 实际应该从车位信息中获取单价
  return overdueHours * 5
}

/**
 * 计算总费用预估
 */
const getTotalEstimatedFee = () => {
  if (!currentParking.value) return 0
  const baseFee = currentParking.value.plannedFee
  const overtimeFee = getEstimatedOvertimeFee()
  return baseFee + overtimeFee
}

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const typeMap = {
    parking: 'warning',
    completed: 'success',
    overtime: 'danger',
    forced_leave: 'info'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取状态名称
 */
const getStatusName = (status) => {
  const nameMap = {
    parking: '停车中',
    completed: '已完成',
    overtime: '超时',
    forced_leave: '强制离场'
  }
  return nameMap[status] || status
}

/**
 * 显示续费对话框
 */
const showRenewDialog = () => {
  renewForm.renewHours = 2
  calculateRenewFee()
  renewDialogVisible.value = true
}

/**
 * 计算续费金额
 * 注意：这里简化处理，假设每小时5元
 * 实际应该从车位信息中获取单价
 */
const calculateRenewFee = () => {
  // 简化处理：假设续费价格为每小时5元
  renewFee.value = renewForm.renewHours * 5
}

/**
 * 确认续费
 */
const confirmRenew = async () => {
  if (!renewBalanceEnough.value) {
    ElMessage.warning('账户余额不足，请先充值')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认续费 ${renewForm.renewHours} 小时，需支付 ¥${renewFee.value.toFixed(2)}？`,
      '确认续费',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    renewLoading.value = true
    await renewParking({
      renewHours: renewForm.renewHours
    })

    ElMessage.success('续费成功！')
    
    // 关闭对话框
    renewDialogVisible.value = false
    
    // 刷新停车状态
    loadCurrentParking()
    
    // 刷新用户信息（更新余额）
    emit('refresh')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('续费失败:', error)
    }
  } finally {
    renewLoading.value = false
  }
}

/**
 * 离场
 */
const handleLeave = async () => {
  // 检查是否超时，如果超时则显示额外费用提示
  let confirmMessage = '确认要离场吗？系统将结束当前停车并进行费用结算。'
  
  if (isOverdue()) {
    const overdueHours = getOverdueHours()
    const overtimeFee = getEstimatedOvertimeFee()
    const totalFee = getTotalEstimatedFee()
    
    confirmMessage = `检测到您已超时 ${overdueHours} 小时，将产生额外费用 ¥${overtimeFee.toFixed(2)}，总费用约 ¥${totalFee.toFixed(2)}。确认要离场吗？`
  }

  try {
    await ElMessageBox.confirm(
      confirmMessage,
      '确认离场',
      {
        confirmButtonText: '确认离场',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    leaveLoading.value = true
    const result = await leaveParking()

    // 显示结算信息
    if (result && result.actualFee) {
      ElMessage.success({
        message: `离场成功！实际费用：¥${result.actualFee.toFixed(2)}，已从账户扣除。`,
        duration: 5000
      })
    } else {
      ElMessage.success('离场成功！')
    }
    
    // 刷新停车状态
    loadCurrentParking()
    
    // 刷新用户信息（更新余额）
    emit('refresh')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('离场失败:', error)
    }
  } finally {
    leaveLoading.value = false
  }
}

/**
 * 前往车位查看
 */
const goToSpaces = () => {
  emit('navigate', 'spaces')
}

// 组件挂载时加载数据
onMounted(() => {
  loadCurrentParking()
})
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.parking-page {
  max-width: 1200px;
  margin: 0 auto;
}

/* ==================== 停车状态卡片 ==================== */
.parking-status-card {
  background: linear-gradient(135deg, rgba(255, 152, 0, 0.05) 0%, rgba(251, 140, 0, 0.02) 100%);
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid var(--border-light);
}

.status-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
  font-size: 24px;
}

/* 停车信息网格 */
.parking-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.info-section {
  background: #fff;
  border-radius: var(--radius-medium);
  padding: 20px;
  box-shadow: var(--shadow-small);
  transition: all 0.3s;
}

.info-section:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-light);
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-row .label {
  color: var(--text-secondary);
  font-size: 14px;
}

.info-row .value {
  color: var(--text-primary);
  font-weight: 500;
  font-size: 14px;
}

.info-row .value.highlight {
  color: var(--primary-color);
  font-size: 16px;
  font-weight: bold;
}

.info-row .value.price {
  color: var(--success-color);
  font-weight: bold;
}

.overdue-warning {
  background: rgba(244, 67, 54, 0.1);
  border-radius: var(--radius-small);
  padding: 8px;
  margin-top: 8px;
}

.overdue {
  color: var(--danger-color);
  font-weight: bold;
}

.overdue-fee {
  color: var(--danger-color);
  font-weight: bold;
}

.total-fee {
  color: var(--primary-color);
  font-weight: bold;
  font-size: 16px;
}

.remark-text {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  padding: 10px;
  background: var(--bg-secondary);
  border-radius: var(--radius-small);
  min-height: 60px;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

/* 操作按钮 */
.parking-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid var(--border-light);
}

/* ==================== 未停车状态 ==================== */
.no-parking-card {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ==================== 对话框内容 ==================== */
.fee-display {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
}

.balance-display {
  display: flex;
  align-items: center;
  gap: 10px;
}

.balance-enough {
  font-size: 18px;
  font-weight: bold;
  color: var(--success-color);
}

.balance-not-enough {
  font-size: 18px;
  font-weight: bold;
  color: var(--danger-color);
}

.insufficient-tip {
  color: var(--danger-color);
  font-size: 14px;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 768px) {
  .parking-grid {
    grid-template-columns: 1fr;
  }

  .parking-actions {
    flex-direction: column;
  }

  .parking-actions .el-button {
    width: 100%;
  }
}
</style>

