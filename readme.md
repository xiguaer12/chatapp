# Java Servlet/JSP 在线聊天室 (Chat Room)

这是一个基于原生 Java Web 技术栈（Jakarta Servlet, JSP）开发的轻量级在线聊天室应用。它演示了如何在不使用外部数据库和 WebSocket 的情况下，通过内存存储和 AJAX 轮询（Polling）机制实现多人即时通讯功能。

## 📋 功能特性

*   **用户认证**：简单的登录系统，支持内置测试账户。
*   **实时消息**：用户发送消息后，其他在线用户可以通过轮询机制实时接收。
*   **在线用户列表**：实时显示当前在线的用户名，并在侧边栏更新。
*   **消息历史**：新登录用户可以看到最近的聊天记录（内存中保存）。
*   **多用户并发**：使用线程安全的集合类（ConcurrentHashMap, Collections.synchronizedList）处理并发请求。
*   **会话管理**：防止同一用户重复登录，支持超时自动注销。
*   **系统通知**：用户登录和退出时会记录并在后台保存日志。

## 🛠 技术栈

*   **后端语言**：Java 17+
*   **Web 框架**：Jakarta EE Servlet API (Tomcat 10+ 环境)
*   **视图层**：JSP (JavaServer Pages), JSTL
*   **前端**：HTML5, CSS3, JavaScript (原生 Fetch API)
*   **数据存储**：JVM 内存（`ConcurrentHashMap` 和 `ArrayList`），应用重启后数据重置。

## 📂 项目结构

```text
src/main/java/com/example/chatapp/
├── LoginServlet.java       # 处理登录请求，初始化用户数据
├── LogoutServlet.java      # 处理注销请求，清理Session
├── MessageServlet.java     # 核心：处理消息发送(POST)和消息轮询获取(GET)
├── OnlineUsersServlet.java # 获取当前在线用户列表 API
├── User.java               # 用户实体类
├── Message.java            # 消息实体类 (包含 JSON 转换逻辑)

src/main/webapp/
├── login.jsp               # 登录页面
├── chatroom.jsp            # 聊天室主界面 (包含前端 AJAX 逻辑)
├── WEB-INF/
│   └── web.xml             # (可选) 部署描述符，本项目使用 @WebServlet 注解
```

## 🚀 快速开始

### 1. 环境准备

由于代码使用了 `jakarta.servlet` 包（而不是旧的 `javax.servlet`），你需要：

*   **JDK**: 11 或更高版本
*   **Web 服务器**: Apache Tomcat 10.0+ (必须支持 Jakarta EE 9/10)
*   **IDE**: IntelliJ IDEA 或 Eclipse

### 2. 依赖配置 (Maven)

如果使用 Maven 构建，请确保 `pom.xml` 包含以下依赖：

```xml
<dependencies>
    <!-- Jakarta Servlet API -->
    <dependency>
        <groupId>jakarta.platform</groupId>
        <artifactId>jakarta.jakartaee-api</artifactId>
        <version>9.1.0</version>
        <scope>provided</scope>
    </dependency>
    <!-- JSTL (用于 login.jsp) -->
    <dependency>
        <groupId>jakarta.servlet.jsp.jstl</groupId>
        <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
        <version>2.0.0</version>
    </dependency>
    <dependency>
        <groupId>org.glassfish.web</groupId>
        <artifactId>jakarta.servlet.jsp.jstl</artifactId>
        <version>2.0.0</version>
    </dependency>
</dependencies>
```

### 3. 部署与运行

1.  将项目导入 IDE。
2.  配置 Tomcat 10+ 服务器。
3.  将 Artifact (`war` exploded) 部署到 Tomcat。
4.  启动服务器。
5.  访问浏览器地址：`http://localhost:8080/你的项目上下文路径/login` 或 `http://localhost:8080/你的项目上下文路径/login.jsp`。

## 🔐 测试账号

系统在 `LoginServlet` 中预置了以下测试用户（数据存储在内存 Map 中）：

| 用户名 | 密码 | 权限/备注 |
| :--- | :--- | :--- |
| **admin** | 123456 | 管理员 (仅名称区别) |
| **user1** | password | 普通用户 |
| **user2** | password | 普通用户 |

> **注意**：如果需要更多用户，请在 `LoginServlet.java` 的 `static` 代码块中添加。

## 🔌 API 接口说明

项目包含几个简易的内部 API，前端通过 AJAX 调用：

1.  **发送消息**
    *   URL: `/message`
    *   Method: `POST`
    *   Params: `content`, `type` (optional)
2.  **获取消息 (轮询)**
    *   URL: `/message`
    *   Method: `GET`
    *   Params: `since` (上一次接收到的最后一条消息ID，用于增量获取)
3.  **获取在线用户**
    *   URL: `/onlineUsers`
    *   Method: `GET`

## ⚙️ 关键逻辑解析

### 1. 消息轮询机制 (Short Polling)

`chatroom.jsp` 中的 JavaScript 使用 `setInterval` 每隔 2 秒向服务器发送一次请求：

```javascript
// 前端逻辑
const url = 'message?since=' + lastMessageId;
fetch(url)...
```

后端 `MessageServlet` 根据 `since` 参数，只返回该 ID 之后产生的新消息，大大减少了数据传输量。

### 2. 并发安全

由于 Servlet 是单例多线程的，项目使用了以下机制保证线程安全：

*   **在线用户**：`ConcurrentHashMap<String, User>`
*   **消息列表**：`Collections.synchronizedList(new ArrayList<>())`

## ⚠️ 限制与改进方向

*   **数据持久化**：当前数据存储在 JVM 内存中，重启服务器会导致用户注册信息和聊天记录丢失。建议接入 MySQL 或 Redis。
*   **通讯协议**：当前使用 AJAX 轮询，对服务器压力较大。生产环境建议升级为 **WebSocket**。
*   **安全性**：当前密码明文存储，建议加盐哈希（BCrypt）。消息未做完全的 XSS 过滤（仅做了基础 HTML 转义）。
*   **Session共享**：如果是分布式部署，当前的 `ServletContext` 共享方式将失效，需要使用 Redis 共享 Session。


***

**License**: MIT
**Author**: Example Developer