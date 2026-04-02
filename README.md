# StudentAIManagement - AI 流程管理系统

## 项目简介

本项目是一个 AI 流程管理系统，支持通过 AI 对话进行数据信息的维护。采用前后端分离架构，后端使用 Spring Boot + JPA + MySQL，前端使用 Vue 3 + Element Plus。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 4.0.3 |
| 数据持久化 | Spring Data JPA |
| 数据库 | MySQL |
| 前端框架 | Vue 3.4 |
| UI 组件库 | Element Plus 2.5 |
| 构建工具 | Vite 5.1 |
| 状态管理 | Pinia 2.1 |
| Node 版本管理 | frontend-maven-plugin |

## 项目结构

```
StudentAIManagement/
├── pom.xml                          # 父 POM，统一管理模块
├── StudentAIManagementBack/         # 后端模块
│   ├── pom.xml
│   └── src/main/java/
│       └── org/dylan/studentaimanagement/
│           ├── controller/          # REST API 控制器
│           ├── service/             # 业务逻辑层
│           ├── repository/          # 数据访问层
│           ├── entity/              # JPA 实体类
│           └── config/              # 配置类
│
└── StudentAIManagementFront/        # 前端模块
    ├── pom.xml                      # Maven 配置（含 Node.js 管理）
    ├── package.json                 # NPM 依赖配置
    ├── vite.config.js               # Vite 构建配置
    ├── index.html                   # 入口 HTML
    └── src/
        ├── main.js                  # Vue 应用入口
        ├── App.vue                  # 根组件
        ├── api/                     # API 请求封装
        ├── router/                  # 路由配置
        ├── stores/                  # Pinia 状态管理
        ├── views/                   # 页面组件
        └── components/              # 通用组件
```

## 核心功能

1. **AI 对话交互** - 通过自然语言与系统交互，完成数据 CRUD 操作
2. **数据管理** - 传统表单方式管理数据
3. **仪表盘** - 数据统计与可视化展示

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- (可选) Node.js 20+ - 如不安装，Maven 会自动下载

### 数据库配置

```sql
CREATE DATABASE student_ai_management;
```

修改 `StudentAIManagementBack/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_ai_management
    username: your_username
    password: your_password
```

### 构建与运行

```bash
# 1. 克隆项目
cd StudentAIManagement

# 2. 构建整个项目（自动安装 Node.js 并构建前端）
mvn clean install

# 3. 运行后端服务
cd StudentAIManagementBack
mvn spring-boot:run

# 4. (开发模式) 单独运行前端
cd StudentAIManagementFront
npm run dev
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 后端 API | http://localhost:8080/api |
| 前端页面 | http://localhost:3000 |

## Maven 命令说明

```bash
# 构建所有模块
mvn clean install

# 只构建后端
mvn clean install -pl StudentAIManagementBack

# 只构建前端
mvn clean install -pl StudentAIManagementFront

# 跳过测试
mvn clean install -DskipTests
```

## 开发指南

- [后端开发指南](./StudentAIManagementBack/README.md)
- [前端开发指南](./StudentAIManagementFront/README.md)

## 许可证

MIT License
