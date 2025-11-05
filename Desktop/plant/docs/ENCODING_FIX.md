# 编码乱码问题修复指南

## 问题描述

项目运行时出现注释乱码，通常是因为：
1. Maven 编译时编码设置不正确
2. Java 源代码文件编码不是 UTF-8
3. 数据库连接字符集配置不正确
4. IDE 编码设置不正确
5. 运行时环境编码设置不正确

## 已修复的配置

### 1. Maven 配置（pom.xml）

已添加以下编码配置：

```xml
<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
    <maven.compiler.encoding>UTF-8</maven.compiler.encoding>
</properties>
```

并配置了 Maven 编译插件和资源插件：

```xml
<!-- Maven 编译插件 -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.8.1</version>
    <configuration>
        <source>${java.version}</source>
        <target>${java.version}</target>
        <encoding>UTF-8</encoding>
        <compilerArgs>
            <arg>-parameters</arg>
        </compilerArgs>
    </configuration>
</plugin>

<!-- 资源文件编码插件 -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-resources-plugin</artifactId>
    <version>3.2.0</version>
    <configuration>
        <encoding>UTF-8</encoding>
    </configuration>
</plugin>
```

### 2. 数据库连接配置

已更新数据库连接 URL，使用 `utf8mb4` 字符集：

```yaml
url: jdbc:mysql://localhost:3306/plant_db?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true
```

**变更**：
- 从 `characterEncoding=utf8` 改为 `characterEncoding=utf8mb4`
- `utf8mb4` 是 MySQL 真正的 UTF-8 编码，支持完整的 Unicode 字符（包括 emoji）

### 3. 应用配置（application.yml）

已确保以下编码配置：

```yaml
server:
  servlet:
    encoding:
      charset: UTF-8
      enabled: true
      force: true

spring:
  mail:
    default-encoding: UTF-8
  
  jackson:
    default-property-inclusion: non_null

logging:
  charset:
    console: UTF-8
    file: UTF-8
```

### 4. 字符编码配置类（CharsetConfig.java）

创建了 `CharsetConfig` 配置类，在应用启动时强制设置 UTF-8 编码：

```java
@Configuration
public class CharsetConfig {
    @PostConstruct
    public void setDefaultCharset() {
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("sun.jnu.encoding", "UTF-8");
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true, StandardCharsets.UTF_8));
    }
}
```

**作用**：
- 确保系统默认编码为 UTF-8
- 强制标准输出和错误输出使用 UTF-8
- 在应用启动时自动执行

### 5. Maven JVM 配置（.mvn/jvm.config）

创建了 `.mvn/jvm.config` 文件，确保 Maven 运行时使用 UTF-8：

```
-Dfile.encoding=UTF-8
```

**作用**：Maven 执行时会自动读取此文件，设置 JVM 编码为 UTF-8

## IDE 配置

### IntelliJ IDEA

1. **文件编码设置**：
   - File → Settings → Editor → File Encodings
   - Global Encoding: UTF-8
   - Project Encoding: UTF-8
   - Default encoding for properties files: UTF-8
   - 勾选 "Transparent native-to-ascii conversion"

2. **编译器设置**：
   - File → Settings → Build, Execution, Deployment → Compiler → Java Compiler
   - Additional command line parameters: `-encoding UTF-8`

3. **运行配置**：
   - Run → Edit Configurations
   - 在 VM options 中添加：`-Dfile.encoding=UTF-8`

### Eclipse

1. **工作区编码**：
   - Window → Preferences → General → Workspace
   - Text file encoding: UTF-8

2. **项目编码**：
   - 右键项目 → Properties → Resource
   - Text file encoding: UTF-8

3. **编译器编码**：
   - Window → Preferences → Java → Compiler
   - 确保编码设置正确

### VS Code

1. **文件编码**：
   - 打开设置（Ctrl+,）
   - 搜索 "files.encoding"
   - 设置为 "utf8"

2. **Java 扩展设置**：
   - 确保 Java 扩展已安装
   - 检查编码相关配置

## 验证编码

### 1. 检查源代码文件编码

在 IDE 中：
- 查看文件右下角的编码显示
- 确保所有 `.java` 文件都是 UTF-8

### 2. 重新编译项目

```bash
cd plant-backend
mvn clean compile
```

