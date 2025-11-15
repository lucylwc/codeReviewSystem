# 代码审查系统

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/spring--boot-3.1.0-green.svg)](https://spring.io/projects/spring-boot)

本系统是一个基于大模型能力的代码审查系统，可以通过分析代码变更来识别潜在的 bug、性能和安全问题。

## 系统架构

系统分为两部分：
1. 服务端：部署在远程服务器上，提供 REST API 接口用于接收代码变更和返回审查结果
2. 客户端：在用户本地运行，读取 Git 仓库中的代码变更并通过网络发送到服务端

## 功能特性

- 自动检测代码变更
- 过滤非必要文件（如图片、CSS等）
- 与Git集成，支持分支比较
- RESTful API接口
- 可扩展的AI代码审查引擎
- 完整的单元测试覆盖
- 详细的日志记录

## 使用方法

### 环境要求

- Java 17 或更高版本
- Maven 3.2.5 或更高版本
- Git

### 构建项目

```bash
mvn clean package
```

### 运行测试

```bash
mvn test
```

### 启动服务端

```bash
mvn spring-boot:run
```

服务将在 8080 端口启动。

或者使用jar包运行：

```bash
java -jar target/code-review-0.0.1-SNAPSHOT.jar
```

### 运行客户端

编译后，使用以下命令运行客户端：

```bash
java -cp target/classes com.example.codereview.client.CodeReviewClient <repository-path> <base-branch> <target-branch> [server-url]
```

例如：

```bash
java -cp target/classes com.example.codereview.client.CodeReviewClient ./my-project master feature/new-feature
```

## API 接口

### 提交代码审查请求

POST `/api/review`

对本地Git仓库进行代码审查。

请求体示例：
```json
{
  "repositoryPath": "/path/to/repository",
  "baseBranch": "master",
  "targetBranch": "feature/new-feature"
}
```

### 提交代码变更进行审查

POST `/api/review/submit`

提交代码变更以供审查。

请求体示例：
```json
{
  "projectId": "local-project",
  "projectName": "my-project",
  "changes": [
    {
      "filePath": "src/main/java/MyClass.java",
      "oldContent": "public class MyClass {}",
      "newContent": "public class MyClass { public void method() {} }",
      "changeType": "MODIFIED"
    }
  ],
  "projectContext": "Project: my-project\nAnalyzed from local repository: ./my-project\n"
}
```

### 获取审查结果

GET `/api/review/result/{id}`

通过 ID 获取特定的审查结果。

## 技术栈

- Spring Boot 3.1.0
- JGit (用于 Git 操作)
- Java 17
- Maven
- Jackson (JSON处理)
- JUnit 5 (单元测试)

## 配置说明

默认配置在 `src/main/resources/application.properties` 文件中。

可配置项：
- `server.port` - 服务端口，默认8080
- `app.code-review.exclude-patterns` - 要排除的文件模式
- `app.code-review.exclude-directories` - 要排除的目录模式
- `logging.level.*` - 日志级别配置

## 文件过滤规则

系统会自动过滤以下类型的文件，不进行代码审查：

- 样式表文件：`.css`, `.scss`, `.sass`, `.less`
- 图片文件：`.png`, `.jpg`, `.jpeg`, `.gif`, `.svg`, `.ico`, `.bmp`, `.webp`
- 字体文件：`.woff`, `.woff2`, `.ttf`, `.eot`
- 压缩文件：`.min.js`, `.min.css`
- 文档文件：`.md`, `.markdown`, `.txt`, `.pdf`
- 锁文件：`package-lock.json`, `yarn.lock`, `.map`
- 依赖目录：`node_modules/`, `bower_components/`
- 构建目录：`dist/`, `build/`, `target/`
- Git相关：`.git/`
- 测试文件：包含 `test/`, `tests/`, `.spec.`, `.test.` 的路径
- 第三方库：`vendor/` 目录

可以通过修改 `application.properties` 中的 `app.code-review.exclude-patterns` 和 `app.code-review.exclude-directories` 来自定义过滤规则。

## 日志

系统使用SLF4J进行日志记录，默认日志级别为INFO。可以通过修改 `application.properties` 中的 `logging.level.*` 配置项来调整日志级别。

## 扩展性

- 可以轻松集成不同的AI代码审查服务
- 可以自定义文件过滤规则
- 可以扩展支持更多的代码仓库类型

## 开发指南

### 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/example/codereview/
│   │       ├── client/      # 客户端代码
│   │       ├── config/      # 配置类
│   │       ├── controller/  # 控制器类
│   │       ├── dto/         # 数据传输对象
│   │       ├── exception/   # 异常处理类
│   │       ├── model/       # 数据模型类
│   │       └── service/     # 业务逻辑类
│   └── resources/           # 资源文件
└── test/                   # 测试代码
```

### 编码规范

- 使用Java 17语法特性
- 遵循Spring Boot最佳实践
- 添加详细的JavaDoc注释
- 编写单元测试保证代码质量
- 使用SLF4J进行日志记录

## 许可证

本项目采用MIT许可证，详情请见 [LICENSE](LICENSE) 文件。