# 🚗 停车场管理系统 - 前端项目

## 项目简介

这是一个基于 **Vue 3 + Element Plus** 的停车场管理系统前端项目，采用现代化的前端开发技术栈，实现了完整的用户认证、角色权限管理等功能。

**UI风格**: 科技蓝调风格（Tech Blue）  
**设计理念**: 简洁、实用、易于理解  
**目标用户**: 专科毕业设计项目

---

## ✨ 技术栈

- **框架**: Vue 3.2.38 (Composition API)
- **UI库**: Element Plus 2.11.5
- **路由**: Vue Router 4.1.5
- **状态管理**: Pinia 3.0.3
- **HTTP客户端**: Axios 1.12.2
- **构建工具**: Vite 3.0.9
- **图标**: Element Plus Icons

---

## 📦 已完成模块

### ✅ 登录认证模块（已完成）

**功能清单**:
- [x] 用户登录（手机号+密码）
- [x] 用户注册（完整表单验证）
- [x] JWT Token自动管理
- [x] 登录状态持久化
- [x] 角色权限控制（admin/user）
- [x] 路由守卫（自动拦截未登录请求）
- [x] 退出登录
- [x] 响应式设计（支持移动端）

**测试账号**:
- 管理员: `13800138000` / `admin123`
- 普通用户: `13912345678` / `123456`

---

## 📂 项目结构

```
ParkingManagement-vue/
├── src/
│   ├── api/                      # API接口层
│   │   └── auth.js              # 认证相关API
│   ├── assets/                   # 静态资源
│   ├── components/               # 公共组件
│   ├── router/                   # 路由配置
│   │   └── index.js             # 路由定义+守卫
│   ├── stores/                   # Pinia状态管理
│   │   └── user.js              # 用户状态
│   ├── styles/                   # 全局样式
│   │   ├── variables.css        # CSS变量
│   │   └── global.css           # 全局样式
│   ├── utils/                    # 工具类
│   │   ├── auth.js              # Token管理
│   │   └── request.js           # Axios封装
│   ├── views/                    # 页面组件
│   │   ├── login/               # 登录模块
│   │   │   └── LoginView.vue    # 登录注册页
│   │   ├── user/                # 普通用户模块
│   │   │   └── UserHomeView.vue # 用户首页
│   │   ├── admin/               # 管理员模块
│   │   │   └── AdminHomeView.vue # 管理后台
│   │   └── NotFoundView.vue     # 404页面
│   ├── App.vue                   # 根组件
│   └── main.js                   # 入口文件
├── public/                       # 公共资源
├── vite.config.js               # Vite配置
├── package.json                 # 依赖配置
├── README.md                    # 本文档
├── QUICK_START.md               # 快速开始指南
├── LOGIN_MODULE_README.md       # 登录模块详细文档
└── 前端登录模块开发总结.md      # 开发总结
```

---

## 🚀 快速开始

### 1. 安装依赖（已完成）
```bash
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```

### 3. 访问应用
```
前端地址: http://localhost:5173
后端地址: http://localhost:8080
```

### 4. 使用测试账号登录
- 管理员: `13800138000` / `admin123`
- 普通用户: `13912345678` / `123456`

详细说明请查看 **[QUICK_START.md](./QUICK_START.md)**

---

## 📖 文档导航

| 文档名称 | 说明 | 适合人群 |
|---------|------|---------|
| [README.md](./README.md) | 项目概览（本文档） | 所有人 |
| [QUICK_START.md](./QUICK_START.md) | 快速开始指南 | 测试人员 |
| [LOGIN_MODULE_README.md](./LOGIN_MODULE_README.md) | 登录模块详细文档 | 开发人员 |
| [前端登录模块开发总结.md](./前端登录模块开发总结.md) | 开发总结报告 | 项目管理 |

---

## 🎨 UI预览

### 登录页面
- 全屏渐变背景（紫色系）
- 玻璃态登录卡片
- 动画圆圈装饰
- 登录/注册标签切换
- 测试账号提示

### 用户首页
- 用户信息展示
- 账户余额显示
- 退出登录功能

### 管理员首页
- 管理员信息展示
- 管理功能入口（待开发）

---

## 🔐 安全特性

1. **JWT认证**
   - Token自动管理
   - 自动添加到请求头（Bearer格式）
   - Token过期自动跳转

