# GitHub 上传指南

## 当前状态

✅ Git 仓库已初始化
✅ 代码已提交到本地仓库（120个文件，15271行代码）

## 下一步操作

### 1. 在 GitHub 上创建仓库

1. 登录 GitHub 网站：https://github.com
2. 点击右上角的 "+" 号，选择 "New repository"
3. 填写仓库信息：
   - **Repository name**: `plant-management-system`（或您喜欢的名称）
   - **Description**: 植物养护管理系统 - 基于 Spring Boot + Vue 3 的完整植物养护管理系统
   - **Visibility**: Public（公开）或 Private（私有）
   - **不要**勾选 "Initialize this repository with a README"（因为本地已有代码）
4. 点击 "Create repository"

### 2. 添加远程仓库并推送

创建仓库后，GitHub 会显示仓库地址，格式类似：
```
https://github.com/your-username/plant-management-system.git
```

然后在项目目录执行以下命令：

#### 方式1：使用 HTTPS（推荐，简单）

```bash
# 添加远程仓库（替换 your-username 和 plant-management-system 为您的实际值）
git remote add origin https://github.com/your-username/plant-management-system.git

# 推送代码到 GitHub
git push -u origin master
```

**注意**：如果您的 GitHub 启用了双因素认证，需要使用 Personal Access Token 代替密码。

#### 方式2：使用 SSH（如果已配置 SSH 密钥）

```bash
# 添加远程仓库（替换 your-username 和 plant-management-system 为您的实际值）
git remote add origin git@github.com:your-username/plant-management-system.git

# 推送代码到 GitHub
git push -u origin master
```

### 3. 验证上传

推送成功后，访问您的 GitHub 仓库页面，应该能看到所有代码文件。

## 常见问题

### Q1: 推送时提示需要认证？

**A**: 
- 如果使用 HTTPS，需要输入 GitHub 用户名和密码
- 如果启用了双因素认证，需要使用 Personal Access Token
- 创建 Token：GitHub Settings → Developer settings → Personal access tokens → Generate new token

### Q2: 推送时提示 "remote origin already exists"？

**A**: 
```bash
# 先删除现有的远程仓库
git remote remove origin

# 然后重新添加
git remote add origin https://github.com/your-username/plant-management-system.git
```

### Q3: 推送时提示 "failed to push some refs"？

**A**: 
这通常是因为远程仓库有本地没有的提交。可以：
```bash
# 先拉取远程代码
git pull origin master --allow-unrelated-histories

# 解决冲突后再次推送
git push -u origin master
```

### Q4: 如何查看远程仓库地址？

**A**: 
```bash
git remote -v
```

## 后续操作

### 添加 README 徽章（可选）

可以在 README.md 中添加项目徽章，例如：
```markdown
![Java](https://img.shields.io/badge/Java-8+-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![License](https://img.shields.io/badge/License-MIT-blue)
```

### 添加 GitHub Topics（标签）

在仓库页面点击齿轮图标，添加标签：
- `spring-boot`
- `vue3`
- `plant-care`
- `management-system`
- `java`
- `mysql`

### 设置仓库描述

在仓库设置中添加描述和网站链接（如果有）。

## 安全提醒

⚠️ **重要**：确保以下文件不会被推送到 GitHub：

- `application.yml`（包含敏感配置）
- `application-dev.yml`（包含敏感配置）
- `.env` 文件
- 任何包含密码、密钥的文件

这些文件已在 `.gitignore` 中配置，不会被提交。

## 验证清单

上传前检查：
- [ ] `.gitignore` 已正确配置
- [ ] 敏感配置文件未被跟踪
- [ ] README.md 内容完整
- [ ] 代码已提交到本地仓库
- [ ] GitHub 仓库已创建

上传后检查：
- [ ] 所有代码文件已上传
- [ ] 文档文件已上传
- [ ] 敏感配置文件未出现在仓库中
- [ ] README.md 显示正常

## 快速命令参考

```bash
# 查看状态
git status

# 查看提交历史
git log --oneline

# 查看远程仓库
git remote -v

# 添加远程仓库
git remote add origin https://github.com/your-username/repo-name.git

# 推送代码
git push -u origin master

# 查看分支
git branch -a
```

