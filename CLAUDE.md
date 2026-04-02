# StudentAIManagement 项目说明

## 编译说明

本项目使用 **JDK 17** 和 **Spring Boot 4.0.3**。

由于系统默认 JAVA_HOME 可能是 JDK 8，编译时需要指定 JDK 17：

### Maven 编译命令

```bash
# Windows (Git Bash / WSL)
export JAVA_HOME="D:/environment/java/jdk17" && mvn clean compile

# Windows (CMD)
set JAVA_HOME=D:\environment\java\jdk17 && mvn clean compile

# Windows (PowerShell)
$env:JAVA_HOME="D:\environment\java\jdk17"; mvn clean compile
```

### 运行项目

```bash
# 后端模块
export JAVA_HOME="D:/environment/java/jdk17" && cd StudentAIManagementBack && mvn spring-boot:run

# 或者打包后运行
export JAVA_HOME="D:/environment/java/jdk17" && mvn clean package -DskipTests
java -jar StudentAIManagementBack/target/StudentAIManagementBack-0.0.1-SNAPSHOT.jar
```

## Spring Boot 4.0 / Spring AI 2.0 变更注意事项

### 1. AOP Starter 重命名
```xml
<!-- 旧版本 (Spring Boot 3.x) -->
<artifactId>spring-boot-starter-aop</artifactId>

<!-- 新版本 (Spring Boot 4.0) -->
<artifactId>spring-boot-starter-aspectj</artifactId>
```

### 2. ChatMemoryRepository 接口变更
```java
// Spring AI 2.0 需要实现以下方法：
List<String> findConversationIds();
List<Message> findByConversationId(String conversationId);
void saveAll(String conversationId, List<Message> messages);
void deleteByConversationId(String conversationId);
```

### 3. ToolResponseMessage 使用 Builder 模式
```java
// 旧方式 (不再可用)
new ToolResponseMessage(responses)

// 新方式 (Builder模式)
ToolResponseMessage.builder().responses(responses).build()
```

### 4. ChatMemory.CONVERSATION_ID 常量移除
```java
// 旧方式
.param(ChatMemory.CONVERSATION_ID, sessionId)

// 新方式
.param("conversationId", sessionId)
```

### 5. ToolResponse 变为内部类
```java
// 旧方式
org.springframework.ai.chat.messages.ToolResponse

// 新方式
ToolResponseMessage.ToolResponse
```

## 项目结构

```
StudentAIManagement/
├── pom.xml                    # 父 POM (Spring Boot 4.0.3)
├── StudentAIManagementBack/   # 后端模块 (Spring Boot + JPA + MySQL)
├── StudentAIManagementFront/  # 前端模块
└── CLAUDE.md                  # 本文件
```
