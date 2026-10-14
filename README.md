# code2026

Spring Boot 3.3.1 + Vue 3 前后端分离项目。

## 技术栈

| 层| 技术 |
|---|---|
| 后端 | Spring Boot 3.3.1（Java 21）、MyBatis、Hutool |
| 前端 | Vue 3、Vite 5、Element Plus 2.8、Axios |
| 数据库 | MySQL（建表脚本需自行提供，仓库未包含 `.sql`） |

## 目录结构

```
├── springboot/          # 后端（端口 8080）
│   └── src/main/
│       ├── java/com/example/
│       │   ├── common/      # 统一返回 Result、CORS 配置
│       │   ├── controller/  # Admin / User / Account / File / Web
│       │   ├── entity/      # Account、Admin、User
│       │   ├── mapper/      # MyBatis 映射
│       │   ├── service/     # 业务逻辑
│       │   └── exception/   # 全局异常处理
│       └── resources/
│           ├── application.yml
│           └── mapper/      # MyBatis XML
│
└── vue/# 前端
    └── src/
        ├── assets/
        ├── router/
        ├── utils/
        └── views/       # 页面
```

## 本地运行

### 后端

```bash
cd springboot
mvn spring-boot:run
```

需先在 `src/main/resources/application.yml` 中配置数据库连接。

### 前端

```bash
cd vue
npm install
npm run dev
```

## 文件上传说明

`FileController` 将上传文件写入 `user.dir/files/`，即运行目录下的 `files/`。该目录已在 `.gitignore` 中排除，仓库不含用户上传的数据。

## 说明

`.env.development` / `.env.production` 等本地配置文件已在 `.gitignore` 中排除，需自行创建。