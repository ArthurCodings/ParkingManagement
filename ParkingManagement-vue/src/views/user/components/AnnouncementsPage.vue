<!--
  公告查看页面
  展示系统公告列表
-->
<template>
  <div class="announcements-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>
        <el-icon><Bell /></el-icon>
        系统公告
      </h2>
      <el-button @click="loadAnnouncements" :loading="loading">
        <el-icon><RefreshRight /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 公告列表 -->
    <div v-if="announcements.length > 0" class="announcements-list">
      <el-card 
        v-for="announcement in announcements" 
        :key="announcement.id"
        class="tech-card announcement-card"
        @click="showDetail(announcement)"
      >
        <!-- 公告头部 -->
        <div class="announcement-header">
          <div class="header-left">
            <el-tag :type="getTypeTag(announcement.type)" size="small">
              {{ getTypeName(announcement.type) }}
            </el-tag>
            <h3 class="announcement-title">{{ announcement.title }}</h3>
          </div>
          <div class="header-right">
            <el-icon color="#909399"><View /></el-icon>
          </div>
        </div>

        <!-- 公告内容预览 -->
        <div class="announcement-preview">
          {{ getContentPreview(announcement.content) }}
        </div>

        <!-- 公告底部 -->
        <div class="announcement-footer">
          <div class="footer-item">
            <el-icon><Clock /></el-icon>
            <span>发布时间：{{ formatDateTime(announcement.publishTime) }}</span>
          </div>
          <el-button type="primary" text @click.stop="showDetail(announcement)">
            查看详情
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 空状态 -->
    <el-empty 
      v-else-if="!loading"
      description="暂无公告"
      :image-size="150"
    >
      <template #image>
        <el-icon :size="100" color="#909399">
          <Bell />
        </el-icon>
      </template>
    </el-empty>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="3" animated />
      <el-skeleton :rows="3" animated />
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 公告详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      :title="currentAnnouncement?.title"
      width="700px"
      class="announcement-dialog"
    >
      <div v-if="currentAnnouncement" class="announcement-detail">
        <!-- 公告信息 -->
        <div class="detail-info">
          <el-tag :type="getTypeTag(currentAnnouncement.type)">
            {{ getTypeName(currentAnnouncement.type) }}
          </el-tag>
          <span class="detail-time">
            <el-icon><Clock /></el-icon>
            {{ formatDateTime(currentAnnouncement.publishTime) }}
          </span>
        </div>

        <!-- 公告内容 -->
        <el-divider />
        <div class="detail-content">
          {{ currentAnnouncement.content }}
        </div>
      </div>
      
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">
          关闭
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAnnouncements } from '@/api/user'

// 加载状态
const loading = ref(false)

// 公告列表
const announcements = ref([])

// 详情对话框
const detailDialogVisible = ref(false)
const currentAnnouncement = ref(null)

/**
 * 加载公告列表
 */
const loadAnnouncements = async () => {
  loading.value = true
  try {
    const data = await getAnnouncements()
    announcements.value = data
  } catch (error) {
    console.error('加载公告失败:', error)
    ElMessage.error('加载公告失败')
  } finally {
    loading.value = false
  }
}

/**
 * 显示公告详情
 */
const showDetail = (announcement) => {
  currentAnnouncement.value = announcement
  detailDialogVisible.value = true
}

/**
 * 获取类型标签
 */
const getTypeTag = (type) => {
  const tagMap = {
    notice: 'primary',
    maintenance: 'warning',
    rule_change: 'danger'
  }
  return tagMap[type] || 'info'
}

/**
 * 获取类型名称
 */
const getTypeName = (type) => {
  const nameMap = {
    notice: '通知',
    maintenance: '维护',
    rule_change: '规则变更'
  }
  return nameMap[type] || type
}

/**
 * 获取内容预览（截取前100个字符）
 */
const getContentPreview = (content) => {
  if (!content) return ''
  if (content.length <= 100) return content
  return content.substring(0, 100) + '...'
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

// 组件挂载时加载数据
onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.announcements-page {
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: #fff;
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-small);
}

.page-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
  font-size: 24px;
}

/* ==================== 公告列表 ==================== */
.announcements-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-card {
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid var(--primary-color);
}

.announcement-card:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-large);
}

/* 公告头部 */
.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.header-left {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 15px;
}

.announcement-title {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
  color: var(--text-primary);
}

.header-right {
  font-size: 24px;
  opacity: 0.5;
  transition: all 0.3s;
}

.announcement-card:hover .header-right {
  opacity: 1;
}

/* 公告内容预览 */
.announcement-preview {
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 15px;
  font-size: 14px;
}

/* 公告底部 */
.announcement-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid var(--border-light);
}

.footer-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: var(--text-light);
  font-size: 13px;
}

/* ==================== 加载状态 ==================== */
.loading-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ==================== 公告详情 ==================== */
.announcement-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 20px;
}

.announcement-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-size: 20px;
  font-weight: bold;
}

.announcement-dialog :deep(.el-dialog__headerbtn .el-icon) {
  color: #fff;
  font-size: 20px;
}

.announcement-detail {
  padding: 10px 0;
}

.detail-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.detail-time {
  display: flex;
  align-items: center;
  gap: 5px;
  color: var(--text-secondary);
  font-size: 14px;
}

.detail-content {
  color: var(--text-primary);
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  min-height: 200px;
  padding: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
  }

  .page-header h2 {
    font-size: 20px;
  }

  .announcement-title {
    font-size: 16px;
  }

  .announcement-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>

