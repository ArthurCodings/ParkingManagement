<!--
  用户首页概览
  展示用户信息、账户余额、当前停车状态
-->
<template>
  <div class="home-page">
    <!-- 欢迎卡片 -->
    <div class="welcome-section">
      <el-card class="tech-card welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>您好，{{ homeData.realName }}！</h2>
            <p>欢迎使用智能停车场管理系统</p>
          </div>
          <div class="welcome-icon">
            <el-icon :size="80" color="#667eea">
              <Sunny />
            </el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 数据概览卡片 -->
    <div class="data-cards">
      <!-- 用户信息卡片 -->
      <el-card class="tech-card data-card">
        <div class="card-header">
          <el-icon :size="24" color="#2196F3"><User /></el-icon>
          <span class="card-title">个人信息</span>
        </div>
        <div class="card-content">
          <div class="info-item">
            <span class="info-label">用户ID：</span>
            <span class="info-value">{{ homeData.userId }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号：</span>
            <span class="info-value">{{ homeData.phone }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">车牌号：</span>
            <span class="info-value">{{ homeData.licensePlate }}</span>
          </div>
        </div>
      </el-card>

      <!-- 账户余额卡片 -->
      <el-card class="tech-card data-card balance-highlight">
        <div class="card-header">
          <el-icon :size="24" color="#4caf50"><Wallet /></el-icon>
          <span class="card-title">账户余额</span>
        </div>
        <div class="card-content">
          <div class="balance-display">
            <span class="balance-symbol">¥</span>
            <span class="balance-amount">{{ homeData.balance.toFixed(2) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 停车状态卡片 -->
      <el-card class="tech-card data-card">
        <div class="card-header">
          <el-icon :size="24" :color="homeData.isParking ? '#ff9800' : '#999'">
            <Position />
          </el-icon>
          <span class="card-title">停车状态</span>
        </div>
        <div class="card-content">
          <div class="parking-status">
            <el-tag :type="homeData.isParking ? 'warning' : 'info'" size="large">
              {{ homeData.isParking ? '正在停车' : '未停车' }}
            </el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 当前停车信息 -->
    <div v-if="homeData.isParking && homeData.currentParking" class="parking-section">
      <el-card class="tech-card parking-card">
        <div class="parking-card-header">
          <h3>
            <el-icon><LocationInformation /></el-icon>
            当前停车信息
          </h3>
        </div>
        <div class="parking-info-grid">
          <div class="parking-info-item">
            <div class="info-icon">
              <el-icon :size="30" color="#2196F3"><Location /></el-icon>
            </div>
            <div class="info-detail">
              <div class="info-label">车位信息</div>
              <div class="info-value">{{ homeData.currentParking.spaceName }}</div>
              <div class="info-sub">编号：{{ homeData.currentParking.spaceNo }}</div>
            </div>
          </div>

          <div class="parking-info-item">
            <div class="info-icon">
              <el-icon :size="30" color="#4caf50"><Clock /></el-icon>
            </div>
            <div class="info-detail">
              <div class="info-label">停车时长</div>
              <div class="info-value">{{ homeData.currentParking.plannedHours }} 小时</div>
              <div class="info-sub">开始时间：{{ formatTime(homeData.currentParking.startTime) }}</div>
            </div>
          </div>

          <div class="parking-info-item">
            <div class="info-icon">
              <el-icon :size="30" color="#ff9800"><Timer /></el-icon>
            </div>
            <div class="info-detail">
              <div class="info-label">计划结束时间</div>
              <div class="info-value">{{ formatTime(homeData.currentParking.plannedEndTime) }}</div>
              <div class="info-sub">记录编号：{{ homeData.currentParking.recordNo }}</div>
            </div>
          </div>

          <div class="parking-info-item">
            <div class="info-icon">
              <el-icon :size="30" color="#f44336"><Money /></el-icon>
            </div>
            <div class="info-detail">
              <div class="info-label">已支付费用</div>
              <div class="info-value">¥{{ homeData.currentParking.plannedFee.toFixed(2) }}</div>
              <div class="info-sub">按计划时长预付</div>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="parking-actions">
          <el-button type="primary" @click="goToParking">
            <el-icon><EditPen /></el-icon>
            续费/离场管理
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 未停车时的快捷操作 -->
    <div v-else class="quick-actions">
      <el-card class="tech-card action-card">
        <div class="action-content">
          <el-icon :size="60" color="#667eea"><Position /></el-icon>
          <h3>当前未停车</h3>
          <p>立即查看空闲车位，开始停车</p>
          <el-button type="primary" size="large" @click="goToSpaces">
            <el-icon><LocationInformation /></el-icon>
            查看车位
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserHome } from '@/api/user'
import { useUserStore } from '@/stores/user'

// 定义emit事件
const emit = defineEmits(['refresh', 'navigate'])

const userStore = useUserStore()

// 首页数据
const homeData = ref({
  userId: '',
  realName: '',
  phone: '',
  licensePlate: '',
  balance: 0,
  isParking: false,
  currentParking: null
})

/**
 * 加载首页数据
 */
const loadHomeData = async () => {
  try {
    const data = await getUserHome()
    homeData.value = data
    
    // 更新store中的余额
    userStore.balance = data.balance
  } catch (error) {
    console.error('加载首页数据失败:', error)
    ElMessage.error('加载数据失败，请刷新重试')
  }
}

/**
 * 格式化时间戳
 */
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/**
 * 跳转到停车管理
 */
const goToParking = () => {
  // 触发自定义事件，通知父组件切换菜单
  emit('navigate', 'parking')
}

/**
 * 跳转到车位查看
 */
const goToSpaces = () => {
  // 触发自定义事件，通知父组件切换菜单
  emit('navigate', 'spaces')
}

// 组件挂载时加载数据
onMounted(() => {
  loadHomeData()
})
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* ==================== 欢迎区域 ==================== */
.welcome-section {
  margin-bottom: 24px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.welcome-card :deep(.el-card__body) {
  padding: 30px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  color: #fff;
  font-size: 28px;
  margin: 0 0 10px 0;
}

.welcome-text p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
  margin: 0;
}

.welcome-icon {
  opacity: 0.3;
}

/* ==================== 数据卡片区域 ==================== */
.data-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.data-card {
  transition: all 0.3s;
}

.data-card:hover {
  transform: translateY(-4px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid var(--border-light);
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-primary);
}

.card-content {
  padding: 10px 0;
}

/* 个人信息卡片 */
.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed var(--border-light);
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  color: var(--text-secondary);
  font-size: 14px;
}

.info-value {
  color: var(--text-primary);
  font-weight: 500;
}

/* 余额卡片 */
.balance-highlight {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1) 0%, rgba(56, 142, 60, 0.05) 100%);
}

