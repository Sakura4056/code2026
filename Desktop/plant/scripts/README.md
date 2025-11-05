# 脚本文件说明

本目录包含项目通用的脚本文件。

## 脚本列表

### restart.bat
一键重启前后端服务

**功能**：
- 自动停止现有 Java 和 Node 进程
- 释放端口 8080 和 5173
- 启动后端服务（新窗口）
- 启动前端服务（新窗口）

**使用方法**：
```bash
scripts/restart.bat
```

**注意**：
- 需要先配置后端环境变量（见 `plant-backend/docs/CONFIG_GUIDE.md`）
- 确保 MySQL 数据库已启动
- 前端会自动打开浏览器

## 模块专用脚本

### 后端脚本
位置：`plant-backend/`
- `start.bat` - 启动后端服务
- `stop.bat` - 停止后端服务

### 前端脚本
位置：`plant-frontend/`
- `start.bat` - 启动前端服务

### 数据库脚本
位置：`plant-backend/src/main/resources/db/`
- `update_database.bat` / `update_database_en.bat` - 数据库更新脚本
- `execute_migrations.bat` / `execute_migrations_en.bat` - 执行迁移脚本
- `quick_fix_custom_email.bat` - 快速修复自定义邮箱字段

详细说明请查看 `plant-backend/src/main/resources/db/README.md`

## 脚本开发规范

### 命名规范
- Windows 批处理文件：`.bat`
- PowerShell 脚本：`.ps1`
- Shell 脚本：`.sh`

### 编码规范
- 使用 UTF-8 编码（批处理文件使用 `chcp 65001`）
- 中文版脚本使用 GBK 编码（`chcp 936`）
- 英文版脚本使用 UTF-8 编码（避免乱码）

### 注释规范
- 在脚本开头添加功能说明
- 关键步骤添加注释
- 使用 `REM`（批处理）或 `#`（Shell）进行注释

### 错误处理
- 检查文件是否存在
- 检查命令执行结果
- 提供清晰的错误提示
- 必要时使用 `exit /b 1` 退出

## 注意事项

1. **路径问题**：使用 `%~dp0` 获取脚本所在目录
2. **权限问题**：某些操作可能需要管理员权限
3. **环境依赖**：确保所需工具已安装（MySQL、Maven、Node.js等）
4. **编码问题**：注意控制台编码设置，避免乱码