2. **路由守卫**
   - 未登录自动拦截
   - 角色权限验证
   - 防止越权访问

3. **表单验证**
   - 手机号格式验证
   - 身份证号验证
   - 车牌号格式验证
   - 密码一致性验证

---

## 🌐 API接口

### 后端地址
```
http://localhost:8080/api
```

### 代理配置
前端通过Vite代理访问后端：
```javascript
/api → http://localhost:8080/api
```

### 已对接接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/test` - Token验证测试

详细接口文档请参考: `parking-auth-api.json`

---

## 📝 开发规范

### 代码规范
- 使用ES6+语法
- 使用Vue 3 Composition API
- 使用setup语法糖
- 遵循Vue官方风格指南

### 命名规范
- 组件文件: PascalCase（LoginView.vue）
- 普通文件: camelCase（auth.js）
- 常量: UPPER_CASE（TOKEN_KEY）
- CSS类: kebab-case（login-container）

### 注释规范
- 每个文件都有头部说明
- 重要函数都有注释
- 复杂逻辑都有说明

---

## 🔧 配置说明

### Vite配置（vite.config.js）
```javascript
{
  server: {
    port: 5173,              // 前端端口
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // 后端地址
        changeOrigin: true
      }
    }
  }
}
```

### Element Plus配置
- 已注册所有图标组件
- 语言设置为中文
- 全局样式已引入

---

## 🎯 下一步开发计划

### 用户模块
- [ ] 个人信息管理
- [ ] 密码修改
- [ ] 充值记录查看
- [ ] 停车记录查看

### 车位模块
- [ ] 车位列表查看
- [ ] 车位状态筛选
- [ ] 车位详情

### 停车模块
- [ ] 立即停车
- [ ] 停车中管理
- [ ] 续费功能
- [ ] 离场功能

### 财务模块
- [ ] 账户充值
- [ ] 充值记录
- [ ] 消费统计

### 管理员模块
- [ ] 数据概览
- [ ] 用户管理
- [ ] 车位管理
- [ ] 停车管理
- [ ] 财务管理
- [ ] 系统公告

---

## 🐛 常见问题

### Q1: 启动报错？
**A**: 确保已执行 `npm install` 安装依赖

### Q2: 无法访问后端？
**A**: 确保后端服务已启动在 `localhost:8080`

### Q3: 登录失败？
**A**: 检查测试账号是否正确，或查看浏览器控制台错误信息

### Q4: 页面样式异常？
**A**: 清除浏览器缓存，刷新页面

更多问题请查看 [QUICK_START.md](./QUICK_START.md)

---

## 📊 项目进度

| 模块 | 状态 | 完成度 |
|-----|------|-------|
| 登录认证 | ✅ 已完成 | 100% |
| 用户模块 | 📝 待开发 | 0% |
| 车位模块 | 📝 待开发 | 0% |
| 停车模块 | 📝 待开发 | 0% |
| 财务模块 | 📝 待开发 | 0% |
| 管理员模块 | 📝 待开发 | 0% |

---

## 👨‍💻 开发环境

- **Node.js**: v16+ (推荐v18)
- **npm**: v7+
- **浏览器**: Chrome/Edge/Firefox 最新版
- **编辑器**: VS Code (推荐)
- **插件**: Volar, Vue Devtools

---

## 📄 许可证

本项目为毕业设计项目，仅供学习使用。

---

## 📞 技术支持

如有问题，请查看文档或检查：
1. 浏览器控制台（F12）
2. Network标签（查看API请求）
3. Console标签（查看错误日志）
4. Vue Devtools（查看组件状态）

---

## 🎉 特别说明

### 专科学生友好
- ✅ 代码结构清晰
- ✅ 注释详细完整
- ✅ 文档齐全
- ✅ 易于理解和扩展

### 简化设计
- 只有两种角色（admin/user）
- 明文密码（无加密）
- 简单的JWT认证
- 基础的RBAC权限

### 科技蓝调UI
- 现代化设计
- 玻璃态效果
- 流畅动画
- 响应式布局

---

**开发时间**: 2025年10月  
**当前版本**: v1.0.0  
**项目状态**: 登录模块已完成，其他模块待开发  

祝你项目顺利！🎊
