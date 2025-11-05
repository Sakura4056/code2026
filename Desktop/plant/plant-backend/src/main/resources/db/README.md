# 数据库脚本说明

本目录包含数据库相关的所有脚本和文档。

## 文件说明

### 核心SQL文件

- **`schema.sql`** - 完整数据库结构（新建数据库时使用）
  - 包含所有表结构定义
  - 包含初始植物数据
  - 适用于全新安装

- **`schema_migrations.sql`** - 完整数据库迁移脚本（升级已有数据库）
  - 包含所有功能模块的迁移
  - 基础功能迁移（用户邮箱、角色、审核功能等）
  - 自定义邮箱功能迁移
  - 通知功能更新（仅保留邮件通知）
  - 可以安全重复执行

- **`init_test_user.sql`** - 初始化测试用户数据（可选）
  - 包含测试用户创建说明
  - 推荐使用注册接口创建用户

## 快速开始

### 新建数据库

```bash
mysql -u root -p < schema.sql
```

### 升级已有数据库

```bash
mysql -u root -p plant_db < schema_migrations.sql
```

或者在 MySQL 客户端中：

```sql
USE plant_db;
SOURCE schema_migrations.sql;
```

## 迁移内容

### 第一部分：基础功能迁移
- ✅ 为 `t_user` 表添加 `email` 字段和索引
- ✅ 为 `t_user` 表添加 `role` 字段（用户角色）
- ✅ 更新 `t_user.phone` 字段注释
- ✅ 创建 `t_user_setting` 表（用户设置）
- ✅ 为 `t_plant_info` 表添加审核相关字段（status、submit_user_id、audit_user_id、audit_time、audit_reason）
- ✅ 添加相关索引

### 第二部分：自定义邮箱功能迁移
- ✅ 为 `t_user_setting` 表添加自定义邮箱配置字段
  - `custom_email_enabled` - 是否启用自定义邮箱
  - `custom_smtp_host` - SMTP服务器地址
  - `custom_smtp_port` - SMTP端口
  - `custom_email_username` - 发件人邮箱账号
  - `custom_email_password` - 邮箱授权码（加密存储）

### 第三部分：通知功能更新
- ✅ 更新 `t_care_plan.remind_way` 字段：
  - 将所有 "APP消息" 和 "短信" 更新为 "邮件"
  - 更新默认值为 "邮件"
  - 更新注释为"提醒方式（仅支持邮件）"

## 数据库表结构

### 核心表（8张）

1. **`t_user`** - 用户表
   - 用户基本信息
   - 邮箱、角色字段

2. **`t_user_setting`** - 用户设置表
   - 邮箱提醒设置
   - 自定义邮箱配置

3. **`t_plant_info`** - 植物信息库表
   - 植物基本信息
   - 审核相关字段

4. **`t_user_plant`** - 用户植物表
   - 用户添加的植物

5. **`t_care_plan`** - 养护计划表
   - 养护计划信息
   - 提醒方式（仅支持邮件）

6. **`t_care_record`** - 养护记录表
   - 养护记录信息

7. **`t_growth_album`** - 成长相册表
   - 植物照片

8. **`t_location_weather`** - 定位天气表
   - 用户位置和天气信息

## 验证迁移

执行迁移后，可以通过以下 SQL 验证：

```sql
USE plant_db;

-- 检查用户表字段
DESC t_user;
-- 应该能看到 email 和 role 字段

-- 检查用户设置表
DESC t_user_setting;
-- 应该能看到自定义邮箱相关字段

-- 检查植物信息表
DESC t_plant_info;
-- 应该能看到审核相关字段（status、submit_user_id等）

-- 检查养护计划表
DESC t_care_plan;
-- remind_way 默认值应该是 '邮件'
```

## 注意事项

1. **备份数据**：执行迁移前，建议先备份数据库
2. **兼容性**：脚本兼容 MySQL 5.7+ 和 8.0+
3. **安全执行**：脚本会检查字段是否存在，可以安全重复执行
4. **更新后操作**：迁移完成后需要重启应用才能生效

## 常见问题

### Q1: 执行脚本时提示找不到文件？

**A**: 请确保在正确的目录下执行，或使用绝对路径。

### Q2: 提示密码错误？

**A**: 请检查：
- 数据库用户名是否正确（默认 root）
- 数据库密码是否正确
- 数据库是否已创建（`plant_db`）

### Q3: 某些字段已存在，会报错吗？

**A**: 不会。脚本使用兼容方式检查字段是否存在，如果已存在会跳过，不会报错。

### Q4: 更新后需要重启应用吗？

**A**: 是的，更新数据库后需要重启后端应用才能生效。

## 相关文档

更多信息请查看：
- [项目根目录/docs/](../../../docs/) - 项目文档
- [项目根目录/README.md](../../../README.md) - 项目说明
