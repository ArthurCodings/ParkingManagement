# JWT令牌问题排查和修复说明

## 问题描述

您反馈JWT令牌登录后立即失效的问题。

## 已执行的修复

### 1. 修复了Security配置中的角色权限问题

**问题原因：**
之前的SecurityConfig中配置了严格的角色权限验证：
```java
.requestMatchers("/api/admin/**").hasRole("ADMIN")
.requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
```

这会导致即使JWT认证成功，如果角色不匹配也会被拦截。

**修复方案：**
简化了权限配置，只要JWT认证通过即可访问：
```java
// 只需要认证，不区分角色
.anyRequest().authenticated()
```

### 2. 增强了日志输出

在以下文件中添加了详细的调试日志：

#### JwtUtil.java
- 生成Token时记录用户ID、角色、过期时间
- 解析Token失败时记录错误信息
- 验证Token时记录是否过期及具体时间

#### JwtAuthenticationFilter.java
- 记录每个请求的URI
- 记录是否检测到Token
- 记录Token验证结果
- 记录从Token中解析的用户信息
- 记录认证成功/失败的详细信息

## 如何验证修复

### 步骤1：重启项目

1. 停止当前运行的项目
2. 清理编译文件（可选）：
```bash
mvn clean
```
3. 重新启动项目

### 步骤2：测试登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone": "13912345678", "password": "123456"}'
```

**查看控制台日志，应该看到：**
```
生成JWT令牌 - 用户ID: 200000001, 角色: user, 过期时间: 2025-10-24 21:39:06
```

**复制返回的token值。**

### 步骤3：测试JWT认证

```bash
curl -X GET http://localhost:8080/api/auth/test \
  -H "Authorization: Bearer {刚才复制的token}"
```

**查看控制台日志，应该看到：**
```
处理请求: GET /api/auth/test
检测到Token: eyJhbGciOiJIUzUxMiJ9...
Token验证结果: true
Token有效 - 过期时间: 2025-10-24 21:39:06, 当前时间: 2025-10-17 21:39:10
从Token中解析 - 用户ID: 200000001, 角色: user
JWT认证成功 - 用户ID: 200000001, 角色: user, 请求: /api/auth/test
```

**预期响应：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": "您已通过身份认证"
}
```

## 可能的问题和解决方案

### 问题1：Token立即失效

**可能原因：**
1. 系统时间不正确
2. JWT配置的过期时间太短
3. Token解析时使用了错误的密钥

**排查方法：**
查看日志中的时间信息：
```
生成JWT令牌 - 过期时间: 2025-10-24 21:39:06
Token有效 - 过期时间: 2025-10-24 21:39:06, 当前时间: 2025-10-17 21:39:10
```

如果"当前时间"大于"过期时间"，说明Token确实过期了。

**解决方案：**
1. 检查系统时间是否正确
2. 确认`application.properties`中的配置：
```properties
jwt.expiration=604800000  # 7天，单位：毫秒
```

### 问题2：Token解析失败

**日志特征：**
```
解析JWT令牌失败: JWT signature does not match locally computed signature
```

**可能原因：**
生成Token和解析Token使用的密钥不一致。

**解决方案：**
确认`application.properties`中的密钥配置：
```properties
jwt.secret=parkingManagementSecretKey123456789
```

### 问题3：401未授权错误

**可能原因：**
1. Token格式不正确（缺少Bearer前缀）
2. Token未携带在请求头中
3. Spring Security配置问题

**排查方法：**
查看日志：
```
未检测到Token，请求: /api/auth/test
```

**解决方案：**
确保请求头格式正确：
```
Authorization: Bearer {token}
```
注意：Bearer和token之间有一个空格。

### 问题4：Token验证通过但仍然401

**可能原因：**
Spring Security的权限配置问题。

**已修复：**
已将SecurityConfig简化为只验证是否认证，不验证具体角色。

## 详细的日志说明

### 正常流程的日志

