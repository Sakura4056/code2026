# 运行指南

## 前置条件

1. **安装JDK 8+**
   ```bash
   java -version
   ```

2. **安装Maven**
   ```bash
   mvn -version
   ```

3. **启动MySQL数据库**
   - 确保MySQL服务已启动
   - 数据库名称：`plant_db`
   - 用户名：`root`
   - 密码：`123456`（根据application.yml配置）

4. **创建数据库**（如果未创建）
   ```sql
   CREATE DATABASE plant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

5. **执行数据库脚本**
   ```bash
   mysql -u root -p plant_db < src/main/resources/db/schema.sql
   ```

6. **启动Redis**（可选，如果未配置Redis会报错但可以忽略）

## 运行方式

### 方式1：使用Maven命令（推荐）
```bash
cd plant-backend
mvn spring-boot:run
```

### 方式2：使用打包后的Jar
```bash
cd plant-backend
mvn clean package -Dmaven.test.skip=true
java -jar target/plant-management-1.0.0.jar
```

### 方式3：使用IDE
- 直接运行 `PlantManagementApplication.java` 的main方法

### 方式4：Windows批处理文件
```bash
cd plant-backend
start.bat
```

## 验证启动

1. **检查端口**
   ```bash
   netstat -ano | findstr :8080
   ```

2. **访问健康检查**（如果配置了）
   ```
   http://localhost:8080/api/user/login
   ```

3. **查看日志**
   - 控制台会显示Spring Boot启动日志
   - 看到 "Started PlantManagementApplication" 表示启动成功

## 常见问题

1. **端口被占用**
   - 修改 `application.yml` 中的 `server.port`
   - 或关闭占用8080端口的程序

2. **数据库连接失败**
   - 检查MySQL服务是否启动
   - 检查用户名密码是否正确
   - 检查数据库是否存在

3. **Redis连接失败**
   - 如果不需要Redis，可以暂时注释相关配置
   - 或启动Redis服务

4. **配置属性警告**
   - 重新构建项目：`mvn clean compile`
   - IDE中刷新Maven项目

## API接口

应用启动后，API基础路径为：
```
http://localhost:8080/api
```

主要接口：
- 用户注册：`POST /api/user/register`
- 用户登录：`POST /api/user/login`
- 植物列表：`GET /api/plant/info/list`
- 等等...

