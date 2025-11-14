# 停车场管理系统 - 登录认证模块开发文档

## 📋 项目概述

本文档说明了停车场管理系统前端登录认证模块的开发情况。该模块已完成开发，采用 Vue 3 + Element Plus + Pinia 技术栈，实现了用户登录、注册、JWT认证和RBAC角色权限管理。

## ✅ 已完成功能

### 1. 依赖安装
- ✅ Element Plus（UI组件库）
- ✅ Axios（HTTP请求库）
- ✅ Pinia（状态管理）
- ✅ Element Plus Icons（图标库）

### 2. 项目配置
- ✅ Vite代理配置（/api 代理到 localhost:8080）
- ✅ 路由配置（Vue Router）
- ✅ 全局样式配置（科技蓝调风格）

### 3. 核心功能
- ✅ 用户登录（手机号+密码）
- ✅ 用户注册（完整注册表单）
- ✅ JWT Token管理
- ✅ 角色权限控制（admin/user）
- ✅ 路由守卫（登录验证）
- ✅ 自动跳转（根据角色）

## 📁 项目结构

```
src/
├── api/                    # API接口模块
│   └── auth.js            # 认证相关API（登录、注册）
├── assets/                # 静态资源
├── components/            # 公共组件
├── router/                # 路由配置
│   └── index.js          # 路由定义和路由守卫
├── stores/                # Pinia状态管理
│   └── user.js           # 用户状态管理
├── styles/                # 全局样式
│   ├── variables.css     # CSS变量（主题色）
│   └── global.css        # 全局样式
├── utils/                 # 工具类
│   ├── auth.js           # Token管理工具
│   └── request.js        # Axios封装
├── views/                 # 页面组件
│   ├── login/            # 登录模块
│   │   └── LoginView.vue # 登录注册页面
│   ├── user/             # 普通用户模块
│   │   └── UserHomeView.vue
│   ├── admin/            # 管理员模块
│   │   └── AdminHomeView.vue
│   └── NotFoundView.vue  # 404页面
├── App.vue               # 根组件
└── main.js               # 入口文件
```

## 🎨 UI设计风格

