# StudentAIManagementBack - 后端模块

## 模块简介

后端服务模块，提供 RESTful API 接口，基于 Spring Boot 构建，使用 JPA 进行数据持久化，MySQL 作为数据库。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.3 | 基础框架 |
| Spring Data JPA | - | ORM 框架 |
| MySQL Connector | - | MySQL 驱动 |
| Lombok | - | 简化代码 |

## 目录结构

```
StudentAIManagementBack/
├── pom.xml                              # Maven 配置
└── src/
    ├── main/
    │   ├── java/org/dylan/studentaimanagement/
    │   │   ├── StudentAiManagementApplication.java  # 启动类
    │   │   ├── controller/               # REST API 控制器
    │   │   │   └── *.java                # API 端点定义
    │   │   ├── service/                  # 业务逻辑层
    │   │   │   ├── *.java                # 服务接口
    │   │   │   └── impl/                 # 服务实现
    │   │   ├── repository/               # 数据访问层
    │   │   │   └── *.java                # JPA Repository
    │   │   ├── entity/                   # JPA 实体类
    │   │   │   └── *.java                # 数据库表映射
    │   │   ├── dto/                      # 数据传输对象
    │   │   │   ├── request/              # 请求 DTO
    │   │   │   └── response/             # 响应 DTO
    │   │   ├── config/                   # 配置类
    │   │   │   └── *.java                # 框架配置
    │   │   └── common/                   # 公共组件
    │   │       ├── exception/            # 异常处理
    │   │       ├── result/               # 统一响应
    │   │       └── util/                 # 工具类
    │   └── resources/
    │       ├── application.yml           # 主配置文件
    │       └── application-dev.yml       # 开发环境配置
    └── test/                             # 测试代码
```

## 配置说明

### application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: student-ai-management-back

  datasource:
    url: jdbc:mysql://localhost:3306/student_ai_management?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect

# 跨域配置
cors:
  allowed-origins: http://localhost:3000
```

## API 规范

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### RESTful 端点规划

| 模块 | 端点 | 方法 | 说明 |
|------|------|------|------|
| 学生 | /api/students | GET | 获取学生列表 |
| 学生 | /api/students/{id} | GET | 获取单个学生 |
| 学生 | /api/students | POST | 创建学生 |
| 学生 | /api/students/{id} | PUT | 更新学生 |
| 学生 | /api/students/{id} | DELETE | 删除学生 |
| AI | /api/chat | POST | AI 对话接口 |
| AI | /api/chat/history | GET | 获取对话历史 |

## 运行命令

```bash
# 开发模式运行
mvn spring-boot:run

# 打包
mvn clean package -DskipTests

# 运行打包后的 JAR
java -jar target/StudentAIManagementBack-0.0.1-SNAPSHOT.jar
```

## 开发规范

### 分层架构

1. **Controller** - 接收请求，参数校验，调用 Service
2. **Service** - 业务逻辑处理
3. **Repository** - 数据库操作

### 命名规范

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| Controller | XxxController | StudentController |
| Service 接口 | XxxService | StudentService |
| Service 实现 | XxxServiceImpl | StudentServiceImpl |
| Repository | XxxRepository | StudentRepository |
| Entity | Xxx | Student |
| DTO | XxxDTO / XxxRequest / XxxResponse | StudentDTO |

### 异常处理

使用 `@ControllerAdvice` 全局异常处理器：

```java
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleException(Exception e) {
        return ResponseEntity.status(500)
            .body(Result.error(e.getMessage()));
    }
}
```

## 依赖说明

| 依赖 | 用途 |
|------|------|
| spring-boot-starter-data-jpa | JPA 数据持久化 |
| spring-boot-starter-webmvc | RESTful Web 服务 |
| mysql-connector-j | MySQL 数据库连接 |
| lombok | 简化 getter/setter/构造函数 |
