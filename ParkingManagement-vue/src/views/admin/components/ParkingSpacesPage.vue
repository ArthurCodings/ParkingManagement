<!--
  车位管理页面
  支持创建、查询、编辑、删除车位，以及更新车位状态
-->
<template>
  <div class="parking-spaces-page">
    <!-- 操作栏 -->
    <el-card class="operation-card" shadow="hover">
      <el-row :gutter="20">
        <el-col :span="18">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="区域">
              <el-select 
                v-model="searchForm.area" 
                placeholder="请选择区域" 
                clearable
                style="width: 150px;"
              >
                <el-option label="A区" value="A区" />
                <el-option label="B区" value="B区" />
                <el-option label="地下车库" value="地下车库" />
                <el-option label="VIP区" value="VIP区" />
              </el-select>
            </el-form-item>

            <el-form-item label="状态">
              <el-select 
                v-model="searchForm.status" 
                placeholder="请选择状态" 
                clearable
                style="width: 150px;"
              >
                <el-option label="空闲" value="available" />
                <el-option label="占用" value="occupied" />
                <el-option label="故障" value="fault" />
                <el-option label="维护" value="maintenance" />
              </el-select>
            </el-form-item>

            <el-form-item label="类型">
              <el-select 
                v-model="searchForm.spaceType" 
                placeholder="请选择类型" 
                clearable
                style="width: 150px;"
              >
                <el-option label="标准车位" value="standard" />
                <el-option label="大型车位" value="large" />
                <el-option label="残疾人车位" value="disabled" />
                <el-option label="VIP车位" value="vip" />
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
        </el-col>
        <el-col :span="6" style="text-align: right;">
          <el-button 
            type="primary" 
            :icon="Plus" 
            @click="handleCreate"
          >
            创建车位
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 车位列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="spaceList" 
        stripe 
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="spaceNo" label="车位编号" width="110" />
        <el-table-column prop="spaceName" label="车位名称" width="140" />
        <el-table-column prop="spaceTypeName" label="车位类型" width="120" />
        <el-table-column prop="area" label="所属区域" width="110" />
        <el-table-column prop="pricePerHour" label="价格（元/时）" width="120">
          <template #default="{ row }">
            <span class="price-text">{{ row.pricePerHour.toFixed(2) }}</span>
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
        <el-table-column 
          prop="description" 
          label="描述" 
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column label="操作" fixed="right" width="300">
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
              type="warning" 
              size="small" 
              :icon="Edit"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="row.status === 'available'"
              type="danger" 
              size="small"
              :icon="Delete"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
            <el-dropdown 
              v-else
              @command="(command) => handleStatusChange(row, command)"
            >
              <el-button type="info" size="small">
                状态<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="available">设为空闲</el-dropdown-item>
                  <el-dropdown-item command="fault">设为故障</el-dropdown-item>
                  <el-dropdown-item command="maintenance">设为维护</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 车位详情对话框 -->
    <el-dialog 
      v-model="viewDialogVisible" 
      title="车位详情" 
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="车位编号">
          {{ currentSpace.spaceNo }}
        </el-descriptions-item>
        <el-descriptions-item label="车位名称">
          {{ currentSpace.spaceName }}
        </el-descriptions-item>
        <el-descriptions-item label="车位类型">
          {{ currentSpace.spaceTypeName }}
        </el-descriptions-item>
        <el-descriptions-item label="所属区域">
          {{ currentSpace.area }}
        </el-descriptions-item>
        <el-descriptions-item label="每小时价格">
          <span class="price-highlight">
            ¥{{ currentSpace.pricePerHour?.toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentSpace.status)">
            {{ currentSpace.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ currentSpace.description || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ currentSpace.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="最后更新" :span="2">
          {{ currentSpace.updateTime }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 创建/编辑车位对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      :title="isCreate ? '创建车位' : '编辑车位'" 
      width="550px"
    >
      <el-form 
        :model="editForm" 
        :rules="editRules" 
        ref="editFormRef"
        label-width="110px"
      >
        <el-form-item label="车位编号" prop="spaceNo">
          <el-input 
            v-model="editForm.spaceNo" 
            :disabled="!isCreate"
            placeholder="如：A-001"
          />
        </el-form-item>

        <el-form-item label="车位名称" prop="spaceName">
          <el-input 
            v-model="editForm.spaceName" 
            placeholder="如：A区1号车位"
          />
        </el-form-item>

        <el-form-item label="车位类型" prop="spaceType">
          <el-select 
            v-model="editForm.spaceType" 
            placeholder="请选择车位类型"
            style="width: 100%;"
          >
            <el-option label="标准车位" value="standard" />
            <el-option label="大型车位" value="large" />
            <el-option label="残疾人车位" value="disabled" />
            <el-option label="VIP车位" value="vip" />
          </el-select>
        </el-form-item>

        <el-form-item label="所属区域" prop="area">
          <el-select 
            v-model="editForm.area" 
            placeholder="请选择所属区域"
            style="width: 100%;"
          >
            <el-option label="A区" value="A区" />
            <el-option label="B区" value="B区" />
            <el-option label="地下车库" value="地下车库" />
            <el-option label="VIP区" value="VIP区" />
          </el-select>
        </el-form-item>

        <el-form-item label="每小时价格" prop="pricePerHour">
          <el-input-number 
            v-model="editForm.pricePerHour" 
            :min="0" 
            :precision="2"
            :step="1"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item v-if="!isCreate" label="车位状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio value="available">空闲</el-radio>
            <el-radio value="occupied" disabled>占用</el-radio>
            <el-radio value="fault">故障</el-radio>
            <el-radio value="maintenance">维护</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="editForm.description" 
            type="textarea"
            :rows="3"
            placeholder="请输入车位描述信息"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">
          {{ isCreate ? '创建' : '保存' }}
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
  Plus,
  View, 
  Edit, 
  Delete,
  ArrowDown
} from '@element-plus/icons-vue'
import { 
  getParkingSpaceList,
  getParkingSpaceDetail,
  createParkingSpace,
  updateParkingSpace,
  deleteParkingSpace,
  updateParkingSpaceStatus
} from '@/api/admin'

// 搜索表单
const searchForm = reactive({
  area: '',
  status: '',
  spaceType: ''
})

// 车位列表
const spaceList = ref([])
const loading = ref(false)

// 当前操作的车位
const currentSpace = ref({})

// 查看详情对话框
const viewDialogVisible = ref(false)

// 编辑对话框
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const isCreate = ref(false) // 是否是创建模式
const editForm = reactive({
  spaceNo: '',
  spaceName: '',
  spaceType: '',
  area: '',
  pricePerHour: 5,
  status: 'available',
  description: ''
})

// 编辑表单验证规则
const editRules = {
  spaceNo: [
    { required: true, message: '请输入车位编号', trigger: 'blur' }
  ],
  spaceName: [
    { required: true, message: '请输入车位名称', trigger: 'blur' }
  ],
  spaceType: [
    { required: true, message: '请选择车位类型', trigger: 'change' }
  ],
  area: [
    { required: true, message: '请选择所属区域', trigger: 'change' }
  ],
  pricePerHour: [
    { required: true, message: '请输入每小时价格', trigger: 'blur' }
  ]
}

/**
 * 获取状态对应的标签类型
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
 * 加载车位列表
 */
const loadSpaceList = async () => {
  loading.value = true
  try {
    const data = await getParkingSpaceList(searchForm)
    spaceList.value = data
  } catch (error) {
    ElMessage.error('加载车位列表失败')
    console.error('加载车位列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索
 */
const handleSearch = () => {
  loadSpaceList()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  loadSpaceList()
}

/**
 * 创建车位
 */
const handleCreate = () => {
  isCreate.value = true
  // 重置表单
  Object.keys(editForm).forEach(key => {
    if (key === 'pricePerHour') {
      editForm[key] = 5
    } else if (key === 'status') {
      editForm[key] = 'available'
    } else {
      editForm[key] = ''
    }
  })
  editDialogVisible.value = true
}

/**
 * 查看车位详情
 */
const handleView = async (row) => {
  try {
    const data = await getParkingSpaceDetail(row.spaceNo)
    currentSpace.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载车位详情失败')
    console.error('加载车位详情失败:', error)
  }
}

/**
 * 编辑车位
 */
const handleEdit = (row) => {
  isCreate.value = false
  currentSpace.value = { ...row }
  editForm.spaceNo = row.spaceNo
  editForm.spaceName = row.spaceName
  editForm.spaceType = row.spaceType
  editForm.area = row.area
  editForm.pricePerHour = row.pricePerHour
  editForm.status = row.status
  editForm.description = row.description || ''
  editDialogVisible.value = true
}

/**
 * 提交编辑
 */
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isCreate.value) {
          // 创建车位
          await createParkingSpace(editForm)
          ElMessage.success('创建车位成功')
        } else {
          // 更新车位
          await updateParkingSpace(currentSpace.value.spaceNo, editForm)
          ElMessage.success('更新车位成功')
        }
        editDialogVisible.value = false
        loadSpaceList()
      } catch (error) {
        ElMessage.error(isCreate.value ? '创建车位失败' : '更新车位失败')
        console.error('操作失败:', error)
      }
    }
  })
}

