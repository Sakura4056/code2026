# 部署指南

本文档提供项目的部署说明和常见问题解决方案。

## 目录

- [环境要求](#环境要求)
- [数据库配置](#数据库配置)
- [后端配置](#后端配置)
- [前端配置](#前端配置)
- [启动服务](#启动服务)
- [常见问题](#常见问题)
- [生产环境部署](#生产环境部署)

## 环境要求

- JDK 8+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+ 或 8.0+
- Redis（可选）

## 数据库配置

### 新建数据库

```bash
cd plant-backend/src/main/resources/db
mysql -u root -p < schema.sql
```

### 升级已有数据库

```bash
cd plant-backend/src/main/resources/db
mysql -u root -p plant_db < schema_migrations.sql
```

详细说明请查看：[数据库文档](../plant-backend/src/main/resources/db/README.md)

### 数据库更新说明

#### 更新内容

**第一部分：基础功能迁移**
- ✅ 为 `t_user` 表添加 `email` 字段和索引
- ✅ 为 `t_user` 表添加 `role` 字段（用户角色）
- ✅ 更新 `t_user.phone` 字段注释
- ✅ 创建 `t_user_setting` 表（用户设置）
- ✅ 为 `t_plant_info` 表添加审核相关字段（status、submit_user_id、audit_user_id、audit_time、audit_reason）
- ✅ 添加相关索引

**第二部分：自定义邮箱功能迁移**
- ✅ 为 `t_user_setting` 表添加自定义邮箱配置字段
  - `custom_email_enabled` - 是否启用自定义邮箱
  - `custom_smtp_host` - SMTP服务器地址
  - `custom_smtp_port` - SMTP端口
  - `custom_email_username` - 发件人邮箱账号
  - `custom_email_password` - 邮箱授权码（加密存储）

**第三部分：通知功能更新**
- ✅ 更新 `t_care_plan.remind_way` 字段：
  - 将所有 "APP消息" 和 "短信" 更新为 "邮件"
  - 更新默认值为 "邮件"
  - 更新注释为"提醒方式（仅支持邮件）"

#### 执行方式

**方式1：使用 MySQL 命令行（推荐）**
```bash
cd plant-backend/src/main/resources/db
mysql -u root -p plant_db < schema_migrations.sql
```

**方式2：使用 MySQL 客户端**
```sql
USE plant_db;
SOURCE schema_migrations.sql;
```

#### 验证更新

执行后可通过以下SQL验证：
```sql
-- 检查用户表字段
DESC t_user;
-- 应该能看到 email 和 role 字段

-- 检查用户设置表
DESC t_user_setting;
-- 应该能看到自定义邮箱相关字段

-- 检查植物信息表
DESC t_plant_info;
-- 应该能看到审核相关字段

-- 检查养护计划表
DESC t_care_plan;
-- remind_way 默认值应该是 '邮件'
```

### 数据库连接问题

#### 问题：`Access denied for user 'root'@'localhost' (using password: NO)`

**原因**：环境变量 `DB_PASSWORD` 未设置，导致密码为空

**解决方案**：

1. **方式1：使用环境变量（推荐）**
   ```bash
   # Windows PowerShell
   $env:DB_PASSWORD="your_password"
   $env:MAIL_PASSWORD="your_mail_password"
   $env:JWT_SECRET="your_jwt_secret"
   cd plant-backend
   mvn spring-boot:run
   ```

2. **方式2：创建配置文件**
   - 复制 `application.yml.example` 为 `application.yml`
   - 填写实际的配置值

3. **方式3：使用 IDE 配置**
   - 在 IDE 中配置环境变量
   - 运行 Spring Boot 应用

详细说明请查看：[配置指南](../plant-backend/docs/CONFIG_GUIDE.md)

## 后端配置

### 环境变量配置

后端启动前需要配置以下环境变量：

- `DB_PASSWORD` - 数据库密码
- `MAIL_PASSWORD` - 邮件服务密码（如果使用邮件功能）
- `JWT_SECRET` - JWT 密钥（生产环境必须修改）
- `OSS_ACCESS_KEY_ID` - 阿里云 OSS AccessKey ID（如果使用 OSS）
- `OSS_ACCESS_KEY_SECRET` - 阿里云 OSS AccessKey Secret（如果使用 OSS）
- `WEATHER_API_KEY` - 和风天气 API Key（如果使用天气功能）
- `AMAP_API_KEY` - 高德地图 API Key（如果使用地图功能）

### 配置文件

1. 复制示例配置文件：
   ```bash
   cd plant-backend/src/main/resources
   cp application.yml.example application.yml
   ```

2. 编辑 `application.yml`，填写实际配置值

详细说明请查看：[配置指南](../plant-backend/docs/CONFIG_GUIDE.md)

### 启动后端

```bash
cd plant-backend
mvn spring-boot:run
```

或者使用 IDE 运行 `PlantManagementApplication.java`

## 前端配置

### 安装依赖

```bash
cd plant-frontend
npm install
```

### 启动前端

```bash
cd plant-frontend
npm run dev
```

前端默认运行在 `http://localhost:5173`

## 启动服务

### 方式1：分别启动（推荐）

**后端**:
```bash
cd plant-backend
mvn spring-boot:run
```

**前端**:
```bash
cd plant-frontend
npm run dev
```

### 方式2：使用 IDE

- 后端：在 IDE 中运行 `PlantManagementApplication.java`
- 前端：在 IDE 中运行 `npm run dev`

## 常见问题

### 1. 数据库连接失败

**问题**：`Access denied for user 'root'@'localhost'`

**解决**：
- 检查环境变量 `DB_PASSWORD` 是否设置
- 检查数据库用户名和密码是否正确
- 检查数据库是否已创建

### 2. 邮件发送失败

**问题**：邮件发送失败

**解决**：
- 检查 `MAIL_PASSWORD` 环境变量是否设置
- 检查邮件服务配置是否正确
- 检查网络连接

### 3. 端口被占用

**问题**：`Port 8080 is already in use`

**解决**：
- 修改 `application.yml` 中的端口号
- 或者停止占用端口的进程

### 4. 前端无法连接后端

**问题**：前端请求后端接口失败

**解决**：
- 检查后端是否启动
- 检查后端端口是否正确
- 检查 `vite.config.js` 中的代理配置

### 5. 数据库迁移失败

**问题**：执行迁移脚本时出错

**解决**：
- 检查数据库是否存在
- 检查用户权限
- 查看错误信息，确认具体问题

## 生产环境部署

### 服务器要求
- CPU: 2核以上
- 内存: 4GB以上
- 操作系统: CentOS 7.9 / Ubuntu 20.04
- 磁盘: 20GB以上

### 后端部署

1. **打包应用**：
   ```bash
   cd plant-backend
   mvn clean package -Dmaven.test.skip=true
   ```

2. **运行 JAR 文件**：
   ```bash
   java -jar target/plant-management-1.0.0.jar
   ```

3. **使用环境变量配置**：
   ```bash
   export DB_PASSWORD="your_password"
   export MAIL_PASSWORD="your_mail_password"
   java -jar target/plant-management-1.0.0.jar
   ```

4. **创建Systemd服务**（可选）：
   创建 `/etc/systemd/system/plant-backend.service`：
   ```ini
   [Unit]
   Description=Plant Management Backend Service
   After=network.target mysql.service redis.service

   [Service]
   Type=simple
   User=root
   WorkingDirectory=/opt/plant-backend
   ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m /opt/plant-backend/plant-management-1.0.0.jar
   Restart=always
   RestartSec=10
   StandardOutput=journal
   StandardError=journal

   [Install]
   WantedBy=multi-user.target
   ```

### 前端部署

1. **构建生产版本**：
   ```bash
   cd plant-frontend
   npm run build
   ```

2. **部署 `dist` 目录到 Web 服务器（如 Nginx）**

3. **配置Nginx**：
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       
       root /opt/plant-frontend;
       index index.html;
       
       # 前端静态资源
       location / {
           try_files $uri $uri/ /index.html;
       }
       
       # 后端API代理
       location /api {
           proxy_pass http://localhost:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
           proxy_set_header X-Forwarded-Proto $scheme;
       }
   }
   ```

### 安全建议

1. **生产环境必须修改 JWT 密钥**
2. **使用强密码**
3. **配置 HTTPS**
4. **定期备份数据库**
5. **使用环境变量管理敏感信息**
6. **配置防火墙**：只开放必要端口
7. **定期更新**：及时更新系统和依赖包
8. **监控日志**：定期查看日志，发现异常及时处理

### 监控与维护

#### 日志查看
```bash
# 后端日志（如果使用Systemd）
sudo journalctl -u plant-backend -f

# Nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

#### 性能监控
```bash
# 查看Java进程
ps aux | grep java

# 查看内存使用
free -h

# 查看磁盘使用
df -h
```

#### 备份数据库
```bash
# 创建备份脚本
mysqldump -u root -p plant_db > backup_$(date +%Y%m%d).sql
```

## 相关文档

- [配置指南](../plant-backend/docs/CONFIG_GUIDE.md)
- [数据库文档](../plant-backend/src/main/resources/db/README.md)
- [项目总结](../PROJECT_SUMMARY.md)