### 科技蓝调风格 (Tech Blue)
- **主色调**: 深蓝色(#1a237e) + 科技蓝(#2196F3)
- **设计语言**: 扁平化 + 微渐变
- **特效**: 玻璃态效果(Glassmorphism)
- **动画**: 淡入、悬浮、渐变动画

### 主要特点
1. **登录页面**: 全屏渐变背景 + 玻璃态卡片 + 动画圆圈
2. **按钮**: 渐变色填充 + 悬浮效果
3. **表单**: 清晰的输入框 + 图标前缀
4. **响应式**: 支持移动端适配

## 🔧 核心功能说明

### 1. 用户登录

**文件**: `src/views/login/LoginView.vue`

**功能**:
- 手机号+密码登录
- 表单验证（手机号格式、密码非空）
- 登录成功后自动跳转（admin→管理后台，user→用户首页）
- 提供测试账号提示

**测试账号**:
- 管理员: 13800138000 / admin123
- 普通用户: 13912345678 / 123456

### 2. 用户注册

**功能**:
- 完整注册表单（手机号、密码、确认密码、姓名、身份证、性别、邮箱、车牌号）
- 前端表单验证（格式校验、两次密码一致性）
- 注册成功后自动登录并跳转

**验证规则**:
- 手机号: 11位，1开头
- 身份证: 18位，符合身份证号规则
- 车牌号: 符合中国车牌号格式（如：京A12345）
- 邮箱: 可选，如填写需符合邮箱格式

### 3. JWT Token管理

**文件**: `src/utils/auth.js`

**功能**:
- Token存储（localStorage）
- Token获取
- Token删除
- 登录状态检查

### 4. Axios封装

**文件**: `src/utils/request.js`

**功能**:
- 请求拦截器（自动添加Token：Bearer {token}）
- 响应拦截器（统一错误处理）
- Token过期自动跳转登录页
- 错误消息提示

### 5. 路由守卫

**文件**: `src/router/index.js`

**功能**:
- 登录验证（未登录自动跳转登录页）
- 角色权限验证（admin/user分离）
- 已登录用户访问登录页自动跳转首页
- 动态页面标题

**路由配置**:
```javascript
/ → 重定向到 /login
/login → 登录页面（不需要登录）
/user → 普通用户首页（需要user权限）
/admin → 管理员首页（需要admin权限）
```

### 6. 状态管理

**文件**: `src/stores/user.js`

**状态**:
- token: JWT令牌
- userId: 用户ID
- realName: 真实姓名
- phone: 手机号
- licensePlate: 车牌号
- balance: 账户余额
- role: 角色（admin/user）
- status: 状态（normal/frozen）

**方法**:
- userLogin(): 登录
- userRegister(): 注册
- logout(): 退出登录
- isAdmin(): 是否管理员
- isUser(): 是否普通用户
- isLoggedIn(): 是否已登录

## 🚀 启动说明

### 1. 安装依赖
```bash
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```

### 3. 访问地址
```
前端: http://localhost:5173
后端: http://localhost:8080
```

### 4. 注意事项
- 确保后端服务已启动（localhost:8080）
- 前端通过Vite代理访问后端API
- 所有API请求会自动加上 /api 前缀

## 📡 API接口说明

### 登录接口
```
POST /api/auth/login
Content-Type: application/json

请求体:
{
  "phone": "13912345678",
  "password": "123456"
}

响应:
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "userId": "200000001",
    "realName": "张三",
    "phone": "13912345678",
    "licensePlate": "京A12345",
    "balance": 500.00,
    "role": "user",
    "status": "normal"
  }
}
```

### 注册接口
```
POST /api/auth/register
Content-Type: application/json

请求体:
{
  "phone": "13900000001",
  "password": "123456",
  "confirmPassword": "123456",
  "realName": "测试用户",
  "idCard": "110101200001011234",
  "gender": "男",
  "email": "test@example.com",
  "licensePlate": "京A00001"
}

响应: 同登录接口（自动登录）
```

## 🎯 业务流程

### 登录流程
1. 用户输入手机号和密码
2. 前端验证表单格式
3. 发送登录请求到后端
4. 后端验证成功返回token和用户信息
5. 前端保存token到localStorage
6. 保存用户信息到Pinia store
7. 根据role跳转（admin→/admin，user→/user）

### 注册流程
1. 用户填写完整注册信息
2. 前端验证表单（格式、两次密码一致）
3. 发送注册请求到后端
4. 后端创建用户并返回token（自动登录）
5. 前端保存token和用户信息
6. 跳转到用户首页(/user)

### 权限验证流程
1. 路由跳转前触发beforeEach守卫
2. 检查路由meta.requiresAuth
3. 如需登录，检查token是否存在
4. 如需特定角色，检查role是否匹配
5. 验证通过放行，否则跳转登录或对应首页

## 🐛 错误处理

### 统一错误处理
- 所有错误都会通过ElMessage显示
- Token过期自动跳转登录页
- 权限不足自动跳转对应首页
- 网络错误友好提示

### 常见错误码
- 200: 成功
- 400: 参数错误
- 401: 未授权
- 1001: 用户不存在
- 1004: 密码错误
- 1005: 账户已冻结
- 2001: Token无效
- 2002: Token过期

## 📝 代码规范

### 注释规范
- 每个文件都有头部注释说明
- 重要函数都有JSDoc注释
- 复杂逻辑都有行内注释

### 命名规范
- 组件: PascalCase（如：LoginView.vue）
- 函数: camelCase（如：handleLogin）
- 常量: UPPER_CASE（如：TOKEN_KEY）
- CSS类: kebab-case（如：login-container）

## 🎓 适合专科学生的设计

### 简化设计
- 只有两种角色（admin/user）
- 明文密码（无加密）
- 简单的JWT认证（无刷新令牌）
- 直观的代码结构

### 学习友好
- 详细的代码注释
- 清晰的目录结构
- 标准的开发模式
- 完整的开发文档

## 🔐 安全说明

**注意**: 本项目为毕业设计项目，采用简化的安全策略：
- ⚠️ 密码明文存储（生产环境应加密）
- ⚠️ 简化的JWT（无刷新令牌机制）
- ⚠️ 基础的RBAC（仅两种角色）

## 📚 技术栈

- **Vue 3**: 渐进式JavaScript框架
- **Vue Router**: 官方路由管理器
- **Pinia**: 新一代状态管理库
- **Element Plus**: 基于Vue 3的组件库
- **Axios**: Promise based HTTP客户端
- **Vite**: 下一代前端构建工具

## 🎉 总结

登录认证模块已全部开发完成，包含：
- ✅ 完整的登录注册功能
- ✅ JWT Token管理
- ✅ 角色权限控制
- ✅ 路由守卫
- ✅ 科技蓝调UI风格
- ✅ 详细的代码注释
- ✅ 响应式设计

下一步可以继续开发其他业务模块（车位管理、停车管理、财务管理等）。

---

开发时间: 2025年10月
开发者: AI Assistant
项目: 停车场管理系统毕业设计

