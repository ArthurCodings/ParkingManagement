<!--
  车位查看页面
  支持车位列表展示、筛选、详情查看
-->
<template>
  <div class="spaces-page">
    <!-- 筛选区域 -->
    <el-card class="tech-card filter-card">
      <div class="filter-header">
        <h3><el-icon><Filter /></el-icon> 车位筛选</h3>
        <el-button type="primary" size="small" @click="resetFilters">
          <el-icon><RefreshRight /></el-icon>
          重置筛选
        </el-button>
      </div>
      
      <el-form :model="filters" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="所属区域">
              <el-select v-model="filters.area" placeholder="请选择区域" clearable>
                <el-option label="A区" value="A区" />
                <el-option label="B区" value="B区" />
                <el-option label="地下车库" value="地下车库" />
                <el-option label="VIP区" value="VIP区" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="6">
            <el-form-item label="车位状态">
              <el-select v-model="filters.status" placeholder="请选择状态" clearable>
                <el-option label="空闲" value="available" />
                <el-option label="占用" value="occupied" />
                <el-option label="故障" value="fault" />
                <el-option label="维护中" value="maintenance" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="6">
            <el-form-item label="车位类型">
              <el-select v-model="filters.spaceType" placeholder="请选择类型" clearable>
                <el-option label="标准车位" value="standard" />
                <el-option label="大型车位" value="large" />
                <el-option label="残疾人车位" value="disabled" />
                <el-option label="VIP车位" value="vip" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="6">
            <el-form-item label="价格范围">
              <div class="price-range">
                <el-input-number 
                  v-model="filters.minPrice" 
                  :min="0" 
                  :max="100"
                  :precision="2"
                  placeholder="最低价"
                  size="small"
                  style="width: 100%"
                />
                <span class="range-divider">-</span>
                <el-input-number 
                  v-model="filters.maxPrice" 
                  :min="0" 
                  :max="100"
                  :precision="2"
                  placeholder="最高价"
                  size="small"
                  style="width: 100%"
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row>
          <el-col :span="24" style="text-align: center;">
            <el-button type="primary" @click="handleSearch" :loading="loading">
              <el-icon><Search /></el-icon>
              查询车位
            </el-button>
            <el-button @click="loadAvailableSpaces" :loading="loading">
              <el-icon><Position /></el-icon>
              仅显示空闲
            </el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 车位列表 -->
    <div class="spaces-list">
      <div class="list-header">
        <h3>
          <el-icon><LocationInformation /></el-icon>
          车位列表
          <el-tag type="info" size="small">共 {{ spacesList.length }} 个车位</el-tag>
        </h3>
      </div>

      <!-- 车位卡片网格 -->
      <div v-if="spacesList.length > 0" class="spaces-grid">
        <el-card 
          v-for="space in spacesList" 
          :key="space.spaceNo"
          class="tech-card space-card"
          :class="getSpaceCardClass(space.status)"
        >
          <!-- 车位状态标签 -->
          <div class="space-status-tag">
            <el-tag :type="getStatusType(space.status)" size="small">
              {{ space.statusName }}
            </el-tag>
          </div>

          <!-- 车位信息 -->
          <div class="space-info">
            <div class="space-no">{{ space.spaceNo }}</div>
            <div class="space-name">{{ space.spaceName }}</div>
            
            <div class="space-details">
              <div class="detail-item">
                <el-icon color="#2196F3"><Location /></el-icon>
                <span>{{ space.area }}</span>
              </div>
              <div class="detail-item">
                <el-icon color="#4caf50"><DataBoard /></el-icon>
                <span>{{ space.spaceTypeName }}</span>
              </div>
              <div class="detail-item">
                <el-icon color="#ff9800"><Money /></el-icon>
                <span>¥{{ space.pricePerHour }}/小时</span>
              </div>
            </div>

            <div v-if="space.description" class="space-desc">
              {{ space.description }}
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="space-actions">
            <el-button 
              type="primary" 
              size="small" 
              @click="viewSpaceDetail(space.spaceNo)"
            >
              查看详情
            </el-button>
            <el-button 
              v-if="space.status === 'available'"
              type="success" 
              size="small"
              @click="startParkingWithSpace(space)"
            >
              立即停车
            </el-button>
          </div>
        </el-card>
      </div>

      <!-- 空状态 -->
      <el-empty v-else description="暂无车位数据" />
    </div>

    <!-- 车位详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      title="车位详情" 
      width="500px"
    >
      <div v-if="currentSpace" class="space-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="车位编号">
            {{ currentSpace.spaceNo }}
          </el-descriptions-item>
          <el-descriptions-item label="车位名称">
            {{ currentSpace.spaceName }}
          </el-descriptions-item>
          <el-descriptions-item label="所属区域">
            {{ currentSpace.area }}
          </el-descriptions-item>
          <el-descriptions-item label="车位类型">
            {{ currentSpace.spaceTypeName }}
          </el-descriptions-item>
          <el-descriptions-item label="每小时价格">
            <span class="price-highlight">¥{{ currentSpace.pricePerHour }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentSpace.status)">
              {{ currentSpace.statusName }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="车位描述">
            {{ currentSpace.description || '暂无描述' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button 
          v-if="currentSpace && currentSpace.status === 'available'"
          type="primary" 
          @click="startParkingWithSpace(currentSpace)"
        >
          立即停车
        </el-button>
      </template>
    </el-dialog>

    <!-- 停车对话框 -->
    <el-dialog 
      v-model="parkingDialogVisible" 
      title="开始停车" 
      width="500px"
    >
      <div v-if="selectedSpace" class="parking-form">
        <el-alert 
          title="停车提示" 
          type="info" 
          :closable="false"
          style="margin-bottom: 20px;"
        >
          选择停车时长后，系统将自动计算费用并从您的账户余额中扣除
        </el-alert>

        <el-form :model="parkingForm" label-width="100px">
          <el-form-item label="选择车位">
            <el-input :value="`${selectedSpace.spaceName} (${selectedSpace.spaceNo})`" disabled />
          </el-form-item>
          
          <el-form-item label="单价">
            <el-input :value="`¥${selectedSpace.pricePerHour}/小时`" disabled />
          </el-form-item>
          
          <el-form-item label="停车时长">
            <el-input-number 
              v-model="parkingForm.plannedHours" 
              :min="1" 
              :max="24"
              @change="calculateFee"
            />
            <span style="margin-left: 10px;">小时</span>
          </el-form-item>
          
          <el-form-item label="预计费用">
            <div class="fee-display">
              <span class="fee-amount">¥{{ calculatedFee.toFixed(2) }}</span>
            </div>
          </el-form-item>
          
          <el-form-item label="账户余额">
            <div class="balance-display">
              <span :class="balanceEnough ? 'balance-enough' : 'balance-not-enough'">
                ¥{{ userBalance.toFixed(2) }}
              </span>
              <span v-if="!balanceEnough" class="insufficient-tip">
                （余额不足，请先充值）
              </span>
            </div>
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="parkingDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="confirmParking"
          :disabled="!balanceEnough"
          :loading="parkingLoading"
        >
          确认停车
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getParkingSpaces, getAvailableSpaces, getSpaceDetail, startParking } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 加载状态
const loading = ref(false)
const parkingLoading = ref(false)

// 筛选条件
const filters = reactive({
  area: '',
  status: '',
  spaceType: '',
  minPrice: null,
  maxPrice: null
})

// 车位列表
const spacesList = ref([])

// 车位详情对话框
const detailDialogVisible = ref(false)
const currentSpace = ref(null)

// 停车对话框
const parkingDialogVisible = ref(false)
const selectedSpace = ref(null)
const parkingForm = reactive({
  spaceNo: '',
  plannedHours: 2
})

// 计算费用
const calculatedFee = ref(0)

// 用户余额
const userBalance = computed(() => userStore.balance)

// 余额是否充足
const balanceEnough = computed(() => userBalance.value >= calculatedFee.value)

/**
 * 加载车位列表
 */
const loadSpacesList = async () => {
  loading.value = true
  try {
    // 构建查询参数，过滤掉空值
    const params = {}
    if (filters.area) params.area = filters.area
    if (filters.status) params.status = filters.status
    if (filters.spaceType) params.spaceType = filters.spaceType
    if (filters.minPrice !== null && filters.minPrice !== '') params.minPrice = filters.minPrice
    if (filters.maxPrice !== null && filters.maxPrice !== '') params.maxPrice = filters.maxPrice
    
    const data = await getParkingSpaces(params)
    spacesList.value = data
  } catch (error) {
    console.error('加载车位列表失败:', error)
    ElMessage.error('加载车位列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 加载空闲车位
 */
const loadAvailableSpaces = async () => {
  loading.value = true
  try {
    const data = await getAvailableSpaces()
    spacesList.value = data
    ElMessage.success('已筛选出所有空闲车位')
  } catch (error) {
    console.error('加载空闲车位失败:', error)
    ElMessage.error('加载空闲车位失败')
  } finally {
    loading.value = false
  }
}

/**
 * 查询按钮点击
 */
const handleSearch = () => {
  loadSpacesList()
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  filters.area = ''
  filters.status = ''
  filters.spaceType = ''
  filters.minPrice = null
  filters.maxPrice = null
  loadSpacesList()
}

/**
 * 查看车位详情
 */
const viewSpaceDetail = async (spaceNo) => {
  try {
    const data = await getSpaceDetail(spaceNo)
    currentSpace.value = data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取车位详情失败:', error)
    ElMessage.error('获取车位详情失败')
  }
}

/**
 * 开始停车（选择车位）
 */
const startParkingWithSpace = (space) => {
  selectedSpace.value = space
  parkingForm.spaceNo = space.spaceNo
  parkingForm.plannedHours = 2
  calculateFee()
  parkingDialogVisible.value = true
}

/**
 * 计算费用
 */
const calculateFee = () => {
  if (selectedSpace.value && parkingForm.plannedHours > 0) {
    calculatedFee.value = selectedSpace.value.pricePerHour * parkingForm.plannedHours
  } else {
    calculatedFee.value = 0
  }
}

/**
 * 确认停车
 */
const confirmParking = async () => {
  if (!balanceEnough.value) {
    ElMessage.warning('账户余额不足，请先充值')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认在车位 ${selectedSpace.value.spaceName} 停车 ${parkingForm.plannedHours} 小时，需支付 ¥${calculatedFee.value.toFixed(2)}？`,
      '确认停车',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    parkingLoading.value = true
    const result = await startParking({
      spaceNo: parkingForm.spaceNo,
      plannedHours: parkingForm.plannedHours
    })

    ElMessage.success('停车成功！')
    
    // 更新用户余额
    userStore.balance = result.remainingBalance
    
    // 关闭对话框
    parkingDialogVisible.value = false
    
    // 刷新车位列表
    loadSpacesList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('停车失败:', error)
    }
  } finally {
    parkingLoading.value = false
  }
}

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const typeMap = {
    available: 'success',
    occupied: 'warning',
    fault: 'danger',
    maintenance: 'info'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取车位卡片样式类
 */
const getSpaceCardClass = (status) => {
  return `space-card-${status}`
}

// 组件挂载时加载数据
onMounted(() => {
  loadSpacesList()
})
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.spaces-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* ==================== 筛选卡片 ==================== */
.filter-card {
  margin-bottom: 24px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
}

.price-range {
  display: flex;
  align-items: center;
  gap: 10px;
}

.range-divider {
  color: var(--text-secondary);
}

/* ==================== 车位列表 ==================== */
.spaces-list {
  background: #fff;
  border-radius: var(--radius-large);
  padding: 24px;
  box-shadow: var(--shadow-small);
}

.list-header {
  margin-bottom: 20px;
}

.list-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
}

/* 车位网格 */
.spaces-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

/* 车位卡片 */
.space-card {
  position: relative;
  transition: all 0.3s;
}

.space-card:hover {
  transform: translateY(-4px);
}

/* 不同状态的卡片样式 */
.space-card-available {
  border-left: 4px solid var(--success-color);
}

.space-card-occupied {
  border-left: 4px solid var(--warning-color);
}

.space-card-fault {
  border-left: 4px solid var(--danger-color);
  opacity: 0.7;
}

.space-card-maintenance {
  border-left: 4px solid var(--info-color);
  opacity: 0.7;
}

/* 车位状态标签 */
.space-status-tag {
  position: absolute;
  top: 15px;
  right: 15px;
}

/* 车位信息 */
.space-info {
  padding: 10px 0;
}

.space-no {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
  margin-bottom: 5px;
}

.space-name {
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: 15px;
}

.space-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
}

.space-desc {
  font-size: 13px;
  color: var(--text-light);
  padding: 10px;
  background: var(--bg-secondary);
  border-radius: var(--radius-small);
  margin-top: 10px;
}

/* 操作按钮 */
.space-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.space-actions .el-button {
  flex: 1;
}

/* ==================== 对话框内容 ==================== */
.space-detail {
  padding: 10px 0;
}

.price-highlight {
  font-size: 20px;
  font-weight: bold;
  color: var(--success-color);
}

/* 停车表单 */
.parking-form {
  padding: 10px 0;
}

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
  .spaces-grid {
    grid-template-columns: 1fr;
  }

  .price-range {
    flex-direction: column;
    gap: 5px;
  }
}
</style>

