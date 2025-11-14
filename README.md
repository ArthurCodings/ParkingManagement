# 🚗 停车场管理系统

一个基于Vue 3 + Spring Boot的现代化停车场管理系统，专为毕业设计项目打造，采用前后端分离架构，界面美观，功能完善。

## ✨ 项目特色

- **现代化技术栈**：Vue 3 + Element Plus + Pinia + Vite
- **响应式设计**：完美适配PC端和移动端
- **权限管理**：基于RBAC的角色权限控制（管理员/用户）
- **简洁实用**：专注于停车场核心业务流程
- **教育友好**：代码规范，注释详细，易于理解和扩展

## 🎯 核心功能

### 已完成 ✅
- **用户认证模块**
  - 用户注册/登录
  - JWT Token认证
  - 角色权限控制
  - 响应式登录界面

### 待开发 📝
- **用户管理**：个人信息、密码修改、充值记录
- **车位管理**：车位列表、状态管理、预约功能
- **停车管理**：停车记录、费用计算、离场处理
- **财务管理**：账户充值、消费记录、统计报表
- **系统管理**：用户管理、公告发布、系统配置

## 🛠️ 技术栈

### 前端
- **框架**：Vue 3.2.38 (Composition API)
- **UI库**：Element Plus 2.11.5
- **状态管理**：Pinia 3.0.3
- **路由**：Vue Router 4.1.5
- **HTTP客户端**：Axios 1.12.2
- **构建工具**：Vite 3.0.9

### 后端
- **框架**：Spring Boot 2.7.x
- **数据库**：MySQL 8.0
- **ORM**：MyBatis Plus
- **安全**：Spring Security + JWT
- **文档**：Swagger/OpenAPI 3.0

## 📁 项目结构

```
ParkingManagement/
├── ParkingManagement-vue/          # 前端项目
│   ├── src/
│   │   ├── api/                    # API接口层
│   │   │   └── auth.js            # 认证相关API
│   │   ├── assets/                 # 静态资源
│   │   ├── components/             # 公共组件
│   │   ├── router/                 # 路由配置
│   │   │   └── index.js           # 路由定义+守卫
│   │   ├── stores/                 # Pinia状态管理
│   │   │   └── user.js            # 用户状态
│   │   ├── styles/                 # 全局样式
│   │   │   ├── variables.css      # CSS变量
│   │   │   └── global.css         # 全局样式
│   │   ├── utils/                  # 工具类
│   │   │   ├── auth.js            # Token管理
│   │   │   └── request.js         # Axios封装
│   │   ├── views/                  # 页面组件
│   │   │   ├── login/             # 登录模块
│   │   │   ├── user/              # 用户模块
│   │   │   ├── admin/             # 管理员模块
│   │   │   └── NotFoundView.vue   # 404页面
│   │   ├── App.vue                 # 根组件
│   │   └── main.js                 # 入口文件
│   ├── public/                     # 公共资源
│   ├── vite.config.js             # Vite配置
│   └── package.json               # 依赖配置
├── ParkingManagement/              # 后端项目
│   ├── src/main/java              # Java源代码
│   ├── src/main/resources         # 配置文件
│   └── pom.xml                    # Maven配置
├── docs/                          # 项目文档
├── README.md                      # 项目说明
└── CLAUDE.md                      # Claude配置
```

## 🚀 快速开始

### 环境要求
- **Node.js**: v16+ (推荐v18)
- **Java**: JDK 8+
- **MySQL**: 8.0+
- **Maven**: 3.6+

### 1. 克隆项目
```bash
git clone https://github.com/yourusername/ParkingManagement.git
cd ParkingManagement
```

### 2. 启动后端
```bash
cd ParkingManagement
# 导入数据库脚本 (docs/parking.sql)
mysql -u root -p < docs/parking.sql

# 启动后端服务
mvn spring-boot:run
# 后端服务将运行在 http://localhost:8081
```

### 3. 启动前端
```bash
cd ParkingManagement-vue
npm install
npm run dev
# 前端服务将运行在 http://localhost:5174
```

### 4. 访问系统
- **前端地址**: http://localhost:5174
- **后端地址**: http://localhost:8081
- **API文档**: http://localhost:8081/swagger-ui.html

### 5. 测试账号
- **管理员**: 13800138000 / admin123
- **普通用户**: 13912345678 / 123456

## 🔧 配置说明

### 前端配置 (vite.config.js)
```javascript
server: {
  port: 5174,
  proxy: {
    '/api': {
      target: 'http://localhost:8081',
      changeOrigin: true
    }
  }
}
```

### 后端配置 (application.yml)
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/parking?useSSL=false&serverTimezone=UTC
    username: root
    password: yourpassword
```

## 🎨 界面预览

### 登录页面
- 现代化玻璃态设计
- 响应式布局
- 动画效果
- 测试账号提示

### 用户首页
- 个人信息展示
- 账户余额显示
- 快捷功能入口

### 管理员首页
- 数据概览面板
- 管理功能导航
- 系统状态监控

## 📊 数据库设计

### 核心表结构
- **用户表** (users) - 用户基本信息
- **角色表** (roles) - 角色权限定义
- **车位表** (parking_spaces) - 车位信息管理
- **停车记录表** (parking_records) - 停车历史记录
- **充值记录表** (recharge_records) - 财务流水

## 🧪 开发规范

### 前端规范
- 使用Vue 3 Composition API
- 组件命名：PascalCase
- 文件命名：camelCase
- 样式：BEM命名规范

### 后端规范
- RESTful API设计
- 统一返回格式
- 异常处理机制
- 日志记录规范

## 📝 API文档

### 认证相关
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/info` - 获取用户信息

### 用户管理
- `GET /api/user/profile` - 个人资料
- `PUT /api/user/profile` - 更新资料
- `POST /api/user/recharge` - 账户充值

### 车位管理
- `GET /api/parking/spaces` - 车位列表
- `GET /api/parking/spaces/{id}` - 车位详情
- `POST /api/parking/reserve` - 预约车位

完整API文档请访问：http://localhost:8081/swagger-ui.html

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 👨‍💻 作者

- **项目**: 停车场管理系统
- **用途**: 毕业设计项目
- **时间**: 2025年
- **联系**: [your-email@example.com](mailto:your-email@example.com)

## 🙏 致谢

- [Vue.js](https://vuejs.org/) - 渐进式JavaScript框架
- [Element Plus](https://element-plus.org/) - 基于Vue 3的组件库
- [Spring Boot](https://spring.io/projects/spring-boot) - 快速构建Spring应用
- [MyBatis Plus](https://baomidou.com/) - MyBatis增强工具

---

**⭐ 如果这个项目对你有帮助，请给个Star！**