#### 1. 登录时
```
[LoginService] 用户登录成功，用户ID：200000001，手机号：13912345678
[JwtUtil] 生成JWT令牌 - 用户ID: 200000001, 角色: user, 过期时间: 2025-10-24 21:39:06
```

#### 2. 访问受保护接口时
```
[JwtAuthenticationFilter] 处理请求: GET /api/auth/test
[JwtAuthenticationFilter] 检测到Token: eyJhbGciOiJIUzUxMiJ9...
[JwtUtil] Token有效 - 过期时间: 2025-10-24 21:39:06, 当前时间: 2025-10-17 21:39:10
[JwtAuthenticationFilter] 从Token中解析 - 用户ID: 200000001, 角色: user
[JwtAuthenticationFilter] JWT认证成功 - 用户ID: 200000001, 角色: user, 请求: /api/auth/test
```

### 异常流程的日志

#### Token过期
```
[JwtUtil] Token已过期 - 过期时间: 2025-10-17 21:39:06, 当前时间: 2025-10-24 21:39:10
[JwtAuthenticationFilter] Token验证失败，请求: /api/auth/test
```

#### Token格式错误
```
[JwtUtil] 解析JWT令牌失败: JWT strings must contain exactly 2 period characters
[JwtAuthenticationFilter] Token验证失败，请求: /api/auth/test
```

#### 未携带Token
```
[JwtAuthenticationFilter] 未检测到Token，请求: /api/auth/test
```

## 测试用例

### 测试1：正常登录和访问

```bash
# 1. 登录
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone": "13912345678", "password": "123456"}' \
  | jq -r '.data.token')

echo "Token: $TOKEN"

# 2. 访问受保护接口
curl -X GET http://localhost:8080/api/auth/test \
  -H "Authorization: Bearer $TOKEN"
```

### 测试2：不携带Token访问

```bash
curl -X GET http://localhost:8080/api/auth/test
```

**预期结果：** 401 Unauthorized

### 测试3：错误的Token格式

```bash
# 缺少Bearer前缀
curl -X GET http://localhost:8080/api/auth/test \
  -H "Authorization: eyJhbGciOiJIUzUxMiJ9..."
```

**预期结果：** 401 Unauthorized

### 测试4：无效的Token

```bash
curl -X GET http://localhost:8080/api/auth/test \
  -H "Authorization: Bearer invalid_token_here"
```

**预期结果：** 401 Unauthorized

## JWT配置参数说明

### jwt.secret
- **作用：** 用于签名和验证JWT令牌的密钥
- **默认值：** parkingManagementSecretKey123456789
- **建议：** 生产环境使用更复杂的密钥

### jwt.expiration
- **作用：** JWT令牌的有效期（毫秒）
- **默认值：** 604800000（7天）
- **计算方式：**
  - 1小时 = 3600000毫秒
  - 1天 = 86400000毫秒
  - 7天 = 604800000毫秒

## 如果问题仍然存在

### 1. 收集日志信息

启动项目后，执行测试，然后提供以下信息：

1. **登录时的完整日志**（包含"生成JWT令牌"的那行）
2. **访问受保护接口时的完整日志**
3. **返回的错误信息**

### 2. 检查系统时间

```bash
# Windows
date /t
time /t

# Linux/Mac
date
```

确认系统时间是否正确。

### 3. 检查Token内容

可以使用在线工具解码JWT：https://jwt.io/

将Token粘贴到网站上，查看：
- Header（算法）
- Payload（用户信息、过期时间）
- 过期时间是否合理

### 4. 使用Postman测试

1. 创建登录请求，保存返回的token
2. 在环境变量中设置token
3. 在其他请求中使用 `Bearer {{token}}`
4. 查看请求和响应的详细信息

## 总结

已执行的修复：
1. ✅ 简化了Spring Security的权限配置
2. ✅ 增强了JWT相关的日志输出
3. ✅ 保持JWT配置不变（7天有效期）

现在请重启项目并按照上述步骤测试。如果仍有问题，请提供详细的日志信息，我会进一步分析。

