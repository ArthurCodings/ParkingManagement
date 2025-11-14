<!--
  管理员仪表板页面
  显示系统各项统计数据
-->
<template>
  <div class="dashboard-page">
    <el-row :gutter="24">
      <!-- 今日数据统计卡片 -->
      <el-col :span="8">
        <div class="stat-card stat-card-primary">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日停车用户数</div>
            <div class="stat-value">{{ statistics.todayParkingUsers }}</div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="stat-card stat-card-success">
          <div class="stat-icon">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">当前占用车位数</div>
            <div class="stat-value">{{ statistics.currentOccupiedSpaces }}</div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="stat-card stat-card-warning">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日收入（元）</div>
            <div class="stat-value">{{ statistics.todayIncome.toFixed(2) }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 车位状态统计 -->
    <el-row :gutter="24" style="margin-top: 24px;">
      <el-col :span="12">
        <el-card class="data-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Grid /></el-icon>
              <span>车位状态分布</span>
            </div>
          </template>
          
          <div class="space-stats">
            <div class="space-stat-item">
              <div class="space-stat-label">
                <span class="status-dot status-available"></span>
                空闲车位
              </div>
              <div class="space-stat-value">{{ statistics.availableSpaces }}</div>
            </div>

            <div class="space-stat-item">
              <div class="space-stat-label">
                <span class="status-dot status-occupied"></span>
                占用车位
              </div>
              <div class="space-stat-value">{{ statistics.occupiedSpaces }}</div>
            </div>

            <div class="space-stat-item">
              <div class="space-stat-label">
                <span class="status-dot status-fault"></span>
                故障车位
              </div>
              <div class="space-stat-value">{{ statistics.faultSpaces }}</div>
            </div>

            <div class="space-stat-item">
              <div class="space-stat-label">
                <span class="status-dot status-maintenance"></span>
                维护车位
              </div>
              <div class="space-stat-value">{{ statistics.maintenanceSpaces }}</div>
            </div>

            <div class="space-stat-total">
              车位总数：<span>{{ statistics.totalSpaces }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 用户状态统计 -->
      <el-col :span="12">
        <el-card class="data-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>用户状态分布</span>
            </div>
          </template>

          <div class="user-stats">
            <div class="user-stat-item">
              <div class="user-stat-label">
                <span class="status-dot status-normal"></span>
                正常用户
              </div>
              <div class="user-stat-value">{{ statistics.normalUsers }}</div>
            </div>

            <div class="user-stat-item">
              <div class="user-stat-label">
                <span class="status-dot status-frozen"></span>
                冻结用户
              </div>
              <div class="user-stat-value">{{ statistics.frozenUsers }}</div>
            </div>

            <div class="user-stat-total">
              用户总数：<span>{{ statistics.totalUsers }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Grid, Money } from '@element-plus/icons-vue'
import { getDashboardStatistics } from '@/api/admin'

// 统计数据
const statistics = ref({
  todayParkingUsers: 0,
  currentOccupiedSpaces: 0,
  todayIncome: 0,
  availableSpaces: 0,
  occupiedSpaces: 0,
  faultSpaces: 0,
  maintenanceSpaces: 0,
  totalSpaces: 0,
  totalUsers: 0,
  normalUsers: 0,
  frozenUsers: 0
})

/**
 * 加载统计数据
 */
const loadStatistics = async () => {
  try {
    const data = await getDashboardStatistics()
    statistics.value = data
  } catch (error) {
    ElMessage.error('加载统计数据失败')
    console.error('加载统计数据失败:', error)
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.dashboard-page {
  width: 100%;
}

/* ==================== 统计卡片 ==================== */
.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 28px;
  border-radius: var(--radius-large);
  background: #fff;
  box-shadow: var(--shadow-medium);
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--gradient-primary);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-large);
}

/* 不同主题色的卡片 */
.stat-card-primary .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-success .stat-icon {
  background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
}

.stat-card-warning .stat-icon {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
}

/* 统计图标 */
.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #fff;
  box-shadow: var(--shadow-glow);
}

/* 统计内容 */
.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* ==================== 数据卡片 ==================== */
.data-card {
  border-radius: var(--radius-large);
  border: none;
  box-shadow: var(--shadow-medium);
  transition: all var(--transition-base);
}

.data-card:hover {
  box-shadow: var(--shadow-large);
}

.data-card :deep(.el-card__header) {
  border-bottom: 1px solid var(--border-color);
  padding: 20px;
  background: linear-gradient(90deg, #f8f9ff 0%, #fff 100%);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-header .el-icon {
  font-size: 20px;
  color: var(--primary-color);
}

/* ==================== 车位状态统计 ==================== */
.space-stats {
  padding: 10px 0;
}

.space-stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  margin-bottom: 12px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
  transition: all var(--transition-base);
}

.space-stat-item:hover {
  background: #f0f5ff;
  transform: translateX(4px);
}

.space-stat-label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  color: var(--text-primary);
}

.space-stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
}

.space-stat-total {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid var(--border-color);
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-secondary);
}

.space-stat-total span {
  font-size: 22px;
  color: var(--primary-color);
  margin-left: 8px;
}

/* 状态点 */
.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  display: inline-block;
}

.status-available {
  background: var(--success-color);
  box-shadow: 0 0 8px var(--success-color);
}

.status-occupied {
  background: var(--warning-color);
  box-shadow: 0 0 8px var(--warning-color);
}

.status-fault {
  background: var(--danger-color);
  box-shadow: 0 0 8px var(--danger-color);
}

.status-maintenance {
  background: var(--info-color);
  box-shadow: 0 0 8px var(--info-color);
}

.status-normal {
  background: var(--success-color);
  box-shadow: 0 0 8px var(--success-color);
}

.status-frozen {
  background: var(--danger-color);
  box-shadow: 0 0 8px var(--danger-color);
}

/* ==================== 用户状态统计 ==================== */
.user-stats {
  padding: 10px 0;
}

.user-stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-bottom: 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
  transition: all var(--transition-base);
}

.user-stat-item:hover {
  background: #f0f5ff;
  transform: translateX(4px);
}

.user-stat-label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  color: var(--text-primary);
}

.user-stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
}

.user-stat-total {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid var(--border-color);
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-secondary);
}

.user-stat-total span {
  font-size: 22px;
  color: var(--primary-color);
  margin-left: 8px;
}
</style>

