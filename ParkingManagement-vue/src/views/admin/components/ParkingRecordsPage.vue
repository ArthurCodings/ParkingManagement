<!--
  停车记录管理页面
  支持查询停车记录、查看详情、强制离场
-->
<template>
  <div class="parking-records-page">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input 
            v-model="searchForm.userId" 
            placeholder="请输入用户ID" 
            clearable
            style="width: 160px;"
          />
        </el-form-item>

        <el-form-item label="车位编号">
          <el-input 
            v-model="searchForm.spaceNo" 
            placeholder="请输入车位编号" 
            clearable
            style="width: 140px;"
          />
        </el-form-item>

        <el-form-item label="车牌号">
          <el-input 
            v-model="searchForm.licensePlate" 
            placeholder="请输入车牌号" 
            clearable
            style="width: 140px;"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select 
            v-model="searchForm.status" 
            placeholder="请选择状态" 
            clearable
            style="width: 130px;"
          >
            <el-option label="停车中" value="parking" />
            <el-option label="已完成" value="completed" />
            <el-option label="超时" value="overtime" />
            <el-option label="强制离场" value="forced_leave" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
          <el-button :icon="Refresh" @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 快速筛选按钮 -->
      <div class="quick-filter">
        <el-button 
          type="success" 
          :icon="Timer"
          @click="handleShowCurrentParking"
        >
          查看当前停车
        </el-button>
      </div>
    </el-card>

    <!-- 停车记录列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="recordList" 
        stripe 
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="recordNo" label="记录编号" width="140" />
        <el-table-column prop="userId" label="用户ID" width="110" />
        <el-table-column prop="userName" label="用户姓名" width="100" />
        <el-table-column prop="licensePlate" label="车牌号" width="100" />
        <el-table-column prop="spaceNo" label="车位编号" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">
            {{ row.endTime || '停车中' }}
          </template>
        </el-table-column>
        <el-table-column prop="plannedHours" label="计划时长(h)" width="110" />
        <el-table-column prop="plannedFee" label="计划费用(元)" width="120">
          <template #default="{ row }">
            <span class="fee-text">{{ row.plannedFee.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusType(row.status)"
              size="small"
            >
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              :icon="View"
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-if="row.status === 'parking'"
              type="danger" 
              size="small"
              :icon="CloseBold"
              @click="handleForceLeave(row)"
            >
              强制离场
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 停车记录详情对话框 -->
    <el-dialog 
      v-model="viewDialogVisible" 
      title="停车记录详情" 
      width="650px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="记录编号" :span="2">
          {{ currentRecord.recordNo }}
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">
          {{ currentRecord.userId }}
        </el-descriptions-item>
        <el-descriptions-item label="用户姓名">
          {{ currentRecord.userName }}
        </el-descriptions-item>
        <el-descriptions-item label="车牌号">
          {{ currentRecord.licensePlate }}
        </el-descriptions-item>
        <el-descriptions-item label="车位编号">
          {{ currentRecord.spaceNo }}
        </el-descriptions-item>
        <el-descriptions-item label="车位名称" :span="2">
          {{ currentRecord.spaceName }}
        </el-descriptions-item>
        <el-descriptions-item label="开始时间" :span="2">
          {{ currentRecord.startTime }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间" :span="2">
          {{ currentRecord.endTime || '停车中' }}
        </el-descriptions-item>
        <el-descriptions-item label="计划停车时长">
          {{ currentRecord.plannedHours }} 小时
        </el-descriptions-item>
        <el-descriptions-item label="实际停车时长">
          {{ currentRecord.actualHours || '停车中' }} 
          {{ currentRecord.actualHours ? '小时' : '' }}
        </el-descriptions-item>
        <el-descriptions-item label="计划费用">
          <span class="fee-highlight">
            ¥{{ currentRecord.plannedFee?.toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="实际费用">
          <span class="fee-highlight">
            {{ currentRecord.actualFee ? `¥${currentRecord.actualFee.toFixed(2)}` : '待结算' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="超时费用">
          <span class="overtime-fee">
            ¥{{ currentRecord.overtimeFee?.toFixed(2) || '0.00' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRecord.status)">
            {{ currentRecord.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentRecord.remark || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ currentRecord.createTime }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button 
          v-if="currentRecord.status === 'parking'"
          type="danger"
          :icon="CloseBold"
          @click="handleForceLeave(currentRecord)"
        >
          强制离场
        </el-button>
      </template>
    </el-dialog>

    <!-- 强制离场对话框 -->
    <el-dialog 
      v-model="forceLeaveDialogVisible" 
      title="强制离场" 
      width="500px"
    >
      <el-alert
        title="注意"
        type="warning"
        description="强制离场将立即结束该停车记录，并根据实际停车时长计费。请确认是否继续？"
        :closable="false"
        style="margin-bottom: 20px;"
      />

      <el-form 
        :model="forceLeaveForm" 
        ref="forceLeaveFormRef"
        label-width="100px"
      >
        <el-form-item label="记录编号">
          <el-input v-model="forceLeaveForm.recordNo" disabled />
        </el-form-item>

        <el-form-item label="备注说明">
          <el-input 
            v-model="forceLeaveForm.remark" 
            type="textarea"
            :rows="3"
            placeholder="请输入强制离场原因（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="forceLeaveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleForceLeaveSubmit">
          确认强制离场
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, 
  Refresh, 
  Timer,
  View, 
  CloseBold
} from '@element-plus/icons-vue'
import { 
  getParkingRecordList,
  getCurrentParkingRecords,
  getParkingRecordDetail,
  forceLeave
} from '@/api/admin'

// 搜索表单
const searchForm = reactive({
  userId: '',
  spaceNo: '',
  licensePlate: '',
  status: ''
})

// 停车记录列表
const recordList = ref([])
const loading = ref(false)

// 当前操作的记录
const currentRecord = ref({})

// 查看详情对话框
const viewDialogVisible = ref(false)

// 强制离场对话框
const forceLeaveDialogVisible = ref(false)
const forceLeaveFormRef = ref(null)
const forceLeaveForm = reactive({
  recordNo: '',
  remark: ''
})

/**
 * 获取状态对应的标签类型
 */
const getStatusType = (status) => {
  const typeMap = {
    parking: 'success',
    completed: 'info',
    overtime: 'warning',
    forced_leave: 'danger'
  }
  return typeMap[status] || 'info'
}

/**
 * 加载停车记录列表
 */
const loadRecordList = async () => {
  loading.value = true
  try {
    const data = await getParkingRecordList(searchForm)
    recordList.value = data
  } catch (error) {
    ElMessage.error('加载停车记录失败')
    console.error('加载停车记录失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索
 */
const handleSearch = () => {
  loadRecordList()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  loadRecordList()
}

/**
 * 查看当前停车记录
 */
const handleShowCurrentParking = async () => {
  loading.value = true
  try {
    const data = await getCurrentParkingRecords()
    recordList.value = data
    ElMessage.success(`当前共有 ${data.length} 条停车记录`)
  } catch (error) {
    ElMessage.error('加载当前停车记录失败')
    console.error('加载当前停车记录失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 查看停车记录详情
 */
const handleView = async (row) => {
  try {
    const data = await getParkingRecordDetail(row.recordNo)
    currentRecord.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载停车记录详情失败')
    console.error('加载停车记录详情失败:', error)
  }
}

/**
 * 强制离场
 */
const handleForceLeave = (row) => {
  // 如果是从详情页打开，关闭详情对话框
  viewDialogVisible.value = false
  
  forceLeaveForm.recordNo = row.recordNo
  forceLeaveForm.remark = ''
  forceLeaveDialogVisible.value = true
}

/**
 * 提交强制离场
 */
const handleForceLeaveSubmit = async () => {
  try {
    await forceLeave(forceLeaveForm)
    ElMessage.success('强制离场成功')
    forceLeaveDialogVisible.value = false
    loadRecordList()
  } catch (error) {
    ElMessage.error('强制离场失败')
    console.error('强制离场失败:', error)
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadRecordList()
})
</script>

<style scoped>
.parking-records-page {
  width: 100%;
}

/* 搜索卡片 */
.search-card {
  margin-bottom: 20px;
  border-radius: var(--radius-large);
  border: none;
}

.search-form {
  margin: 0;
}

.quick-filter {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

/* 表格卡片 */
.table-card {
  border-radius: var(--radius-large);
  border: none;
}

/* 费用文本 */
.fee-text {
  color: var(--primary-color);
  font-weight: 600;
}

.fee-highlight {
  font-size: 16px;
  color: var(--primary-color);
  font-weight: 700;
}

.overtime-fee {
  font-size: 16px;
  color: var(--danger-color);
  font-weight: 700;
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

