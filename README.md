# SpringDemo 🌱

> 一个基于 Spring Boot 的认证授权学习项目，包含 Session 和 JWT 两种认证方式

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.2-brightgreen)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-25-orange)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9-blue)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

---

## 📚 项目简介

本项目是一个多模块的 Spring Security 学习项目，旨在帮助开发者理解和掌握 Spring Security 的认证授权机制。项目包含两个子模块：

| 模块 | 描述 | 认证方式 |
|------|------|----------|
| `spring-security-demo` | 基于 Session 的传统认证方式 | Session + Cookie |
| `spring-jwt-demo` | 基于 JWT Token 的无状态认证方式 | JWT |

---

## 🏗️ 项目结构

```
SpringDemo/
├── pom.xml                          # 父模块 POM
├── README.md                        # 项目说明文档
├── spring-security-demo/            # Session 认证模块
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/yuchang/springdemo/
│           │   ├── config/          # Security 配置
│           │   ├── controller/      # 控制器
│           │   └── dto/             # 数据传输对象
│           └── resources/
│               └── application.yaml
└── spring-jwt-demo/                 # JWT 认证模块
    ├── pom.xml
    └── src/
        └── main/
            ├── java/com/yuchang/jwtdemo/
            │   ├── config/          # Security 配置
            │   ├── controller/      # 控制器
            │   ├── dto/             # 数据传输对象
            │   ├── filter/          # JWT 过滤器
            │   └── util/            # JWT 工具类
            └── resources/
                └── application.yml
```

---

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.9+
- IDE（推荐 IntelliJ IDEA）

### 编译项目

```bash
# 克隆项目
git clone <your-repo-url>
cd SpringDemo

# 编译所有模块
mvn clean install

# 或者跳过测试编译
mvn clean install -DskipTests
```

---

## 🔐 模块一：spring-security-demo（Session 认证）

基于 Spring Security 的传统 Session 认证方式，适用于传统的 Web 应用。

### 核心特性

- ✅ 基于内存的用户存储
- ✅ BCrypt 密码加密
- ✅ Session 会话管理
- ✅ 自定义登录接口
- ✅ 角色权限控制

### 运行项目

```bash
cd spring-security-demo
mvn spring-boot:run
```

### 默认用户

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `123456` | `USER`, `ADMIN` |
| `user` | `123456` | `USER` |

### API 接口

| 接口 | 方法 | 描述 | 权限 |
|------|------|------|------|
| `/api/auth/login` | POST | 用户登录 | 公开 |
| `/api/auth/logout` | POST | 用户登出 | 已认证 |
| `/api/test/user/info` | GET | 获取当前用户信息 | 已认证 |

### 测试示例

```bash
# 1. 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  -c cookies.txt

# 2. 获取用户信息（使用 Session Cookie）
curl -X GET http://localhost:8080/api/test/user/info \
  -b cookies.txt

# 3. 登出
curl -X POST http://localhost:8080/api/auth/logout \
  -b cookies.txt
```

---

## 🎫 模块二：spring-jwt-demo（JWT 认证）

基于 JWT（JSON Web Token）的无状态认证方式，适用于前后端分离应用和微服务架构。

### 核心特性

- ✅ JWT Token 生成与验证
- ✅ 无状态认证（不依赖 Session）
- ✅ Token 自动续期支持
- ✅ 自定义认证过滤器
- ✅ 跨域支持

### 运行项目

```bash
cd spring-jwt-demo
mvn spring-boot:run
```

### 默认用户

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `123456` | `USER`, `ADMIN` |
| `user` | `123456` | `USER` |

### API 接口

| 接口 | 方法 | 描述 | 权限 |
|------|------|------|------|
| `/api/auth/login` | POST | 用户登录，返回 JWT Token | 公开 |
| `/api/auth/user` | GET | 获取当前用户信息 | 已认证 |

### JWT 配置

```yaml
jwt:
  secret: mySecretKeyForJwtTokenGenerationThatShouldBeAtLeast256BitsLong
  expiration: 86400000  # Token 有效期：24小时（毫秒）
```

### 测试示例

```bash
# 1. 登录获取 Token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo "Token: $TOKEN"

# 2. 访问受保护接口
curl -X GET http://localhost:8080/user/info \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📖 技术栈

### 核心框架

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.2 | 基础框架 |
| Spring Security | 6.x | 安全框架 |
| JWT | 0.12.6 | JSON Web Token |

### 开发工具

| 工具 | 说明 |
|------|------|
| Lombok | 代码简化 |
| Maven | 构建工具 |

---

## 🔧 核心代码解析

### 1. Session 认证流程

```
┌─────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   客户端     │────▶│  AuthController │────▶│AuthenticationManager│
└─────────────┘     └─────────────────┘     └─────────────────┘
                                                        │
                                                        ▼
                                               ┌─────────────────┐
                                               │  SecurityContext │
                                               │  （存储认证信息）  │
                                               └─────────────────┘
                                                        │
┌─────────────┐     ┌─────────────────┐                │
│   客户端     │◀────│   Session Cookie  │◀───────────────┘
└─────────────┘     └─────────────────┘
```

### 2. JWT 认证流程

```
┌─────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   客户端     │────▶│  AuthController │────▶│AuthenticationManager│
└─────────────┘     └─────────────────┘     └─────────────────┘
                                                        │
                                                        ▼
                                               ┌─────────────────┐
                                               │    JwtUtils     │
                                               │  （生成 Token）  │
                                               └─────────────────┘
                                                        │
┌─────────────┐     ┌─────────────────┐                │
│   客户端     │◀────│   JWT Token      │◀───────────────┘
└─────────────┘     └─────────────────┘
        │
        │ 携带 Token 请求
        ▼
┌─────────────────┐     ┌─────────────────┐
│JwtAuthentication│────▶│  JwtUtils       │
│    Filter       │     │ （验证 Token）   │
└─────────────────┘     └─────────────────┘
```

---

## 📝 学习要点

### Spring Security 核心概念

1. **Authentication（认证）**：验证用户身份的过程
2. **Authorization（授权）**：确定用户能访问哪些资源
3. **SecurityContext**：存储当前线程的认证信息
4. **Filter Chain**：请求处理的安全过滤器链

### Session vs JWT 对比

| 特性 | Session | JWT |
|------|---------|-----|
| 存储位置 | 服务端内存 | 客户端本地 |
| 扩展性 | 需要共享 Session | 天然支持分布式 |
| 性能 | 需要查询数据库/缓存 | 本地验证即可 |
| 安全性 | 较好（服务端控制） | 需要防止 Token 泄露 |
| 适用场景 | 传统 Web 应用 | 前后端分离、微服务 |

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本项目
2. 创建你的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交你的修改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开一个 Pull Request

---

## 📄 许可证

本项目基于 [MIT](LICENSE) 许可证开源。

---

## 💖 致谢

感谢 Spring 团队提供的优秀框架，让 Java 开发变得更加简单和高效！

---

> 如果这个项目对你有帮助，请给个 ⭐ Star 支持一下吧！

