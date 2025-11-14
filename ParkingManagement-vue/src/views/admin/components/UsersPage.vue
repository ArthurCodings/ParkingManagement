<!--
  用户管理页面
  支持查询、查看详情、编辑、冻结/解冻、重置密码
-->
<template>
  <div class="users-page">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input 
            v-model="searchForm.userId" 
            placeholder="请输入用户ID" 
            clearable
            style="width: 180px;"
          />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input 
            v-model="searchForm.phone" 
            placeholder="请输入手机号" 
            clearable
            style="width: 180px;"
          />
        </el-form-item>

        <el-form-item label="姓名">
          <el-input 
            v-model="searchForm.realName" 
            placeholder="请输入姓名" 
            clearable
            style="width: 180px;"
          />
        </el-form-item>

        <el-form-item label="车牌号">
          <el-input 
            v-model="searchForm.licensePlate" 
            placeholder="请输入车牌号" 
            clearable
            style="width: 180px;"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select 
            v-model="searchForm.status" 
            placeholder="请选择状态" 
            clearable
            style="width: 150px;"
          >
            <el-option label="正常" value="normal" />
            <el-option label="冻结" value="frozen" />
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
    </el-card>

    <!-- 用户列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="userList" 
        stripe 
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="licensePlate" label="车牌号" width="110" />
        <el-table-column prop="balance" label="余额（元）" width="110">
          <template #default="{ row }">
            <span class="balance-text">{{ row.balance.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag 
              :type="row.status === 'normal' ? 'success' : 'danger'"
              size="small"
            >
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" fixed="right" width="280">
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
              v-if="row.status === 'normal'"
              type="danger" 
              size="small"
              :icon="Lock"
              @click="handleFreeze(row)"
            >
              冻结
            </el-button>
            <el-button 
              v-else
              type="success" 
              size="small"
              :icon="Unlock"
              @click="handleUnfreeze(row)"
            >
              解冻
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 用户详情对话框 -->
    <el-dialog 
      v-model="viewDialogVisible" 
      title="用户详情" 
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">
          {{ currentUser.userId }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ currentUser.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="真实姓名">
          {{ currentUser.realName }}
        </el-descriptions-item>
        <el-descriptions-item label="身份证号">
          {{ currentUser.idCard }}
        </el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ currentUser.gender }}
        </el-descriptions-item>
        <el-descriptions-item label="年龄">
          {{ currentUser.age }}
        </el-descriptions-item>
        <el-descriptions-item label="邮箱" :span="2">
          {{ currentUser.email || '未填写' }}
        </el-descriptions-item>
        <el-descriptions-item label="车牌号">
          {{ currentUser.licensePlate }}
        </el-descriptions-item>
        <el-descriptions-item label="账户余额">
          <span class="balance-highlight">
            ¥{{ currentUser.balance?.toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          {{ currentUser.role === 'admin' ? '管理员' : '普通用户' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag 
            :type="currentUser.status === 'normal' ? 'success' : 'danger'"
          >
            {{ currentUser.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">
          {{ currentUser.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="最后更新" :span="2">
          {{ currentUser.updateTime }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button 
          type="warning" 
          :icon="Key"
          @click="handleResetPassword(currentUser)"
        >
          重置密码
        </el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      title="编辑用户信息" 
      width="500px"
    >
      <el-form 
        :model="editForm" 
        :rules="editRules" 
        ref="editFormRef"
        label-width="100px"
      >
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" />
        </el-form-item>

        <el-form-item label="车牌号" prop="licensePlate">
          <el-input v-model="editForm.licensePlate" />
        </el-form-item>

        <el-form-item label="账户余额" prop="balance">
          <el-input-number 
            v-model="editForm.balance" 
            :min="0" 
            :precision="2"
            :step="10"
          />
        </el-form-item>

        <el-form-item label="账户状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio value="normal">正常</el-radio>
            <el-radio value="frozen">冻结</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog 
      v-model="resetPasswordDialogVisible" 
      title="重置用户密码" 
      width="400px"
    >
      <el-form 
        :model="resetPasswordForm" 
        :rules="resetPasswordRules" 
        ref="resetPasswordFormRef"
        label-width="100px"
      >
        <el-form-item label="用户ID">
          <el-input v-model="resetPasswordForm.userId" disabled />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="resetPasswordForm.newPassword" 
            type="password"
            show-password
            placeholder="请输入新密码"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="resetPasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPasswordSubmit">
          确定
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
  View, 
  Edit, 
  Lock, 
  Unlock,
  Key
} from '@element-plus/icons-vue'
import { 
  getUserList, 
  getUserDetail, 
  updateUser, 
  resetUserPassword, 
  freezeUser, 
  unfreezeUser 
} from '@/api/admin'

// 搜索表单
const searchForm = reactive({
  userId: '',
  phone: '',
  realName: '',
  licensePlate: '',
  status: ''
})

// 用户列表
const userList = ref([])
const loading = ref(false)

// 当前操作的用户
const currentUser = ref({})

// 查看详情对话框
const viewDialogVisible = ref(false)

// 编辑对话框
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const editForm = reactive({
  realName: '',
  email: '',
  licensePlate: '',
  balance: 0,
  status: 'normal'
})

// 编辑表单验证规则
const editRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  licensePlate: [
    { required: true, message: '请输入车牌号', trigger: 'blur' }
  ]
}

// 重置密码对话框
const resetPasswordDialogVisible = ref(false)
const resetPasswordFormRef = ref(null)
const resetPasswordForm = reactive({
  userId: '',
  newPassword: ''
})

// 重置密码表单验证规则
const resetPasswordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

/**
 * 加载用户列表
 */
const loadUserList = async () => {
  loading.value = true
  try {
    const data = await getUserList(searchForm)
    userList.value = data
  } catch (error) {
    ElMessage.error('加载用户列表失败')
    console.error('加载用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索
 */
const handleSearch = () => {
  loadUserList()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  loadUserList()
}

/**
 * 查看用户详情
 */
const handleView = async (row) => {
  try {
    const data = await getUserDetail(row.userId)
    currentUser.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载用户详情失败')
    console.error('加载用户详情失败:', error)
  }
}

/**
 * 编辑用户
 */
const handleEdit = (row) => {
  currentUser.value = { ...row }
  editForm.realName = row.realName
  editForm.email = row.email || ''
  editForm.licensePlate = row.licensePlate
  editForm.balance = row.balance
  editForm.status = row.status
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
        await updateUser(currentUser.value.userId, editForm)
        ElMessage.success('更新用户信息成功')
        editDialogVisible.value = false
        loadUserList()
      } catch (error) {
        ElMessage.error('更新用户信息失败')
        console.error('更新用户信息失败:', error)
      }
    }
  })
}

/**
 * 重置密码
 */
const handleResetPassword = (row) => {
  resetPasswordForm.userId = row.userId
  resetPasswordForm.newPassword = ''
  resetPasswordDialogVisible.value = true
  // 如果是从详情页打开的，关闭详情对话框
  viewDialogVisible.value = false
}

/**
 * 提交重置密码
 */
const handleResetPasswordSubmit = async () => {
  if (!resetPasswordFormRef.value) return
  
  await resetPasswordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await resetUserPassword(resetPasswordForm.userId, {
          newPassword: resetPasswordForm.newPassword
        })
        ElMessage.success('重置密码成功')
        resetPasswordDialogVisible.value = false
      } catch (error) {
        ElMessage.error('重置密码失败')
        console.error('重置密码失败:', error)
      }
    }
  })
}

/**
 * 冻结用户
 */
const handleFreeze = (row) => {
  ElMessageBox.confirm(
    `确定要冻结用户 ${row.realName} 吗？冻结后该用户将无法登录使用系统。`,
    '冻结用户',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await freezeUser(row.userId)
      ElMessage.success('冻结用户成功')
      loadUserList()
    } catch (error) {
      ElMessage.error('冻结用户失败')
      console.error('冻结用户失败:', error)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 解冻用户
 */
const handleUnfreeze = (row) => {
  ElMessageBox.confirm(
    `确定要解冻用户 ${row.realName} 吗？`,
    '解冻用户',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      await unfreezeUser(row.userId)
      ElMessage.success('解冻用户成功')
      loadUserList()
    } catch (error) {
      ElMessage.error('解冻用户失败')
      console.error('解冻用户失败:', error)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 组件挂载时加载数据
onMounted(() => {
  loadUserList()
})
</script>

<style scoped>
.users-page {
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

/* 表格卡片 */
.table-card {
  border-radius: var(--radius-large);
  border: none;
}

/* 余额文本 */
.balance-text {
  color: var(--primary-color);
  font-weight: 600;
}

.balance-highlight {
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

