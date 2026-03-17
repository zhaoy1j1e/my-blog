# MyBlog Backend

基于 Spring Boot 3.x 的博客后端项目

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.0
- **MyBatis-Plus**: 3.5.5
- **PostgreSQL**: 42.7.1
- **Maven**: 3.x
- **SLF4J + Logback**: 日志框架
- **Lombok**: 简化Java代码

## 项目特性

- 统一的响应格式封装
- 全局异常处理
- 跨域支持
- MyBatis-Plus集成
- 日志分级管理
- 参数校验
- 逻辑删除支持

## 项目结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/myblog/
│   │   │   ├── config/              # 配置类
│   │   │   │   └── CorsConfig.java  # 跨域配置
│   │   │   ├── controller/          # 控制器层
│   │   │   │   └── HealthController.java  # 健康检查
│   │   │   ├── service/             # 服务层
│   │   │   │   └── impl/          # 服务实现
│   │   │   ├── mapper/             # 数据访问层
│   │   │   ├── entity/             # 实体类
│   │   │   ├── dto/                # 数据传输对象
│   │   │   ├── vo/                 # 视图对象
│   │   │   ├── common/             # 公共类
│   │   │   │   └── Result.java     # 统一响应结果
│   │   │   └── exception/          # 异常处理
│   │   │       ├── GlobalExceptionHandler.java  # 全局异常处理器
│   │   │       └── BusinessException.java      # 业务异常
│   │   ├── resources/
│   │   │   ├── mapper/             # MyBatis映射文件
│   │   │   ├── application.yml     # 应用配置
│   │   │   └── logback-spring.xml # 日志配置
│   │   └── MyBlogApplication.java # 主启动类
│   └── test/                      # 测试代码
├── pom.xml                        # Maven配置
├── README.md                      # 项目说明
└── .gitignore                     # Git忽略文件
```

## 核心模块说明

### 1. 统一响应处理 ([Result.java](src/main/java/com/myblog/common/Result.java))

提供统一的API响应格式，包含成功和失败的静态方法。

### 2. 全局异常处理 ([GlobalExceptionHandler.java](src/main/java/com/myblog/exception/GlobalExceptionHandler.java))

- 业务异常处理
- 参数校验异常处理
- 系统异常处理
- 统一错误响应格式

### 3. 跨域配置 ([CorsConfig.java](src/main/java/com/myblog/config/CorsConfig.java))

支持前后端分离开发，允许跨域请求。

### 4. 健康检查接口 ([HealthController.java](src/main/java/com/myblog/controller/HealthController.java))

提供应用健康状态检查接口。

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.x
- PostgreSQL 12+

### 数据库配置

1. 创建数据库

```sql
CREATE DATABASE myblog;
```

2. 修改 [application.yml](src/main/resources/application.yml) 中的数据库连接信息

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/myblog
    username: postgres
    password: 123456
```

### 运行项目

#### 使用Maven命令

```bash
# 进入项目目录
cd backend

# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

#### 使用IDE

1. 使用IntelliJ IDEA或Eclipse打开项目
2. 等待Maven依赖下载完成
3. 运行 [MyBlogApplication.java](src/main/java/com/myblog/MyBlogApplication.java) 主类

### 访问接口

- 健康检查: http://localhost:8080/api/health
- API基础路径: http://localhost:8080/api

## 配置说明

### application.yml

#### 服务器配置

```yaml
server:
  port: 8080                    # 服务端口
  servlet:
    context-path: /api            # API上下文路径
```

#### 数据源配置

```yaml
spring:
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://localhost:5432/myblog
    username: postgres
    password: 123456
    hikari:
      maximum-pool-size: 10       # 最大连接池大小
      minimum-idle: 5            # 最小空闲连接数
      connection-timeout: 30000   # 连接超时时间
```

#### MyBatis-Plus配置

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true  # 下划线转驼峰
    log-impl: org.apache.ibatis.logging.slf4j.Slf4jImpl  # 日志实现
  global-config:
    db-config:
      id-type: auto                    # 主键自增
      logic-delete-field: deleted        # 逻辑删除字段
      logic-delete-value: 1             # 逻辑删除值
      logic-not-delete-value: 0         # 逻辑未删除值
```

#### 日志配置

```yaml
logging:
  level:
    root: INFO
    com.myblog: DEBUG                 # 应用日志级别
    com.baomidou.mybatisplus: DEBUG      # MyBatis-Plus日志级别
  file:
    name: logs/myblog.log             # 日志文件路径
    max-size: 10MB                   # 单个日志文件最大大小
    max-history: 30                   # 日志文件保留天数
    total-size-cap: 1GB               # 日志文件总大小限制
```

## 日志

- 应用日志: `logs/myblog.log`
- 错误日志: `logs/myblog-error.log`
- 日志级别: DEBUG（开发环境）

## 开发规范

### 分层架构

- **Controller层**: 处理HTTP请求，参数校验，调用Service层
- **Service层**: 业务逻辑处理，事务管理
- **Mapper层**: 数据库操作，继承BaseMapper
- **Entity**: 数据库实体类，使用Lombok简化代码
- **DTO**: 数据传输对象，用于接收前端参数
- **VO**: 视图对象，用于返回前端数据

### 命名规范

- Controller: `*Controller.java`
- Service: `*Service.java` / `*ServiceImpl.java`
- Mapper: `*Mapper.java`
- Entity: `*.java`
- DTO: `*DTO.java`
- VO: `*VO.java`

### 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 异常处理

使用 `BusinessException` 抛出业务异常：

```java
throw new BusinessException("用户不存在");
throw new BusinessException(400, "参数错误");
```

## 环境问题说明

### 当前系统环境

- Java版本: 1.8.0_381
- Maven: 未安装

### 解决方案

#### 方案1: 安装Java 17和Maven

1. 下载并安装Java 17: https://adoptium.net/
2. 下载并安装Maven: https://maven.apache.org/download.cgi
3. 配置环境变量

#### 方案2: 使用IDE运行

推荐使用IntelliJ IDEA，IDE会自动配置Java版本和Maven。

## API接口文档

### 健康检查

**接口**: `GET /api/health`

**响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "application": "MyBlog Backend",
    "version": "1.0.0"
  }
}
```

## 待实现功能

- 用户管理模块
- 文章管理模块
- 评论管理模块
- 分类标签管理
- 文件上传功能
- 权限认证（JWT）
- 缓存集成（Redis）

## 贡献指南

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目采用 MIT 许可证
