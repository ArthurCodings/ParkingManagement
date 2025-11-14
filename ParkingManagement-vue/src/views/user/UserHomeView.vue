<!--
  用户主界面布局
  左侧导航栏 + 右侧内容区域
  采用科技蓝调风格设计
-->
<template>
  <div class="user-layout">
    <!-- 左侧导航栏 -->
    <aside class="sidebar">
      <!-- 用户信息头部 -->
      <div class="user-header">
        <div class="user-avatar">
          <el-icon :size="40" color="#fff">
            <User />
          </el-icon>
        </div>
        <div class="user-info">
          <div class="user-name">{{ userStore.realName }}</div>
          <div class="user-phone">{{ userStore.phone }}</div>
        </div>
      </div>

      <!-- 余额显示 -->
      <div class="balance-card">
        <div class="balance-label">账户余额</div>
        <div class="balance-value">¥{{ userStore.balance.toFixed(2) }}</div>
        <el-button type="primary" size="small" @click="navigateTo('recharge')" class="recharge-btn">
          <el-icon><CreditCard /></el-icon>
          立即充值
        </el-button>
      </div>

      <!-- 导航菜单 -->
      <el-menu
        :default-active="currentMenu"
        class="nav-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="home">
          <el-icon><HomeFilled /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        <el-menu-item index="spaces">
          <el-icon><LocationInformation /></el-icon>
          <span>车位查看</span>
        </el-menu-item>
        <el-menu-item index="parking">
          <el-icon><Position /></el-icon>
          <span>停车管理</span>
        </el-menu-item>
        <el-menu-item index="profile">
          <el-icon><UserFilled /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item index="recharge">
          <el-icon><CreditCard /></el-icon>
          <span>账户充值</span>
        </el-menu-item>
        <el-menu-item index="announcements">
          <el-icon><Bell /></el-icon>
          <span>公告查看</span>
        </el-menu-item>
      </el-menu>

      <!-- 退出登录按钮 -->
      <div class="logout-section">
        <el-button type="danger" @click="handleLogout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </aside>

    <!-- 右侧内容区 -->
    <main class="main-content">
      <!-- 顶部标题栏 -->
      <header class="content-header">
        <h1 class="page-title">{{ pageTitle }}</h1>
        <div class="header-right">
          <span class="current-time">{{ currentTime }}</span>
        </div>
      </header>

      <!-- 内容展示区 -->
      <div class="content-body">
        <!-- 根据当前菜单显示不同组件 -->
        <component :is="currentComponent" @refresh="refreshData" @navigate="navigateTo" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 引入各个功能组件
import HomePage from './components/HomePage.vue'
import SpacesPage from './components/SpacesPage.vue'
import ParkingPage from './components/ParkingPage.vue'
import ProfilePage from './components/ProfilePage.vue'
import RechargePage from './components/RechargePage.vue'
import AnnouncementsPage from './components/AnnouncementsPage.vue'

const router = useRouter()
const userStore = useUserStore()

// 当前选中的菜单
const currentMenu = ref('home')

// 当前时间
const currentTime = ref('')
let timeInterval = null

/**
 * 页面标题映射
 */
const pageTitleMap = {
  home: '首页概览',
  spaces: '车位查看',
  parking: '停车管理',
  profile: '个人中心',
  recharge: '账户充值',
  announcements: '公告查看'
}

/**
 * 组件映射
 */
const componentMap = {
  home: HomePage,
  spaces: SpacesPage,
  parking: ParkingPage,
  profile: ProfilePage,
  recharge: RechargePage,
  announcements: AnnouncementsPage
}

// 计算属性：当前页面标题
const pageTitle = computed(() => {
  return pageTitleMap[currentMenu.value] || '停车场管理系统'
})

// 计算属性：当前组件
const currentComponent = computed(() => {
  return componentMap[currentMenu.value]
})

/**
 * 菜单选择事件
 */
const handleMenuSelect = (index) => {
  currentMenu.value = index
}

/**
 * 导航到指定页面
 */
const navigateTo = (menu) => {
  currentMenu.value = menu
}

/**
 * 刷新数据
 */
const refreshData = () => {
  // 可以在这里刷新用户信息等
  console.log('刷新数据')
}

/**
 * 退出登录
 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch {
    // 用户取消
  }
}

/**
 * 更新当前时间
 */
const updateTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const date = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  currentTime.value = `${year}-${month}-${date} ${hours}:${minutes}:${seconds}`
}

// 组件挂载时启动时间更新
onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
/* ==================== 布局容器 ==================== */
.user-layout {
  display: flex;
  width: 100%;
  min-height: 100vh;
  background: var(--bg-secondary);
}

/* ==================== 左侧导航栏 ==================== */
.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1a237e 0%, #0d1642 100%);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  overflow-y: auto;
}

/* 用户信息头部 */
.user-header {
  padding: 30px 20px 20px;
  text-align: center;
  background: rgba(255, 255, 255, 0.05);
}

.user-avatar {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.user-info {
  color: #fff;
}

.user-name {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
}

.user-phone {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

/* 余额卡片 */
.balance-card {
  margin: 20px;
  padding: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  text-align: center;
}

.balance-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 8px;
}

.balance-value {
  font-size: 28px;
  font-weight: bold;
  color: #fff;
  margin-bottom: 15px;
}

.recharge-btn {
  width: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: bold;
}

.recharge-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

/* 导航菜单 */
.nav-menu {
  flex: 1;
  border: none;
  background: transparent;
  padding: 10px 0;
}

.nav-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.8);
  margin: 5px 15px;
  border-radius: 8px;
  transition: all 0.3s;
}

.nav-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.nav-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  box-shadow: 0 4px 10px rgba(102, 126, 234, 0.3);
}

.nav-menu :deep(.el-icon) {
  margin-right: 8px;
}

/* 退出登录区域 */
.logout-section {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.logout-btn {
  width: 100%;
  background: rgba(244, 67, 54, 0.2);
  border: 1px solid rgba(244, 67, 54, 0.5);
  color: #fff;
}

.logout-btn:hover {
  background: rgba(244, 67, 54, 0.3);
  border-color: rgba(244, 67, 54, 0.7);
}

/* ==================== 右侧内容区 ==================== */
.main-content {
  flex: 1;
  margin-left: 260px;
  display: flex;
  flex-direction: column;
}

/* 顶部标题栏 */
.content-header {
  background: #fff;
  padding: 20px 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-dark);
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.current-time {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 内容主体 */
.content-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 768px) {
  .sidebar {
    width: 200px;
  }

  .main-content {
    margin-left: 200px;
  }

  .user-avatar {
    width: 60px;
    height: 60px;
  }

  .balance-value {
    font-size: 24px;
  }
}
</style>
