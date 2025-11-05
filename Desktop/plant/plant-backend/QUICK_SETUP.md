# 快速配置指南

## 数据库连接问题修复

如果遇到 `Access denied for user 'root'@'localhost' (using password: NO)` 错误，说明数据库密码环境变量未设置。

## 解决方案

### 方案1：设置环境变量（推荐）

#### Windows PowerShell
```powershell
$env:DB_PASSWORD="your_database_password"
$env:DB_USERNAME="root"
```

#### Windows CMD
```cmd
set DB_PASSWORD=your_database_password
set DB_USERNAME=root
```

然后启动后端应用：
```bash
cd plant-backend
start.bat
```

### 方案2：使用开发环境配置文件

1. 复制示例配置文件：
```bash
cd plant-backend/src/main/resources
copy application-dev.yml.example application-dev.yml
```

2. 编辑 `application-dev.yml`，填入实际密码：
```yaml
spring:
  datasource:
    username: root
    password: your_database_password
```

3. 启动时指定 profile：
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 方案3：临时修改 application.yml（仅开发环境）

**注意：此方法不安全，仅用于本地开发测试**

修改 `application.yml`：
```yaml
spring:
  datasource:
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:123456}  # 临时设置默认密码
```

## 必需的环境变量

### 数据库
- `DB_USERNAME` - 数据库用户名（默认：root）
- `DB_PASSWORD` - 数据库密码（必需）

### 其他（可选）
- `JWT_SECRET` - JWT密钥
- `MAIL_HOST` - 邮件服务器
- `MAIL_PASSWORD` - 邮件授权码
- `WEATHER_API_KEY` - 天气API密钥
- `AMAP_API_KEY` - 高德地图API密钥

## 验证配置

启动应用后，检查日志：
- ✅ 看到 "Started PlantManagementApplication" 表示成功
- ❌ 看到 "Access denied" 表示密码错误或未设置

