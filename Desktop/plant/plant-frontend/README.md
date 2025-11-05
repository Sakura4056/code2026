# 植物养护管理系统 - 前端

## 快速开始

### 安装依赖
```bash
npm install
```

### 启动开发服务器
```bash
npm run dev
```

应用将在 `http://localhost:3000` 启动

## 测试账号

**系统没有默认账号，需要先注册！**

### 方式1：通过注册页面创建账号
1. 访问登录页面：`http://localhost:3000/login`
2. 点击"注册"按钮
3. 填写信息：
   - 用户名：任意（如：admin、test、user01）
   - 密码：任意（建议：123456）
   - 手机号：可选
   - 昵称：可选

### 方式2：使用API直接注册
```bash
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "password": "123456",
    "nickname": "测试用户"
  }'
```

### 方式3：使用测试账号（需要先执行SQL脚本）

如果后端已执行了 `init_test_user.sql` 脚本，可以使用以下测试账号：

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | 123456 | 管理员账号 |
| test | 123456 | 测试账号 |
| user01 | 123456 | 普通用户 |

**注意**：如果SQL脚本中的BCrypt密码不正确，请先通过注册接口创建账号。

## 功能说明

### 登录页面
- 路径：`/login`
- 功能：用户登录
- 注册：点击"注册"按钮跳转到注册页面

### 注册页面
- 路径：`/register`
- 功能：新用户注册

### 首页
- 路径：`/home`
- 功能：显示天气信息、我的植物概览、植物信息库概览

### 植物信息库
- 路径：`/plant-list`
- 功能：浏览植物信息，可以添加到"我的植物"

### 我的植物
- 路径：`/my-plants`
- 功能：管理个人养护的植物

### 植物详情
- 路径：`/plant-detail/:id`
- 功能：查看植物详情、养护计划、养护记录、成长相册

## 开发说明

### 技术栈
- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios

### 项目结构
```
src/
├── views/          # 页面组件
├── router/         # 路由配置
├── stores/         # 状态管理
├── utils/          # 工具类
└── App.vue         # 根组件
```

### API配置
- 后端API地址：`http://localhost:8080/api`
- 在 `vite.config.js` 中配置了代理

## 常见问题

1. **登录失败**
   - 检查后端是否启动
   - 检查用户名密码是否正确
   - 查看浏览器控制台错误信息

2. **无法访问API**
   - 检查后端服务是否运行在8080端口
   - 检查 `vite.config.js` 中的代理配置

3. **页面空白**
   - 检查浏览器控制台是否有错误
   - 确认依赖已正确安装

