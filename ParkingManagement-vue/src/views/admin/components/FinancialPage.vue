<!--
  财务管理页面
  包含：充值卡管理、充值记录、消费记录、财务统计
-->
<template>
  <div class="financial-page">
    <el-card class="tab-card" shadow="hover">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 充值卡管理 -->
        <el-tab-pane label="充值卡管理" name="recharge-cards">
          <div class="tab-content">
            <!-- 操作栏 -->
            <div class="operation-bar">
              <el-form :inline="true" :model="cardSearchForm">
                <el-form-item label="卡号">
                  <el-input 
                    v-model="cardSearchForm.cardNo" 
                    placeholder="请输入卡号" 
                    clearable
                    style="width: 200px;"
                  />
                </el-form-item>

                <el-form-item label="状态">
                  <el-select 
                    v-model="cardSearchForm.status" 
                    placeholder="请选择状态" 
                    clearable
                    style="width: 150px;"
                  >
                    <el-option label="未使用" value="unused" />
                    <el-option label="已使用" value="used" />
                    <el-option label="已过期" value="expired" />
                  </el-select>
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" :icon="Search" @click="loadCardList">
                    搜索
                  </el-button>
                  <el-button type="success" :icon="Plus" @click="handleCreateCard">
                    创建充值卡
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 充值卡列表 -->
            <el-table 
              :data="cardList" 
              stripe 
              v-loading="cardLoading"
            >
              <el-table-column prop="cardNo" label="卡号" width="180" />
              <el-table-column prop="amount" label="金额（元）" width="120">
                <template #default="{ row }">
                  <span class="amount-text">{{ row.amount.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag 
                    :type="getCardStatusType(row.status)"
                    size="small"
                  >
                    {{ row.statusName }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="usedByUserName" label="使用者" width="120">
                <template #default="{ row }">
                  {{ row.usedByUserName || '未使用' }}
                </template>
              </el-table-column>
              <el-table-column prop="usedTime" label="使用时间" width="160">
                <template #default="{ row }">
                  {{ row.usedTime || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="expireTime" label="过期时间" width="160" />
              <el-table-column prop="createdByName" label="创建者" width="120" />
              <el-table-column label="操作" fixed="right" width="120">
                <template #default="{ row }">
                  <el-button 
                    v-if="row.status === 'unused'"
                    type="danger" 
                    size="small"
                    :icon="Delete"
                    @click="handleDeleteCard(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 手动充值 -->
        <el-tab-pane label="手动充值" name="manual-recharge">
          <div class="tab-content">
            <el-card class="manual-recharge-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Money /></el-icon>
                  <span>为用户充值</span>
                </div>
              </template>

              <el-form 
                :model="manualRechargeForm" 
                :rules="manualRechargeRules"
                ref="manualRechargeFormRef"
                label-width="120px"
                style="max-width: 600px;"
              >
                <el-form-item label="用户ID" prop="userId">
                  <el-input 
                    v-model="manualRechargeForm.userId" 
                    placeholder="请输入用户ID"
                  />
                </el-form-item>

                <el-form-item label="充值金额" prop="amount">
                  <el-input-number 
                    v-model="manualRechargeForm.amount" 
                    :min="0" 
                    :precision="2"
                    :step="10"
                    style="width: 100%;"
                  />
                </el-form-item>

                <el-form-item label="备注说明" prop="remark">
                  <el-input 
                    v-model="manualRechargeForm.remark" 
                    type="textarea"
                    :rows="3"
                    placeholder="请输入备注说明"
                  />
                </el-form-item>

                <el-form-item>
                  <el-button 
                    type="primary" 
                    @click="handleManualRecharge"
                    :loading="manualRechargeLoading"
                  >
                    确认充值
                  </el-button>
                  <el-button @click="resetManualRechargeForm">
                    重置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 充值记录 -->
        <el-tab-pane label="充值记录" name="recharge-records">
          <div class="tab-content">
            <!-- 搜索栏 -->
            <div class="operation-bar">
              <el-form :inline="true" :model="rechargeRecordSearchForm">
                <el-form-item label="用户ID">
                  <el-input 
                    v-model="rechargeRecordSearchForm.userId" 
                    placeholder="请输入用户ID" 
                    clearable
                    style="width: 180px;"
                  />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" :icon="Search" @click="loadRechargeRecordList">
                    搜索
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 充值记录列表 -->
            <el-table 
              :data="rechargeRecordList" 
              stripe 
              v-loading="rechargeRecordLoading"
            >
              <el-table-column prop="recordNo" label="记录编号" width="140" />
              <el-table-column prop="userId" label="用户ID" width="120" />
              <el-table-column prop="userName" label="用户姓名" width="110" />
              <el-table-column prop="cardNo" label="充值卡号" width="180" />
              <el-table-column prop="amount" label="充值金额（元）" width="130">
                <template #default="{ row }">
                  <span class="amount-text">{{ row.amount.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="balanceBefore" label="充值前余额" width="120">
                <template #default="{ row }">
                  {{ row.balanceBefore.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="balanceAfter" label="充值后余额" width="120">
                <template #default="{ row }">
                  {{ row.balanceAfter.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="rechargeTime" label="充值时间" width="160" />
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 消费记录 -->
        <el-tab-pane label="消费记录" name="consumption-records">
          <div class="tab-content">
            <!-- 搜索栏 -->
            <div class="operation-bar">
              <el-form :inline="true" :model="consumptionRecordSearchForm">
                <el-form-item label="用户ID">
                  <el-input 
                    v-model="consumptionRecordSearchForm.userId" 
                    placeholder="请输入用户ID" 
                    clearable
                    style="width: 180px;"
                  />
                </el-form-item>

                <el-form-item label="消费类型">
                  <el-select 
                    v-model="consumptionRecordSearchForm.consumptionType" 
                    placeholder="请选择类型" 
                    clearable
                    style="width: 150px;"
                  >
                    <el-option label="停车" value="parking" />
                    <el-option label="续费" value="renew" />
                    <el-option label="超时" value="overtime" />
                  </el-select>
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" :icon="Search" @click="loadConsumptionRecordList">
                    搜索
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 消费记录列表 -->
            <el-table 
              :data="consumptionRecordList" 
              stripe 
              v-loading="consumptionRecordLoading"
            >
              <el-table-column prop="recordNo" label="记录编号" width="140" />
              <el-table-column prop="userId" label="用户ID" width="120" />
              <el-table-column prop="userName" label="用户姓名" width="110" />
              <el-table-column prop="consumptionTypeName" label="消费类型" width="100" />
              <el-table-column prop="amount" label="消费金额（元）" width="130">
                <template #default="{ row }">
                  <span class="consumption-text">{{ row.amount.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="balanceBefore" label="消费前余额" width="120">
                <template #default="{ row }">
                  {{ row.balanceBefore.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="balanceAfter" label="消费后余额" width="120">
                <template #default="{ row }">
                  {{ row.balanceAfter.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="150" />
              <el-table-column prop="consumptionTime" label="消费时间" width="160" />
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, 
  Plus,
  Delete,
  Money
} from '@element-plus/icons-vue'
import { 
  getRechargeCardList,
  createRechargeCard,
  deleteRechargeCard,
  manualRecharge,
  getRechargeRecordList,
  getConsumptionRecordList
} from '@/api/admin'

// 当前激活的标签页
const activeTab = ref('recharge-cards')

// ==================== 充值卡管理 ====================
const cardSearchForm = reactive({
  cardNo: '',
  status: ''
})
const cardList = ref([])
const cardLoading = ref(false)

/**
 * 获取充值卡状态类型
 */
const getCardStatusType = (status) => {
  const typeMap = {
    unused: 'success',
    used: 'info',
    expired: 'danger'
  }
  return typeMap[status] || 'info'
}

/**
 * 加载充值卡列表
 */
const loadCardList = async () => {
  cardLoading.value = true
  try {
    const data = await getRechargeCardList(cardSearchForm)
    cardList.value = data
  } catch (error) {
    ElMessage.error('加载充值卡列表失败')
    console.error('加载充值卡列表失败:', error)
  } finally {
    cardLoading.value = false
  }
}

/**
 * 创建充值卡
 */
const handleCreateCard = () => {
  ElMessageBox.prompt('请输入充值卡面值（元）', '创建充值卡', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^\d+(\.\d{1,2})?$/,
    inputErrorMessage: '请输入有效的金额'
  }).then(async ({ value }) => {
    try {
      // 设置过期时间为一年后
      const expireTime = new Date()
      expireTime.setFullYear(expireTime.getFullYear() + 1)
      const expireTimeStr = expireTime.toISOString().slice(0, 19)
      
      const cardNo = await createRechargeCard({
        amount: parseFloat(value),
        expireTime: expireTimeStr
      })
      ElMessage.success(`充值卡创建成功，卡号：${cardNo}`)
      loadCardList()
    } catch (error) {
      ElMessage.error('创建充值卡失败')
      console.error('创建充值卡失败:', error)
    }
  }).catch(() => {
    // 用户取消
  })
}

/**
 * 删除充值卡
 */
const handleDeleteCard = (row) => {
  ElMessageBox.confirm(
    `确定要删除充值卡 ${row.cardNo} 吗？`,
    '删除充值卡',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteRechargeCard(row.cardNo)
      ElMessage.success('删除充值卡成功')
      loadCardList()
    } catch (error) {
      ElMessage.error('删除充值卡失败')
      console.error('删除充值卡失败:', error)
    }
  }).catch(() => {
    // 用户取消
  })
}

// ==================== 手动充值 ====================
const manualRechargeFormRef = ref(null)
const manualRechargeLoading = ref(false)
const manualRechargeForm = reactive({
  userId: '',
  amount: 0,
  remark: ''
})

const manualRechargeRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' }
  ]
}

/**
 * 手动充值
 */
const handleManualRecharge = async () => {
  if (!manualRechargeFormRef.value) return
  
  await manualRechargeFormRef.value.validate(async (valid) => {
    if (valid) {
      manualRechargeLoading.value = true
      try {
        await manualRecharge(manualRechargeForm)
        ElMessage.success('手动充值成功')
        resetManualRechargeForm()
      } catch (error) {
        ElMessage.error('手动充值失败')
        console.error('手动充值失败:', error)
      } finally {
        manualRechargeLoading.value = false
      }
    }
  })
}

/**
 * 重置手动充值表单
 */
const resetManualRechargeForm = () => {
  if (manualRechargeFormRef.value) {
    manualRechargeFormRef.value.resetFields()
  }
}

// ==================== 充值记录 ====================
const rechargeRecordSearchForm = reactive({
  userId: ''
})
const rechargeRecordList = ref([])
const rechargeRecordLoading = ref(false)

/**
 * 加载充值记录列表
 */
const loadRechargeRecordList = async () => {
  rechargeRecordLoading.value = true
  try {
    const data = await getRechargeRecordList(rechargeRecordSearchForm)
    rechargeRecordList.value = data
  } catch (error) {
    ElMessage.error('加载充值记录失败')
    console.error('加载充值记录失败:', error)
  } finally {
    rechargeRecordLoading.value = false
  }
}

// ==================== 消费记录 ====================
const consumptionRecordSearchForm = reactive({
  userId: '',
  consumptionType: ''
})
const consumptionRecordList = ref([])
const consumptionRecordLoading = ref(false)

/**
 * 加载消费记录列表
 */
const loadConsumptionRecordList = async () => {
  consumptionRecordLoading.value = true
  try {
    const data = await getConsumptionRecordList(consumptionRecordSearchForm)
    consumptionRecordList.value = data
  } catch (error) {
    ElMessage.error('加载消费记录失败')
    console.error('加载消费记录失败:', error)
  } finally {
    consumptionRecordLoading.value = false
  }
}

// 组件挂载时加载充值卡列表
onMounted(() => {
  loadCardList()
})
</script>

<style scoped>
.financial-page {
  width: 100%;
}

/* 标签卡片 */
.tab-card {
  border-radius: var(--radius-large);
  border: none;
}

.tab-card :deep(.el-tabs__content) {
  padding: 0;
}

.tab-content {
  padding: 20px;
}

/* 操作栏 */
.operation-bar {
  margin-bottom: 20px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
}

.operation-bar .el-form {
  margin: 0;
}

/* 手动充值卡片 */
.manual-recharge-card {
  max-width: 700px;
  margin: 0 auto;
  border: 1px solid var(--border-color);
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

/* 金额文本 */
.amount-text {
  color: var(--success-color);
  font-weight: 600;
}

.consumption-text {
  color: var(--danger-color);
  font-weight: 600;
}

/* 表格样式优化 */
:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background: linear-gradient(90deg, #f8f9ff 0%, #fff 100%);
  color: var(--text-primary);
  font-weight: 600;
}

:deep(.el-table__row:hover) {
  background-color: #f0f5ff !important;
}
</style>