/**
 * 删除车位
 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除车位 ${row.spaceName} 吗？删除后无法恢复。`,
    '删除车位',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteParkingSpace(row.spaceNo)
      ElMessage.success('删除车位成功')
      loadSpaceList()
    } catch (error) {
      ElMessage.error('删除车位失败')
      console.error('删除车位失败:', error)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 更改车位状态
 */
const handleStatusChange = async (row, newStatus) => {
  const statusNameMap = {
    available: '空闲',
    fault: '故障',
    maintenance: '维护'
  }
  
  try {
    await updateParkingSpaceStatus(row.spaceNo, newStatus)
    ElMessage.success(`已将车位状态设为：${statusNameMap[newStatus]}`)
    loadSpaceList()
  } catch (error) {
    ElMessage.error('更新车位状态失败')
    console.error('更新车位状态失败:', error)
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadSpaceList()
})
</script>

<style scoped>
.parking-spaces-page {
  width: 100%;
}

/* 操作卡片 */
.operation-card {
  margin-bottom: 20px;
  border-radius: var(--radius-large);
  border: none;
}

.search-form {
  margin: 0;
}

/* 表格卡片 */
.table-card {
  border-radius: var(--radius-large);
  border: none;
}

/* 价格文本 */
.price-text {
  color: var(--primary-color);
  font-weight: 600;
}

.price-highlight {
  font-size: 18px;
  color: var(--primary-color);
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

