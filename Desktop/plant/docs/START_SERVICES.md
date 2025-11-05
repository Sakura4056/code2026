# 启动服务指南

## 快速启动

### 方式1：使用一键重启脚本（推荐）

在项目根目录执行：
```bash
scripts/restart.bat
```

该脚本会自动：
1. 停止现有进程
2. 释放端口8080和5173
3. 启动后端服务
4. 启动前端服务

### 方式2：分别启动

#### 启动后端

```bash
cd plant-backend
start.bat
```

或手动执行：
```bash
cd plant-backend
mvn spring-boot:run
```

#### 启动前端

```bash
cd plant-frontend
start.bat
```

或手动执行：
```bash
cd plant-frontend
npm run dev
```

## 重要提示

### 环境变量配置

**后端启动前，请确保已设置必要的环境变量**：

```powershell
# Windows PowerShell
$env:DB_PASSWORD="your_database_password"
$env:MAIL_PASSWORD="your_email_auth_code"
$env:JWT_SECRET="your_jwt_secret_key"
$env:WEATHER_API_KEY="your_weather_api_key"
$env:AMAP_API_KEY="your_amap_api_key"
$env:OSS_ACCESS_KEY_ID="your_oss_key_id"
$env:OSS_ACCESS_KEY_SECRET="your_oss_key_secret"
```

或使用 CMD：
```cmd
set DB_PASSWORD=your_database_password
set MAIL_PASSWORD=your_email_auth_code
set JWT_SECRET=your_jwt_secret_key
set WEATHER_API_KEY=your_weather_api_key
set AMAP_API_KEY=your_amap_api_key
set OSS_ACCESS_KEY_ID=your_oss_key_id
set OSS_ACCESS_KEY_SECRET=your_oss_key_secret
```

详细说明请查看 `plant-backend/docs/CONFIG_GUIDE.md`

## 服务地址

- **后端API**: http://localhost:8080/api
- **前端界面**: http://localhost:5173
- **Swagger文档**: http://localhost:8080/api/swagger-ui.html

## 停止服务

### 方式1：关闭命令行窗口

直接关闭后端和前端启动的CMD窗口即可。

### 方式2：使用任务管理器

1. 打开任务管理器（Ctrl+Shift+Esc）
2. 找到 Java 进程（后端）和 Node 进程（前端）
3. 结束进程

### 方式3：使用命令行

```bash
# 停止Java进程（后端）
taskkill /F /IM java.exe

# 停止Node进程（前端）
taskkill /F /IM node.exe

# 或根据端口停止
netstat -ano | findstr ":8080"  # 查看后端PID
netstat -ano | findstr ":5173"  # 查看前端PID
taskkill /F /PID <PID>          # 停止指定PID
```

## 常见问题

### 1. 端口被占用

如果8080或5173端口被占用，使用以下命令释放：

```bash
# 查看端口占用
netstat -ano | findstr ":8080"
netstat -ano | findstr ":5173"

# 停止占用端口的进程
taskkill /F /PID <PID>
```

### 2. 后端启动失败

- 检查数据库是否启动
- 检查环境变量是否配置
- 查看日志错误信息

### 3. 前端启动失败

- 检查是否已安装依赖：`npm install`
- 检查Node.js版本（建议v16+）

### 4. 环境变量未生效

- 确保在启动前设置环境变量
- 或在同一个命令窗口中设置环境变量后启动
- 使用 `scripts/restart.bat` 脚本时，需要先设置环境变量

## 开发建议

1. **使用IDE启动**：推荐使用IntelliJ IDEA启动后端，使用VS Code启动前端
2. **热重载**：前端支持热重载，修改代码后自动刷新
3. **日志查看**：后端日志在控制台输出，前端日志在浏览器控制台
4. **调试**：后端可在IDE中设置断点调试，前端可在浏览器开发者工具中调试