**验证**：编译日志中应该显示：
```
[INFO] Using 'UTF-8' encoding to copy filtered resources.
[INFO] Using 'UTF-8' encoding to copy filtered properties files.
```

### 3. 检查编译输出

编译时应该没有编码相关的警告。

### 4. 运行应用

```bash
cd plant-backend
mvn spring-boot:run
```

运行时检查控制台输出，确保中文显示正常。

## 常见问题

### Q1: 编译后仍有乱码？

**解决方案**：
1. 清理项目：`mvn clean`
2. 重新编译：`mvn compile`
3. 检查 IDE 的编码设置
4. 确保源代码文件本身是 UTF-8 编码
5. 检查 IDE 是否自动转换了文件编码

### Q2: 数据库查询结果乱码？

**解决方案**：
1. 检查数据库字符集：
   ```sql
   SHOW VARIABLES LIKE 'character%';
   ```
2. 确保数据库使用 `utf8mb4`：
   ```sql
   ALTER DATABASE plant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. 检查连接 URL 中的 `characterEncoding=utf8mb4`
4. 确保表也使用 utf8mb4：
   ```sql
   ALTER TABLE table_name CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

### Q3: 日志输出乱码？

**解决方案**：
1. 检查 `application.yml` 中的日志编码配置
2. 确保控制台编码为 UTF-8
3. Windows 系统可能需要设置环境变量：
   ```cmd
   set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
   ```
4. 或者在启动时添加 JVM 参数：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
   ```

### Q4: API 响应中文乱码？

**解决方案**：
1. 检查 `application.yml` 中的 `server.servlet.encoding` 配置
2. 确保 HTTP 响应头包含 `Content-Type: application/json;charset=UTF-8`
3. 检查前端请求的 Accept-Charset 头
4. 检查浏览器控制台的响应头

### Q5: Windows 控制台乱码？

**解决方案**：
1. 设置控制台编码为 UTF-8：
   ```cmd
   chcp 65001
   ```
2. 或者在启动前设置环境变量：
   ```cmd
   set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
   ```
3. 使用 PowerShell 时：
   ```powershell
   [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
   $env:JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"
   ```

## 环境变量设置（Windows）

如果运行时仍有乱码，可以设置环境变量：

### CMD 方式
```cmd
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
set MAVEN_OPTS=-Dfile.encoding=UTF-8
chcp 65001
```

### PowerShell 方式
```powershell
$env:JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"
$env:MAVEN_OPTS="-Dfile.encoding=UTF-8"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```

### 永久设置（系统环境变量）

1. 右键"此电脑" → 属性 → 高级系统设置
2. 环境变量 → 系统变量 → 新建
3. 变量名：`JAVA_TOOL_OPTIONS`
4. 变量值：`-Dfile.encoding=UTF-8`

## 验证清单

修复后检查：
- [x] `pom.xml` 中已添加编码配置
- [x] 数据库连接 URL 使用 `utf8mb4`
- [x] IDE 编码设置为 UTF-8
- [x] 源代码文件编码为 UTF-8
- [x] `CharsetConfig` 配置类已创建
- [x] `.mvn/jvm.config` 文件已创建
- [x] 日志编码配置已添加
- [x] 编译时显示 "Using 'UTF-8' encoding"
- [x] 运行时中文显示正常
- [x] API 响应中文正常
- [x] 日志输出中文正常

## 相关文件

- `plant-backend/pom.xml` - Maven 配置（已添加编码配置）
- `plant-backend/src/main/resources/application.yml` - 应用配置（已更新数据库连接编码）
- `plant-backend/src/main/java/com/plant/config/CharsetConfig.java` - 字符编码配置类（新建）
- `plant-backend/.mvn/jvm.config` - Maven JVM 配置（新建）

## 总结

编码问题通常由多个环节引起，需要确保：
1. ✅ 源代码文件编码：UTF-8
2. ✅ Maven 编译编码：UTF-8
3. ✅ 数据库连接编码：utf8mb4
4. ✅ 应用服务器编码：UTF-8
5. ✅ IDE 编码设置：UTF-8
6. ✅ 运行时环境编码：UTF-8
7. ✅ 控制台编码：UTF-8（Windows 需要设置）

所有配置已更新，重新编译和运行项目即可。如果仍有乱码，请检查 IDE 设置和运行时环境变量。
