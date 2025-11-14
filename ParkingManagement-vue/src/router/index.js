/**
 * 路由配置
 * 包含登录、用户、管理员等路由，以及路由守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { getToken, removeToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 根路径重定向到登录页
    {
      path: '/',
      redirect: '/login'
    },
    // 登录页面
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/LoginView.vue'),
      meta: {
        title: '登录 - 停车场管理系统',
        requiresAuth: false // 不需要登录
      }
    },
    // 普通用户首页
    {
      path: '/user',
      name: 'UserHome',
      component: () => import('@/views/user/UserHomeView.vue'),
      meta: {
        title: '用户首页 - 停车场管理系统',
        requiresAuth: true, // 需要登录
        role: 'user' // 需要普通用户权限
      }
    },
    // 管理员首页
    {
      path: '/admin',
      name: 'AdminHome',
      component: () => import('@/views/admin/AdminHomeView.vue'),
      meta: {
        title: '管理后台 - 停车场管理系统',
        requiresAuth: true, // 需要登录
        role: 'admin' // 需要管理员权限
      }
    },
    // 404页面（放在最后）
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/NotFoundView.vue'),
      meta: {
        title: '页面不存在',
        requiresAuth: false
      }
    }
  ]
})

/**
 * 全局路由守卫（前置守卫）
 * 在每次路由跳转前执行，用于验证登录状态和权限
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '停车场管理系统'

  // 获取token
  const token = getToken()

  // 如果路由需要登录
  if (to.meta.requiresAuth) {
    // 检查是否有token
    if (!token) {
      // 没有token，跳转到登录页
      ElMessage.warning('请先登录')
      next('/login')
      return
    }

    // 有token，检查角色权限
    const userStore = useUserStore()
    const userRole = userStore.role

    // 如果store中没有用户信息，尝试从token中恢复
    if (!userRole && token) {
      try {
        // 解析JWT token获取用户信息（简化处理）
        const payload = JSON.parse(atob(token.split('.')[1]))
        if (payload.role) {
          userStore.role = payload.role
          userStore.userId = payload.userId || ''
          userStore.realName = payload.realName || ''
        }
      } catch (error) {
        console.error('解析token失败:', error)
        // token无效，清除并跳转登录
        removeToken()
        userStore.logout()
        ElMessage.error('登录已过期，请重新登录')
        next('/login')
        return
      }
    }

    // 如果需要特定角色
    if (to.meta.role) {
      // 检查用户角色是否匹配
      if (userStore.role !== to.meta.role) {
        // 角色不匹配，提示并跳转
        ElMessage.error('您没有权限访问该页面')
        
        // 根据当前角色跳转到对应首页
        if (userStore.role === 'admin') {
          next('/admin')
        } else if (userStore.role === 'user') {
          next('/user')
        } else {
          next('/login')
        }
        return
      }
    }

    // 权限验证通过，放行
    next()
  } else {
    // 不需要登录的页面，直接放行
    // 但如果已经登录，访问登录页时自动跳转到首页
    if (to.path === '/login' && token) {
      const userStore = useUserStore()
      const userRole = userStore.role
      
      // 根据角色跳转
      if (userRole === 'admin') {
        next('/admin')
      } else if (userRole === 'user') {
        next('/user')
      } else {
        next()
      }
    } else {
      next()
    }
  }
})

export default router
