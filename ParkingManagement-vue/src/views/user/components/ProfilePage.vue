<!--
  个人中心页面
  用户信息管理、密码修改、历史记录查看
-->
<template>
  <div class="profile-page">
    <!-- Tab标签页 -->
    <el-tabs v-model="activeTab" class="profile-tabs">
      <!-- 个人信息 -->
      <el-tab-pane label="个人信息" name="info">
        <el-card class="tech-card">
          <div class="card-header">
            <h3><el-icon><User /></el-icon> 个人信息</h3>
            <el-button 
              v-if="!editMode" 
              type="primary" 
              @click="enableEdit"
            >
              <el-icon><Edit /></el-icon>
              编辑信息
            </el-button>
          </div>

          <el-form 
            ref="profileFormRef"
            :model="profileForm" 
            :rules="profileRules"
            label-width="120px"
            :disabled="!editMode"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户ID">
                  <el-input v-model="profileData.userId" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号">
                  <el-input v-model="profileData.phone" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="身份证号">
                  <el-input v-model="profileData.idCard" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="性别">
                  <el-input v-model="profileData.gender" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="年龄">
                  <el-input v-model="profileData.age" disabled>
                    <template #suffix>岁</template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱（可选）" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="车牌号" prop="licensePlate">
                  <el-input v-model="profileForm.licensePlate" placeholder="请输入车牌号" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="账户余额">
                  <el-input v-model="balanceDisplay" disabled>
                    <template #prefix>¥</template>
                  </el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="账户状态">
                  <el-tag :type="profileData.status === 'normal' ? 'success' : 'danger'">
                    {{ profileData.status === 'normal' ? '正常' : '冻结' }}
                  </el-tag>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item v-if="editMode">
              <el-button type="primary" @click="saveProfile" :loading="saveLoading">
                保存修改
              </el-button>
              <el-button @click="cancelEdit">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <el-card class="tech-card">
          <div class="card-header">
            <h3><el-icon><Lock /></el-icon> 修改密码</h3>
          </div>

          <el-form 
            ref="passwordFormRef"
            :model="passwordForm" 
            :rules="passwordRules"
            label-width="120px"
            style="max-width: 600px;"
          >
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input 
                v-model="passwordForm.oldPassword" 
                type="password" 
                placeholder="请输入旧密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input 
                v-model="passwordForm.newPassword" 
                type="password" 
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input 
                v-model="passwordForm.confirmPassword" 
                type="password" 
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="passwordLoading">
                确认修改
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 停车记录 -->
      <el-tab-pane label="停车记录" name="parking">
        <el-card class="tech-card">
          <div class="card-header">
            <h3><el-icon><DocumentCopy /></el-icon> 停车记录</h3>
            <el-button @click="loadParkingRecords" :loading="recordsLoading">
              <el-icon><RefreshRight /></el-icon>
              刷新
            </el-button>
          </div>


          <el-table 
            :data="parkingRecords" 
            stripe
            style="width: 100%"
            v-loading="recordsLoading"
          >
            <el-table-column prop="recordNo" label="记录编号" width="180" />
            <el-table-column prop="spaceNo" label="车位编号" width="120" />
            <el-table-column prop="licensePlate" label="车牌号" width="120" />
            <el-table-column label="开始时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column label="结束时间" width="180">
              <template #default="{ row }">
                {{ row.endTime ? formatDateTime(row.endTime) : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="plannedHours" label="计划时长" width="100">
              <template #default="{ row }">
                {{ row.plannedHours }}小时
              </template>
            </el-table-column>
            <el-table-column label="实际时长" width="100">
              <template #default="{ row }">
                <span v-if="row.actualHours === null || row.actualHours === undefined || row.actualHours === ''">-</span>
                <span v-else-if="Number(row.actualHours) <= Number(row.plannedHours)">included</span>
                <span v-else>{{ row.actualHours }}小时</span>
              </template>
            </el-table-column>
            <el-table-column label="费用" width="120">
              <template #default="{ row }">
                <span class="price-text">
                  ¥{{ row.actualFee ? row.actualFee.toFixed(2) : row.plannedFee.toFixed(2) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-if="parkingRecords.length === 0 && !recordsLoading" description="暂无停车记录" />
        </el-card>
      </el-tab-pane>

      <!-- 充值记录 -->
      <el-tab-pane label="充值记录" name="recharge">
        <el-card class="tech-card">
          <div class="card-header">
            <h3><el-icon><Wallet /></el-icon> 充值记录</h3>
            <el-button @click="loadRechargeRecords" :loading="rechargeLoading">
              <el-icon><RefreshRight /></el-icon>
              刷新
            </el-button>
          </div>

          <el-table 
            :data="rechargeRecords" 
            stripe
            style="width: 100%"
            v-loading="rechargeLoading"
          >
            <el-table-column prop="recordNo" label="记录编号" width="180" />
            <el-table-column prop="cardNo" label="充值卡号" width="180" />
            <el-table-column label="充值金额" width="120">
              <template #default="{ row }">
                <span class="amount-text">+¥{{ row.amount.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="充值前余额" width="120">
              <template #default="{ row }">
                ¥{{ row.balanceBefore.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="充值后余额" width="120">
              <template #default="{ row }">
                ¥{{ row.balanceAfter.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="充值时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.rechargeTime) }}
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-if="rechargeRecords.length === 0 && !rechargeLoading" description="暂无充值记录" />
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  getUserProfile, 
  updateUserProfile, 
  updatePassword,
  getParkingRecords,
  getRechargeRecords
} from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 当前Tab
const activeTab = ref('info')

// ==================== 个人信息 ====================
const editMode = ref(false)
const saveLoading = ref(false)
const profileFormRef = ref(null)

// 个人信息数据
const profileData = ref({
  userId: '',
  phone: '',
  realName: '',
  idCard: '',
  gender: '',
  age: 0,
  email: '',
  licensePlate: '',
  balance: 0,
  role: '',
  status: ''
})

// 编辑表单
const profileForm = reactive({
  realName: '',
  email: '',
  licensePlate: ''
})

// 余额显示
const balanceDisplay = computed(() => {
  return profileData.value.balance.toFixed(2)
})

// 表单验证规则
const profileRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  licensePlate: [
    { required: true, message: '请输入车牌号', trigger: 'blur' },
    { pattern: /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$/, message: '请输入正确的车牌号', trigger: 'blur' }
  ]
}

/**
 * 加载个人信息
 */
const loadProfile = async () => {
  try {
    const data = await getUserProfile()
    profileData.value = data
    
    // 初始化编辑表单
    profileForm.realName = data.realName
    profileForm.email = data.email || ''
    profileForm.licensePlate = data.licensePlate
  } catch (error) {
    console.error('加载个人信息失败:', error)
    ElMessage.error('加载个人信息失败')
  }
}

/**
 * 启用编辑模式
 */
const enableEdit = () => {
  editMode.value = true
}

/**
 * 取消编辑
 */
const cancelEdit = () => {
  editMode.value = false
  // 恢复原数据
  profileForm.realName = profileData.value.realName
  profileForm.email = profileData.value.email || ''
  profileForm.licensePlate = profileData.value.licensePlate
}

/**
 * 保存个人信息
 */
const saveProfile = async () => {
  try {
    await profileFormRef.value.validate()
    
    saveLoading.value = true
    await updateUserProfile({
      realName: profileForm.realName,
      email: profileForm.email || null,
      licensePlate: profileForm.licensePlate
    })

    ElMessage.success('保存成功')
    editMode.value = false
    
    // 刷新数据
    await loadProfile()
    
    // 更新store中的用户信息
    userStore.realName = profileForm.realName
    userStore.licensePlate = profileForm.licensePlate
  } catch (error) {
    if (error !== false) {
      console.error('保存失败:', error)
    }
  } finally {
    saveLoading.value = false
  }
}

// ==================== 修改密码 ====================
const passwordLoading = ref(false)
const passwordFormRef = ref(null)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

/**
 * 修改密码
 */
const changePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    
    passwordLoading.value = true
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    })

    ElMessage.success('密码修改成功')
    resetPasswordForm()
  } catch (error) {
    if (error !== false) {
      console.error('修改密码失败:', error)
    }
  } finally {
    passwordLoading.value = false
  }
}

/**
 * 重置密码表单
 */
const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

// ==================== 停车记录 ====================
const recordsLoading = ref(false)
const parkingRecords = ref([])

/**
 * 加载停车记录
 */
const loadParkingRecords = async () => {
  recordsLoading.value = true
  try {
    const data = await getParkingRecords()
    console.log('API返回的原始数据:', data)
    console.log('当前用户ID:', userStore.userId)
    console.log('用户store信息:', {
      userId: userStore.userId,
      realName: userStore.realName,
      phone: userStore.phone
    })
    
    // 过滤出当前用户的停车记录
    const currentUserId = userStore.userId
    console.log('当前用户ID类型:', typeof currentUserId, currentUserId)
    console.log('记录中的用户ID类型:', data[0]?.userId, typeof data[0]?.userId)
    
    // 确保类型匹配（都转为字符串比较）
    const userRecords = (data || []).filter(record => 
      String(record.userId) === String(currentUserId)
    )
    console.log('过滤后的用户记录:', userRecords)
    parkingRecords.value = userRecords
  } catch (error) {
    console.error('加载停车记录失败:', error)
    ElMessage.error('加载停车记录失败')
    parkingRecords.value = []
  } finally {
    recordsLoading.value = false
  }
}

// ==================== 充值记录 ====================
const rechargeLoading = ref(false)
const rechargeRecords = ref([])


/**
 * 加载充值记录
 */
const loadRechargeRecords = async () => {
  rechargeLoading.value = true
  try {
    const data = await getRechargeRecords()
    // 过滤出当前用户的充值记录
    const currentUserId = userStore.userId
    const userRecords = (data || []).filter(record => 
      String(record.userId) === String(currentUserId)
    )
    rechargeRecords.value = userRecords
  } catch (error) {
    console.error('加载充值记录失败:', error)
    ElMessage.error('加载充值记录失败')
    rechargeRecords.value = []
  } finally {
    rechargeLoading.value = false
  }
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

// 组件挂载时加载数据
onMounted(() => {
  loadProfile()
  loadParkingRecords()
  loadRechargeRecords()
})
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.profile-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* Tab样式 */
.profile-tabs {
  background: #fff;
  border-radius: var(--radius-large);
  padding: 20px;
  box-shadow: var(--shadow-small);
}

/* ==================== 卡片头部 ==================== */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 15px;
  border-bottom: 2px solid var(--border-light);
}

.header-actions {
  display: flex;
  gap: 10px;
}

.card-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
  font-size: 18px;
}

/* ==================== 表格样式 ==================== */
.price-text {
  color: var(--success-color);
  font-weight: bold;
}

.amount-text {
  color: var(--primary-color);
  font-weight: bold;
  font-size: 16px;
}

/* ==================== 调试信息 ==================== */
.debug-info {
  margin-bottom: 20px;
}

.debug-info p {
  margin: 5px 0;
  font-size: 14px;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 768px) {
  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>

