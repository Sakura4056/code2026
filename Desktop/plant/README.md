# 植物养护管理系统

一个基于 Spring Boot + Vue 3 的植物养护管理系统，帮助用户管理植物、制定养护计划、记录成长历程。

![Java](https://img.shields.io/badge/Java-8+-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-blue)

## 项目结构

```
plant/
├── docs/                    # 项目文档
├── scripts/                 # 脚本文件
├── plant-backend/          # 后端项目（Spring Boot）
└── plant-frontend/         # 前端项目（Vue 3）
```

详细结构说明请查看 [PROJECT_STRUCTURE.md](./PROJECT_STRUCTURE.md)

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+ 或 8.0+
- Redis（可选）

### 数据库初始化

```bash
cd plant-backend/src/main/resources/db
mysql -u root -p < schema.sql
```

详细说明请查看 [数据库文档](./plant-backend/src/main/resources/db/README.md)

### 配置环境变量

后端启动前需要配置环境变量，详细说明请查看：
- [后端配置指南](./plant-backend/docs/CONFIG_GUIDE.md)

### 启动服务

#### 方式1：分别启动（推荐）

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

详细说明请查看 [部署指南](./docs/DEPLOYMENT.md#启动服务)

## 功能特性

- 🌱 植物信息库管理
- 📅 智能养护计划
- 📝 养护记录追踪
- 📷 成长相册
- 🌤️ 天气联动
- 📊 数据统计
- 🔔 邮件提醒
- 📧 自定义邮箱配置

## 技术栈

### 后端
- Spring Boot 2.7
- MyBatis Plus 3.5.3
- MySQL 8.0
- Redis（可选）
- JWT认证
- 阿里云OSS

### 前端
- Vue 3
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts

## 文档

### 主要文档
- [项目总结](./PROJECT_SUMMARY.md) - 项目整体介绍
- [项目结构](./PROJECT_STRUCTURE.md) - 详细项目结构说明
- [文档目录](./docs/README.md) - 完整文档索引

### 功能文档
- [功能特性](./docs/FEATURES.md) - 系统功能说明（核心功能、邮件提醒、自定义邮箱、编辑功能、前端功能）

### 部署文档
- [部署指南](./docs/DEPLOYMENT.md) - 部署和配置说明（环境配置、数据库配置、常见问题）

### 优化文档
- [优化总结](./docs/OPTIMIZATION.md) - 项目优化工作（代码优化、逻辑优化、系统优化）

### 配置文档
- [后端配置指南](./plant-backend/docs/CONFIG_GUIDE.md) - 后端配置说明
- [数据库文档](./plant-backend/src/main/resources/db/README.md) - 数据库相关

## 开发指南

### 代码规范

- 后端：遵循Java命名规范，使用统一的包结构
- 前端：遵循Vue 3和Element Plus最佳实践

### 包结构

- `common/` - 通用类
- `config/` - 配置类
- `controller/` - 控制器
- `dto/` - 数据传输对象
- `entity/` - 实体类
- `mapper/` - 数据访问层
- `service/` - 业务逻辑层
- `utils/` - 工具类（统一使用utils包）
- `job/` - 定时任务

## 许可证

本项目仅供学习和参考使用。
