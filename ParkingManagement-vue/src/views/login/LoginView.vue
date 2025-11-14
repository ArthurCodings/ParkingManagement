<template>
  <!-- 登录页面容器 -->
  <div class="login-container">
    <!-- 背景动画装饰 -->
    <div class="background-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 系统标题 -->
      <div class="login-header">
        <div class="logo-icon">
          <el-icon :size="50">
            <Grid />
          </el-icon>
        </div>
        <h1 class="title">智能停车场管理系统</h1>
        <p class="subtitle">Smart Parking Management System</p>
      </div>

      <!-- 登录/注册切换标签 -->
      <el-tabs v-model="activeTab" class="login-tabs" stretch>
        <!-- 登录表单 -->
        <el-tab-pane label="用户登录" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            @keyup.enter="handleLogin"
          >
            <!-- 手机号输入框 -->
            <el-form-item prop="phone">
              <el-input
                v-model="loginForm.phone"
                placeholder="请输入手机号"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><Iphone /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 密码输入框 -->
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
                clearable
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 登录按钮 -->
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-button"
                :loading="loginLoading"
                @click="handleLogin"
              >
                <span v-if="!loginLoading">立即登录</span>
                <span v-else>登录中...</span>
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 测试账号提示 -->
          <div class="test-accounts">
            <el-divider content-position="center">测试账号</el-divider>
            <div class="account-item">
              <el-tag type="danger" size="small">管理员</el-tag>
              <span>18661233771 / admin123</span>
            </div>
            <div class="account-item">
              <el-tag type="success" size="small">普通用户</el-tag>
              <span>13912345678 / 123456</span>
            </div>
          </div>
        </el-tab-pane>

        <!-- 注册表单 -->
        <el-tab-pane label="新用户注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            class="register-form"
            label-width="80px"
          >
            <!-- 手机号 -->
            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="11位手机号"
                maxlength="11"
                clearable
              >
                <template #prefix>
                  <el-icon><Iphone /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 密码 -->
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                clearable
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 确认密码 -->
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password
                clearable
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 真实姓名 -->
            <el-form-item label="真实姓名" prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="请输入真实姓名"
                clearable
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 身份证号 -->
            <el-form-item label="身份证号" prop="idCard">
              <el-input
                v-model="registerForm.idCard"
                placeholder="18位身份证号"
                maxlength="18"
                clearable
              >
                <template #prefix>
                  <el-icon><Postcard /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 性别 -->
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="registerForm.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>

            <!-- 邮箱（可选） -->
            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="邮箱（可选）"
                clearable
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 车牌号 -->
            <el-form-item label="车牌号" prop="licensePlate">
              <el-input
                v-model="registerForm.licensePlate"
                placeholder="如：京A12345"
                clearable
              >
                <template #prefix>
                  <el-icon><Van /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 注册按钮 -->
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="register-button"
                :loading="registerLoading"
                @click="handleRegister"
              >
                <span v-if="!registerLoading">立即注册</span>
                <span v-else>注册中...</span>
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 底部版权信息 -->
    <div class="footer">
      <p>© 2025 智能停车场管理系统 | 毕业设计项目</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Grid, Iphone, Lock, User, Postcard, Message, Van } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

// 路由实例
const router = useRouter()

// 用户store
const userStore = useUserStore()

// 当前激活的标签页（login-登录, register-注册）
const activeTab = ref('login')

// ==================== 登录相关 ====================

// 登录表单数据
const loginForm = reactive({
  phone: '', // 手机号
  password: '' // 密码
})

// 登录表单引用
const loginFormRef = ref(null)

// 登录加载状态
const loginLoading = ref(false)

// 登录表单验证规则
const loginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 1, message: '密码不能为空', trigger: 'blur' }
  ]
}

/**
 * 处理登录操作
 */
const handleLogin = async () => {
  // 验证表单
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
  } catch (error) {
    return
  }

  loginLoading.value = true

  try {
    // 调用登录接口
    const data = await userStore.userLogin(loginForm)
    
    // 登录成功提示
    ElMessage.success('登录成功！')
    
    // 根据角色跳转到不同页面
    if (data.role === 'admin') {
      // 管理员跳转到管理后台
      router.push('/admin')
    } else {
      // 普通用户跳转到用户首页
      router.push('/user')
    }
  } catch (error) {
    // 错误已在axios拦截器中处理，这里不需要额外处理
    console.error('登录失败:', error)
  } finally {
    loginLoading.value = false
  }
}

// ==================== 注册相关 ====================

// 注册表单数据
const registerForm = reactive({
  phone: '', // 手机号（必填）
  password: '', // 密码（必填）
  confirmPassword: '', // 确认密码（必填）
  realName: '', // 真实姓名（必填）
  idCard: '', // 身份证号（必填）
  gender: '男', // 性别（必填）
  email: '', // 邮箱（可选）
  licensePlate: '' // 车牌号（必填）
})

// 注册表单引用
const registerFormRef = ref(null)

// 注册加载状态
const registerLoading = ref(false)

// 自定义验证：确认密码是否一致
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 注册表单验证规则
const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 1, message: '密码不能为空', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 50, message: '姓名长度在2-50个字符', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[0-9Xx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  email: [
    { pattern: /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/, message: '邮箱格式不正确', trigger: 'blur' }
  ],
  licensePlate: [
    { required: true, message: '请输入车牌号', trigger: 'blur' },
    { pattern: /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$/, message: '车牌号格式不正确', trigger: 'blur' }
  ]
}

/**
 * 处理注册操作
 */
const handleRegister = async () => {
  // 验证表单
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
  } catch (error) {
    return
  }

  registerLoading.value = true

  try {
    // 调用注册接口（注册成功后自动登录）
    const data = await userStore.userRegister(registerForm)
    
    // 注册成功提示
    ElMessage.success('注册成功！')
    
    // 跳转到用户首页（注册的都是普通用户）
    router.push('/user')
  } catch (error) {
    // 错误已在axios拦截器中处理，这里不需要额外处理
    console.error('注册失败:', error)
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
/* 登录页面容器 - 全屏展示 */
.login-container {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
  padding: 20px;
}

/* 背景装饰 - 动画圆圈 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -150px;
  left: -150px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -100px;
  right: -100px;
  animation-delay: 7s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 50%;
  animation-delay: 14s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(50px, -50px) scale(1.1);
  }
  66% {
    transform: translate(-50px, 50px) scale(0.9);
  }
}

/* 登录卡片 - 玻璃态效果 */
.login-card {
  position: relative;
  width: 100%;
  max-width: 500px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  z-index: 1;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 系统标题区域 */
.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo-icon {
  display: inline-block;
  width: 80px;
  height: 80px;
  line-height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  color: white;
  margin-bottom: 15px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.title {
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 10px 0;
}

.subtitle {
  font-size: 14px;
  color: #999;
  margin: 5px 0;
}

/* 标签页样式 */
.login-tabs {
  margin-top: 20px;
}

/* 登录/注册表单 */
.login-form,
.register-form {
  margin-top: 30px;
}

/* 登录/注册按钮 */
.login-button,
.register-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.login-button:hover,
.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

/* 测试账号提示 */
.test-accounts {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 10px;
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

/* 底部版权信息 */
.footer {
  position: relative;
  margin-top: 30px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  z-index: 1;
}

/* 响应式设计 - 移动端适配 */
@media (max-width: 768px) {
  .login-card {
    padding: 30px 20px;
  }
  
  .title {
    font-size: 24px;
  }
  
  .circle {
    display: none;
  }
}
</style>

