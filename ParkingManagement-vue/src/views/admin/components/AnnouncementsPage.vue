<!--
  公告管理页面
  支持创建、查询、编辑、删除公告
-->
<template>
  <div class="announcements-page">
    <!-- 操作栏 -->
    <el-card class="operation-card" shadow="hover">
      <el-row :gutter="20">
        <el-col :span="18">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="类型">
              <el-select 
                v-model="searchForm.type" 
                placeholder="请选择类型" 
                clearable
                style="width: 150px;"
              >
                <el-option label="通知" value="notice" />
                <el-option label="维护" value="maintenance" />
                <el-option label="规则变更" value="rule_change" />
              </el-select>
            </el-form-item>

            <el-form-item label="状态">
              <el-select 
                v-model="searchForm.status" 
                placeholder="请选择状态" 
                clearable
                style="width: 150px;"
              >
                <el-option label="已发布" value="published" />
                <el-option label="草稿" value="draft" />
                <el-option label="已归档" value="archived" />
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
            发布公告
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 公告列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="announcementList" 
        stripe 
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="typeName" label="类型" width="110" />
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
        <el-table-column prop="createdByName" label="创建者" width="120" />
        <el-table-column prop="publishTime" label="发布时间" width="160">
          <template #default="{ row }">
            {{ row.publishTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" fixed="right" width="240">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              :icon="View"
              @click="handleView(row)"
            >
              查看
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
              type="danger" 
              size="small"
              :icon="Delete"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 查看公告对话框 -->
    <el-dialog 
      v-model="viewDialogVisible" 
      title="公告详情" 
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="公告ID">
          {{ currentAnnouncement.id }}
        </el-descriptions-item>
        <el-descriptions-item label="公告类型">
          {{ currentAnnouncement.typeName }}
        </el-descriptions-item>
        <el-descriptions-item label="公告标题" :span="2">
          <span style="font-size: 16px; font-weight: 600;">
            {{ currentAnnouncement.title }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="公告内容" :span="2">
          <div class="announcement-content">
            {{ currentAnnouncement.content }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentAnnouncement.status)">
            {{ currentAnnouncement.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">
          {{ currentAnnouncement.publishTime || '未发布' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建者">
          {{ currentAnnouncement.createdByName }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ currentAnnouncement.createTime }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button 
          type="warning"
          :icon="Edit"
          @click="handleEdit(currentAnnouncement)"
        >
          编辑
        </el-button>
      </template>
    </el-dialog>

    <!-- 创建/编辑公告对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      :title="isCreate ? '发布公告' : '编辑公告'" 
      width="700px"
    >
      <el-form 
        :model="editForm" 
        :rules="editRules" 
        ref="editFormRef"
        label-width="100px"
      >
        <el-form-item label="公告标题" prop="title">
          <el-input 
            v-model="editForm.title" 
            placeholder="请输入公告标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="公告类型" prop="type">
          <el-radio-group v-model="editForm.type">
            <el-radio value="notice">通知</el-radio>
            <el-radio value="maintenance">维护</el-radio>
            <el-radio value="rule_change">规则变更</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="公告内容" prop="content">
          <el-input 
            v-model="editForm.content" 
            type="textarea"
            :rows="8"
            placeholder="请输入公告内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item v-if="!isCreate" label="公告状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio value="published">已发布</el-radio>
            <el-radio value="draft">草稿</el-radio>
            <el-radio value="archived">已归档</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">
          {{ isCreate ? '发布' : '保存' }}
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
  Delete
} from '@element-plus/icons-vue'
import { 
  getAnnouncementList,
  getAnnouncementDetail,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement
} from '@/api/admin'

// 搜索表单
const searchForm = reactive({
  type: '',
  status: ''
})

// 公告列表
const announcementList = ref([])
const loading = ref(false)

// 当前操作的公告
const currentAnnouncement = ref({})

// 查看详情对话框
const viewDialogVisible = ref(false)

// 编辑对话框
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const isCreate = ref(false) // 是否是创建模式
const editForm = reactive({
  title: '',
  type: 'notice',
  content: '',
  status: 'published'
})

// 编辑表单验证规则
const editRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在5到100个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 10, max: 1000, message: '内容长度在10到1000个字符之间', trigger: 'blur' }
  ]
}

/**
 * 获取状态对应的标签类型
 */
const getStatusType = (status) => {
  const typeMap = {
    published: 'success',
    draft: 'info',
    archived: 'warning'
  }
  return typeMap[status] || 'info'
}

/**
 * 加载公告列表
 */
const loadAnnouncementList = async () => {
  loading.value = true
  try {
    const data = await getAnnouncementList(searchForm)
    announcementList.value = data
  } catch (error) {
    ElMessage.error('加载公告列表失败')
    console.error('加载公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索
 */
const handleSearch = () => {
  loadAnnouncementList()
}

/**
 * 重置搜索
 */
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  loadAnnouncementList()
}

/**
 * 发布公告
 */
const handleCreate = () => {
  isCreate.value = true
  // 重置表单
  editForm.title = ''
  editForm.type = 'notice'
  editForm.content = ''
  editForm.status = 'published'
  editDialogVisible.value = true
}

/**
 * 查看公告详情
 */
const handleView = async (row) => {
  try {
    const data = await getAnnouncementDetail(row.id)
    currentAnnouncement.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载公告详情失败')
    console.error('加载公告详情失败:', error)
  }
}

/**
 * 编辑公告
 */
const handleEdit = (row) => {
  // 如果是从查看页面打开，关闭查看对话框
  viewDialogVisible.value = false
  
  isCreate.value = false
  currentAnnouncement.value = { ...row }
  editForm.title = row.title
  editForm.type = row.type
  editForm.content = row.content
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
        if (isCreate.value) {
          // 创建公告
          await createAnnouncement(editForm)
          ElMessage.success('发布公告成功')
        } else {
          // 更新公告
          await updateAnnouncement(currentAnnouncement.value.id, editForm)
          ElMessage.success('更新公告成功')
        }
        editDialogVisible.value = false
        loadAnnouncementList()
      } catch (error) {
        ElMessage.error(isCreate.value ? '发布公告失败' : '更新公告失败')
        console.error('操作失败:', error)
      }
    }
  })
}

/**
 * 删除公告
 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除公告《${row.title}》吗？删除后无法恢复。`,
    '删除公告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteAnnouncement(row.id)
      ElMessage.success('删除公告成功')
      loadAnnouncementList()
    } catch (error) {
      ElMessage.error('删除公告失败')
      console.error('删除公告失败:', error)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 组件挂载时加载数据
onMounted(() => {
  loadAnnouncementList()
})
</script>

<style scoped>
.announcements-page {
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

/* 公告内容 */
.announcement-content {
  padding: 12px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 300px;
  overflow-y: auto;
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