.balance-display {
  text-align: center;
  padding: 20px 0;
}

.balance-symbol {
  font-size: 24px;
  color: var(--success-color);
  font-weight: bold;
  margin-right: 5px;
}

.balance-amount {
  font-size: 36px;
  color: var(--success-color);
  font-weight: bold;
}

/* 停车状态卡片 */
.parking-status {
  text-align: center;
  padding: 20px 0;
}

/* ==================== 当前停车信息 ==================== */
.parking-section {
  margin-bottom: 24px;
}

.parking-card {
  background: linear-gradient(135deg, rgba(33, 150, 243, 0.05) 0%, rgba(26, 35, 126, 0.02) 100%);
}

.parking-card-header {
  margin-bottom: 20px;
}

.parking-card-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--primary-dark);
  font-size: 20px;
  margin: 0;
}

.parking-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.parking-info-item {
  display: flex;
  gap: 15px;
  padding: 20px;
  background: #fff;
  border-radius: var(--radius-medium);
  box-shadow: var(--shadow-small);
  transition: all 0.3s;
}

.parking-info-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

.info-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
}

.info-detail {
  flex: 1;
}

.info-detail .info-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.info-detail .info-value {
  font-size: 18px;
  font-weight: bold;
  color: var(--text-primary);
  margin-bottom: 5px;
}

.info-detail .info-sub {
  font-size: 13px;
  color: var(--text-light);
}

.parking-actions {
  text-align: center;
  padding-top: 10px;
}

/* ==================== 快捷操作 ==================== */
.quick-actions {
  margin-bottom: 24px;
}

.action-card {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-content {
  text-align: center;
  padding: 40px;
}

.action-content h3 {
  font-size: 24px;
  color: var(--text-primary);
  margin: 20px 0 10px;
}

.action-content p {
  font-size: 16px;
  color: var(--text-secondary);
  margin-bottom: 30px;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 1200px) {
  .data-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .parking-info-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .data-cards {
    grid-template-columns: 1fr;
  }

  .welcome-content {
    flex-direction: column;
    text-align: center;
  }
}
</style>

