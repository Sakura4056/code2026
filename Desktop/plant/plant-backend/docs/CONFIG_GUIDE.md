# 配置指南

## 安全说明

**重要**：配置文件中的敏感信息（密码、密钥等）已使用环境变量占位符替换，请通过环境变量配置实际值。

## 配置方式

### 方式1：使用环境变量（推荐）

#### Windows（PowerShell）
```powershell
# 设置环境变量
$env:DB_PASSWORD="your_password"
$env:MAIL_PASSWORD="your_email_auth_code"
$env:JWT_SECRET="your_jwt_secret"
# ... 其他环境变量

# 启动应用
mvn spring-boot:run
```

#### Windows（CMD）
```cmd
set DB_PASSWORD=your_password
set MAIL_PASSWORD=your_email_auth_code
set JWT_SECRET=your_jwt_secret
mvn spring-boot:run
```

#### Linux/Mac
```bash
export DB_PASSWORD="your_password"
export MAIL_PASSWORD="your_email_auth_code"
export JWT_SECRET="your_jwt_secret"
mvn spring-boot:run
```

### 方式2：使用 .env 文件（需要额外工具）

可以使用 `spring-dotenv` 等工具支持 `.env` 文件，但需要添加依赖。

### 方式3：使用 application-dev.yml（开发环境）

1. 复制 `application-dev.yml.example` 为 `application-dev.yml`
2. 在 `application-dev.yml` 中填入实际配置值
3. 启动时使用 `--spring.profiles.active=dev`

**注意**：`application-dev.yml` 应添加到 `.gitignore` 中，不要提交到代码仓库。

## 必需的环境变量

### 数据库
- `DB_USERNAME` - 数据库用户名（默认：root）
- `DB_PASSWORD` - 数据库密码

### JWT
- `JWT_SECRET` - JWT密钥（至少64字符）

### 邮件（如果需要邮件功能）
- `MAIL_HOST` - SMTP服务器地址
- `MAIL_PORT` - SMTP端口（默认：587）
- `MAIL_USERNAME` - 发件人邮箱
- `MAIL_PASSWORD` - 邮箱授权码

### 阿里云OSS（如果需要图片上传）
- `OSS_ENDPOINT` - OSS端点
- `OSS_ACCESS_KEY_ID` - Access Key ID
- `OSS_ACCESS_KEY_SECRET` - Access Key Secret
- `OSS_BUCKET_NAME` - Bucket名称

### 第三方API
- `WEATHER_API_KEY` - 和风天气API密钥
- `AMAP_API_KEY` - 高德地图API密钥

## 可选的环境变量

- `REDIS_HOST` - Redis主机（默认：localhost）
- `REDIS_PORT` - Redis端口（默认：6379）
- `REDIS_PASSWORD` - Redis密码（可选）
- `WEATHER_API_BASE_URL` - 和风天气API基础URL（默认：https://devapi.qweather.com/v7）

## 快速启动脚本示例

### Windows（start.bat）
```batch
@echo off
set DB_PASSWORD=your_password
set MAIL_PASSWORD=your_email_auth_code
set JWT_SECRET=your_jwt_secret
set WEATHER_API_KEY=your_weather_key
set AMAP_API_KEY=your_amap_key
mvn spring-boot:run
```

### Linux/Mac（start.sh）
```bash
#!/bin/bash
export DB_PASSWORD="your_password"
export MAIL_PASSWORD="your_email_auth_code"
export JWT_SECRET="your_jwt_secret"
export WEATHER_API_KEY="your_weather_key"
export AMAP_API_KEY="your_amap_key"
mvn spring-boot:run
```

## 生产环境建议

1. **使用配置中心**：如 Spring Cloud Config、Nacos、Apollo 等
2. **使用密钥管理服务**：如 AWS Secrets Manager、Azure Key Vault、阿里云KMS等
3. **使用容器环境变量**：如 Docker、Kubernetes 的 secrets
4. **定期轮换密钥**：定期更换密码和密钥
5. **权限控制**：限制配置文件访问权限

## 检查清单

- [ ] 所有敏感信息已从配置文件中移除
- [ ] 环境变量已正确设置
- [ ] `.gitignore` 已包含敏感配置文件
- [ ] 生产环境密钥已更换
- [ ] 数据库密码已更改
- [ ] API密钥已更新

