# 项目结构说明

## 目录结构

```
plant/
├── docs/                          # 项目文档目录
│   ├── README.md                  # 文档索引
│   ├── CODE_OPTIMIZATION_SUMMARY.md
│   ├── CUSTOM_EMAIL_FEATURE.md
│   ├── DEPLOYMENT.md
│   ├── FRONTEND_FEATURES_SUMMARY.md
│   ├── LOGIC_OPTIMIZATION_SUMMARY.md
│   ├── OPTIMIZATION_SUMMARY.md
│   └── START_SERVICES.md
│
├── scripts/                        # 脚本文件目录
│   ├── README.md                  # 脚本说明
│   ├── restart.bat                 # 一键重启脚本
│   ├── stop.bat                   # 停止脚本
│   ├── stop-java.ps1              # PowerShell停止脚本
│   └── kill-port.ps1              # 端口释放脚本
│
├── plant-backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/plant/
│   │   │   │   ├── common/        # 通用类（异常、结果封装）
│   │   │   │   ├── config/        # 配置类
│   │   │   │   ├── controller/    # 控制器
│   │   │   │   ├── dto/           # 数据传输对象
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── job/           # 定时任务
│   │   │   │   ├── mapper/        # MyBatis Mapper
│   │   │   │   ├── service/       # 业务服务
│   │   │   │   └── utils/         # 工具类（统一使用utils包）
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application.yml.example
│   │   │       └── db/            # 数据库脚本
│   │   └── test/                  # 测试代码
│   ├── CONFIG_GUIDE.md            # 配置指南
│   ├── RUN.md                     # 运行指南
│   ├── start.bat                  # 启动脚本
│   └── pom.xml                    # Maven配置
│
├── plant-frontend/                # 前端项目
│   ├── src/
│   │   ├── components/           # 组件
│   │   ├── views/                # 页面视图
│   │   ├── router/               # 路由配置
│   │   ├── stores/               # Pinia状态管理
│   │   └── utils/                # 工具函数
│   ├── start.bat                 # 启动脚本
│   └── package.json              # 依赖配置
│
├── PROJECT_SUMMARY.md            # 项目总结（保留在根目录）
├── README.md                     # 项目主文档（保留在根目录）
└── PROJECT_STRUCTURE.md         # 本文件

```

## 代码组织规范

### 后端包结构

- **common**: 通用类
  - `Result.java` - 统一响应封装
  - `BusinessException.java` - 业务异常
  - `GlobalExceptionHandler.java` - 全局异常处理

- **config**: 配置类
  - 各种配置类（JWT、Redis、Swagger等）

- **controller**: 控制器层
  - RESTful API 端点

- **dto**: 数据传输对象
  - 用于接收和返回数据

- **entity**: 实体类
  - 对应数据库表

- **mapper**: 数据访问层
  - MyBatis Mapper 接口

- **service**: 业务逻辑层
  - 业务服务实现

- **utils**: 工具类（统一使用此包）
  - `JwtUtil.java` - JWT工具
  - `CacheHelper.java` - 缓存辅助类
  - `ServiceHelper.java` - 服务辅助类
  - `PasswordGenerator.java` - 密码生成工具

- **job**: 定时任务
  - 各种定时任务类

### 前端目录结构

- **components**: 可复用组件
- **views**: 页面组件
- **router**: 路由配置
- **stores**: 状态管理（Pinia）
- **utils**: 工具函数

## 文件命名规范

### Java
- 类名：大驼峰（PascalCase）
- 方法名、变量名：小驼峰（camelCase）
- 常量：全大写下划线分隔（UPPER_SNAKE_CASE）

### 前端
- 组件文件：大驼峰（PascalCase.vue）
- 工具文件：小驼峰（camelCase.js）
- 常量文件：小写下划线（snake_case.js）

## 文档组织

- **根目录**: 保留最重要的文档（README.md, PROJECT_SUMMARY.md）
- **docs/**: 存放详细的文档文件
- **各子目录**: 存放该模块相关的文档

## 脚本组织

- **scripts/**: 存放通用的脚本文件
- **各子目录**: 存放该模块专用的脚本

## 最佳实践

1. **保持包结构清晰**: 按功能模块组织代码
2. **统一命名规范**: 遵循Java和前端命名约定
3. **文档及时更新**: 代码变更时同步更新文档
4. **脚本可复用**: 将通用脚本提取到scripts目录
5. **避免重复**: 及时合并重复的包和文件

