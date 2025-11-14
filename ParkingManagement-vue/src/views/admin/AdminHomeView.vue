<!--
  管理员主界面布局
  左侧导航栏 + 右侧内容区域
  采用科技蓝调风格
-->
<template>
  <div class="admin-layout">
    <!-- 左侧导航栏 -->
    <aside class="admin-sidebar">
      <!-- Logo区域 -->
      <div class="sidebar-header">
        <div class="logo-wrapper">
          <el-icon class="logo-icon"><Grid /></el-icon>
          <span class="logo-text">停车场管理系统</span>
        </div>
        <div class="admin-info">
          <el-icon class="admin-icon"><User /></el-icon>
          <span class="admin-name">{{ userStore.realName }}</span>
        </div>
      </div>

      <!-- 导航菜单 -->
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :router="false"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>

        <el-menu-item index="users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item index="parking-spaces">
          <el-icon><Grid /></el-icon>
          <span>车位管理</span>
        </el-menu-item>

        <el-menu-item index="parking-records">
          <el-icon><Document /></el-icon>
          <span>停车记录</span>
        </el-menu-item>

        <el-menu-item index="financial">
          <el-icon><Money /></el-icon>
          <span>财务管理</span>
        </el-menu-item>

        <el-menu-item index="announcements">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
      </el-menu>

      <!-- 底部退出按钮 -->
      <div class="sidebar-footer">
        <el-button 
          type="danger" 
          :icon="SwitchButton" 
          @click="handleLogout"
          class="logout-btn"
        >
          退出登录
        </el-button>
      </div>
    </aside>

    <!-- 右侧内容区域 -->
    <main class="admin-main">
      <!-- 顶部面包屑 -->
      <div class="main-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>管理后台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- 内容区域 -->
      <div class="main-content">
        <!-- 数据概览页面 -->
        <DashboardPage v-if="activeMenu === 'dashboard'" />
        
        <!-- 用户管理页面 -->
        <UsersPage v-else-if="activeMenu === 'users'" />
        
        <!-- 车位管理页面 -->
        <ParkingSpacesPage v-else-if="activeMenu === 'parking-spaces'" />
        
        <!-- 停车记录页面 -->
        <ParkingRecordsPage v-else-if="activeMenu === 'parking-records'" />
        
        <!-- 财务管理页面 -->
        <FinancialPage v-else-if="activeMenu === 'financial'" />
        
        <!-- 公告管理页面 -->
        <AnnouncementsPage v-else-if="activeMenu === 'announcements'" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Grid, 
  User, 
  DataAnalysis, 
  Document, 
  Money, 
  Bell, 
  SwitchButton 
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

// 引入各个功能页面组件
import DashboardPage from './components/DashboardPage.vue'
import UsersPage from './components/UsersPage.vue'
import ParkingSpacesPage from './components/ParkingSpacesPage.vue'
import ParkingRecordsPage from './components/ParkingRecordsPage.vue'
import FinancialPage from './components/FinancialPage.vue'
import AnnouncementsPage from './components/AnnouncementsPage.vue'

const router = useRouter()
const userStore = useUserStore()

// 当前激活的菜单项，默认显示数据概览
const activeMenu = ref('dashboard')

// 菜单标题映射
const menuTitleMap = {
  dashboard: '数据概览',
  users: '用户管理',
  'parking-spaces': '车位管理',
  'parking-records': '停车记录管理',
  financial: '财务管理',
  announcements: '公告管理'
}

// 当前页面标题
const currentPageTitle = computed(() => {
  return menuTitleMap[activeMenu.value] || '数据概览'
})

/**
 * 处理菜单选择
 * @param {string} index - 菜单项索引
 */
const handleMenuSelect = (index) => {
  activeMenu.value = index
}

/**
 * 退出登录
 */
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清除用户信息
    userStore.logout()
    ElMessage.success('退出登录成功')
    // 跳转到登录页
    router.push('/login')
  }).catch(() => {
    // 用户取消退出
  })
}
</script>

<style scoped>
/* ==================== 整体布局 ==================== */
.admin-layout {
  display: flex;
  width: 100vw;
  height: 100vh;
  background: var(--bg-secondary);
  overflow: hidden;
}

/* ==================== 左侧导航栏 ==================== */
.admin-sidebar {
  width: 260px;
  height: 100vh;
  background: linear-gradient(180deg, #1a237e 0%, #0d47a1 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 16px rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 1000;
}

/* Logo区域 */
.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.logo-icon {
  font-size: 32px;
  color: #fff;
  filter: drop-shadow(0 0 10px rgba(33, 150, 243, 0.8));
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: var(--radius-medium);
  backdrop-filter: blur(10px);
}

.admin-icon {
  font-size: 20px;
  color: #90caf9;
}

.admin-name {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

/* 导航菜单 */
.sidebar-menu {
  flex: 1;
  border: none;
  background: transparent;
  padding: 16px 12px;
  overflow-y: auto;
}

/* 覆盖Element Plus菜单样式 */
.sidebar-menu :deep(.el-menu-item) {
  border-radius: var(--radius-medium);
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.8);
  transition: all var(--transition-base);
  font-size: 15px;
  padding-left: 20px !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transform: translateX(4px);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #2196F3 0%, #1976d2 100%);
  color: #fff;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.4);
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 12px;
}

/* 底部退出按钮 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.logout-btn {
  width: 100%;
  background: rgba(244, 67, 54, 0.9);
  border: none;
  color: #fff;
  font-weight: 500;
  transition: all var(--transition-base);
}

.logout-btn:hover {
  background: rgba(244, 67, 54, 1);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(244, 67, 54, 0.4);
}

/* ==================== 右侧内容区域 ==================== */
.admin-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--bg-secondary);
}

/* 顶部面包屑 */
.main-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  padding: 0 32px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.main-header :deep(.el-breadcrumb__item) {
  font-size: 15px;
}

.main-header :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: var(--primary-color);
  font-weight: 600;
}

/* 内容区域 */
.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  overflow-x: hidden;
}

/* 滚动条样式 */
.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

.main-content::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track {
  background: var(--bg-secondary);
}

.main-content::-webkit-scrollbar-thumb {
  background: #d0d0d0;
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: #b0b0b0;
}
</style>
