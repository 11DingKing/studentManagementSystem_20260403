# 学生管理系统

面向初级用户的学生管理系统，采用前后端不分离架构（Spring Boot + Thymeleaf）。

## 📋 项目简介

本系统是一个完整的学生信息管理平台，提供学生、课程、成绩、班级等核心功能的管理，适合学校教务管理使用。

## 🚀 快速启动 How to Run

### 方式一：Docker Compose（推荐）

最简单的启动方式，自动配置 MySQL 和应用：

```bash
# 1. 克隆或下载项目

# 2. 启动所有服务
docker-compose up -d

# 3. 查看日志（等待约60秒）
docker-compose logs -f app

# 4. 看到以下信息表示启动成功：
#    学生管理系统启动成功!
#    访问地址: http://localhost:8081
```

**访问系统：** http://localhost:8081

**停止服务：**
```bash
docker-compose down
```

### 方式二：本地开发环境

#### 1. 环境准备

- JDK 21
- MySQL 8.3
- Maven 3.9+

#### 2. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source backend/sql/schema.sql
```

#### 3. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8&useUnicode=true&connectionCollation=utf8mb4_unicode_ci
    username: root
    password: your_password  # 修改为你的数据库密码
```

#### 4. 启动应用

```bash
cd backend
mvn spring-boot:run
```

访问：http://localhost:8081

## 默认账号

- 用户名：`admin`
- 密码：`admin123`

## 题目内容

开发一个面向初级用户的学生管理系统，采用前后端不分离的开发架构。系统需满足以下技术要求：使用MySQL 8.3作为数据库管理系统，基于JDK 21环境进行开发。项目实施分为两个主要阶段：第一阶段，完成数据库的设计与创建，包括但不限于学生信息表、课程表、成绩表等必要数据表的结构设计、字段定义、关系建立及初始数据准备；第二阶段，基于已创建的数据库，进行详细的项目规划，包括系统功能模块划分、界面原型设计、技术架构选型、开发流程制定、项目进度安排及质量保障措施。确保数据库设计符合第三范式，项目规划文档应包含功能需求分析、非功能需求说明、系统架构图、模块关系图及开发环境配置指南。

### 技术栈

- **后端**: Java 21 + Spring Boot 3.2 + MyBatis-Plus 3.5
- **前端**: Thymeleaf + Bootstrap 5 + Bootstrap Icons
- **数据库**: MySQL 8.3
- **构建工具**: Maven 3.9+
- **容器化**: Docker + Docker Compose

### 功能模块

- ✅ **用户管理** - 登录/登出、用户CRUD、角色权限
- ✅ **学生管理** - 学生信息CRUD、详情查看、班级关联
- ✅ **课程管理** - 课程信息CRUD、类型分类
- ✅ **成绩管理** - 成绩录入/查询/统计、成绩单、分布分析
- ✅ **班级管理** - 班级信息CRUD、学生统计
- ✅ **操作日志** - AOP自动记录所有增删改操作
- ✅ **仪表盘** - 数据统计概览、快捷操作入口



## 📁 项目结构

```
student-management-system/
├── backend/                        # 后端项目
│   ├── docs/                       # 文档目录
│   │   └── project_design.md      # 项目设计文档（ER图、架构图）
│   ├── sql/                        # SQL脚本
│   │   ├── schema.sql             # 数据库初始化脚本
│   │   └── fix_charset.sql        # 字符集修复脚本
│   ├── src/main/java/com/school/student/
│   │   ├── annotation/            # 自定义注解
│   │   ├── aspect/                # AOP切面
│   │   ├── config/                # 配置类
│   │   ├── controller/            # 控制器层
│   │   ├── entity/                # 实体类
│   │   ├── exception/             # 异常处理
│   │   ├── interceptor/           # 拦截器
│   │   ├── mapper/                # 数据访问层
│   │   ├── service/               # 业务逻辑层
│   │   └── StudentManagementApplication.java
│   ├── src/main/resources/
│   │   ├── static/                # 静态资源
│   │   │   ├── css/style.css
│   │   │   └── js/app.js
│   │   ├── templates/             # Thymeleaf模板
│   │   │   ├── class/            # 班级管理页面
│   │   │   ├── course/           # 课程管理页面
│   │   │   ├── log/              # 日志管理页面
│   │   │   ├── score/            # 成绩管理页面
│   │   │   ├── student/          # 学生管理页面
│   │   │   ├── user/             # 用户管理页面
│   │   │   ├── dashboard.html    # 仪表盘
│   │   │   ├── layout.html       # 布局模板
│   │   │   ├── login.html        # 登录页
│   │   │   └── error.html        # 错误页
│   │   └── application.yml       # 应用配置
│   ├── Dockerfile                 # Docker镜像构建文件
│   └── pom.xml                    # Maven配置
├── docker-compose.yml             # Docker Compose配置
├── .gitignore                     # Git忽略文件
└── README.md                      # 项目说明（本文件）
```

## 🗄️ 数据库设计

系统包含以下数据表：

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| sys_user | 用户表 | 用户名、密码、角色、状态 |
| tb_class | 班级表 | 班级名称、年级、专业、院系 |
| tb_student | 学生表 | 学号、姓名、性别、班级、状态 |
| tb_course | 课程表 | 课程编号、名称、学分、学时 |
| tb_score | 成绩表 | 学生、课程、成绩、学期 |
| sys_operation_log | 操作日志表 | 用户、模块、操作、IP |

详细的 ER 图和表结构请参考 `backend/docs/project_design.md`。

### 初始数据

系统会自动初始化以下示例数据：

- 👥 **用户**: 2个（admin, teacher01）
- 🏫 **班级**: 5个（计算机2401班、软件2401班等）
- 👨‍🎓 **学生**: 9名（张三、李四、王芳等）
- 📚 **课程**: 10门（计算机导论、数据结构等）
- 📝 **成绩**: 20条记录

## 🎨 系统特点

### 工程质量

- ✅ **标准分层架构** - Controller → Service → Mapper → Entity
- ✅ **全局异常处理** - 统一异常拦截和错误提示
- ✅ **操作日志记录** - AOP切面自动记录所有操作
- ✅ **登录拦截器** - Session会话管理
- ✅ **参数校验** - @Valid注解验证
- ✅ **密码加密** - BCrypt安全加密

### UI/UX设计

- 🎨 **现代化设计** - 学院蓝主色调（#4A90D9）
- 📱 **响应式布局** - 支持桌面和移动端
- 🎯 **卡片式设计** - 清晰的视觉层次
- 📊 **数据可视化** - 成绩分布、统计图表
- ⚡ **交互反馈** - Hover效果、Loading状态

## 🐛 常见问题

### 1. 中文乱码问题

**症状：** 旧数据显示乱码，但新增数据正常

**原因：** 旧数据以错误编码存入数据库

**解决方案：** 完全重建数据库（数据会丢失，但会自动初始化示例数据）

```bash
# 停止并删除所有容器和数据卷
docker-compose down -v

# 重新构建并启动
docker-compose build --no-cache
docker-compose up -d

# 查看日志
docker-compose logs -f app
```

**说明：** 
- 重建会删除所有数据
- 系统会自动初始化示例数据（9名学生、10门课程等）
- 新数据将以正确的编码存储
- 整个过程约需 1-2 分钟

**验证修复：**
- ✅ 右上角用户名显示：`系统管理员`
- ✅ 学生姓名：`张三`、`李四`、`王芳` 等
- ✅ 班级名称：`计算机2401班` 等

### 2. MySQL 启动失败：Table 'mysql.component' doesn't exist

**症状：** MySQL 容器无法启动，日志显示 `Table 'mysql.component' doesn't exist`

**原因：** MySQL 数据卷损坏或版本不兼容

**解决方案：**

```bash
# 方法一：完全清理数据卷（推荐）
docker-compose down -v
docker volume prune -f
docker-compose up -d

# 方法二：手动删除数据卷
docker volume ls  # 查看所有卷
docker volume rm student-management-system_mysql_data  # 删除 MySQL 数据卷
docker-compose up -d

# 方法三：使用简化版配置
docker-compose -f docker-compose.simple.yml down -v
docker-compose -f docker-compose.simple.yml up -d
```

**说明：** 删除数据卷会清空所有数据，但系统会自动重新初始化。

### 3. 数据库连接失败

检查 MySQL 是否启动，端口是否正确（默认3306）。

```bash
# 查看容器状态
docker-compose ps

# 查看数据库日志
docker-compose logs mysql
```

### 3. 数据库连接失败

检查 MySQL 是否启动，端口是否正确（默认3306）。

```bash
# 查看容器状态
docker-compose ps

# 查看数据库日志
docker-compose logs mysql
```

### 4. 端口被占用

修改 `docker-compose.yml` 中的端口：

```yaml
services:
  mysql:
    ports:
      - "3307:3306"  # 改为其他端口
  
  app:
    ports:
      - "8082:8081"  # 改为其他端口（注意：容器内部端口保持8081）
```

### 5. Docker 启动失败

**检查步骤：**

```bash
# 1. 查看详细错误
docker-compose logs mysql

# 2. 检查端口占用
# Windows
netstat -ano | findstr :3306
# Linux/Mac
lsof -i :3306

# 3. 完全清理后重试
docker-compose down -v
docker system prune -f
docker-compose up -d

# 4. 如果 MySQL 启动失败，尝试简化版配置
docker-compose -f docker-compose.simple.yml up -d
```

**常见原因：**
- 端口 3306 被占用（关闭其他 MySQL 或修改端口）
- 数据卷损坏（使用 `docker-compose down -v` 清理）
- Docker 版本过低（建议 Docker 20.10+, Docker Compose 2.0+）

确保 Docker 和 Docker Compose 已正确安装：

```bash
docker --version
docker-compose --version
```

建议版本：Docker 20.10+, Docker Compose 2.0+

### 6. 登录失败

默认账号密码：`admin` / `admin123`

如需重置密码，执行：

```bash
docker-compose exec mysql mysql -uroot -proot -e "
UPDATE student_db.sys_user 
SET password = '\$2a\$10\$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH' 
WHERE username = 'admin';"
```

## 🛠️ 常用命令

### Docker 管理

```bash
# 启动服务
docker-compose up -d

# 停止服务
docker-compose down

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f app
docker-compose logs -f mysql

# 重启服务
docker-compose restart

# 重新构建
docker-compose build --no-cache

# 完全清理（删除数据）
docker-compose down -v
```

### 数据库管理

```bash
# 进入 MySQL 容器
docker-compose exec mysql bash

# 连接数据库
docker-compose exec mysql mysql -uroot -proot student_db

# 备份数据库
docker-compose exec mysql mysqldump -uroot -proot student_db > backup.sql

# 恢复数据库
docker-compose exec -T mysql mysql -uroot -proot student_db < backup.sql

# 查看字符集
docker-compose exec mysql mysql -uroot -proot -e "SHOW VARIABLES LIKE 'character%';"
```

## 🔧 开发指南

### 添加新功能

1. 在 `backend/src/main/java/com/school/student/entity/` 创建实体类
2. 在 `mapper/` 包创建 Mapper 接口
3. 在 `service/` 包创建 Service 类
4. 在 `controller/` 包创建 Controller
5. 在 `backend/src/main/resources/templates/` 创建页面模板

### 修改数据库

1. 修改 `backend/sql/schema.sql`
2. 重建数据库：
   ```bash
   docker-compose down -v
   docker-compose up -d
   ```

### 日志配置

修改 `backend/src/main/resources/application.yml`：

```yaml
logging:
  level:
    com.school.student: debug  # 应用日志
    com.baomidou.mybatisplus: debug  # SQL日志
```

## 📝 API 文档

系统采用前后端不分离架构，所有接口返回 HTML 页面。

主要路由：

| 模块 | 路径 | 说明 |
|------|------|------|
| 登录 | /login | 登录页面 |
| 首页 | / | 仪表盘 |
| 学生 | /student/list | 学生列表 |
| 课程 | /course/list | 课程列表 |
| 成绩 | /score/list | 成绩列表 |
| 班级 | /class/list | 班级列表 |
| 用户 | /user/list | 用户列表 |
| 日志 | /log/list | 操作日志 |

详细接口清单请参考 `backend/docs/project_design.md`。

## 🔒 安全配置

### 生产环境建议

1. **修改默认密码**
   - 修改 `docker-compose.yml` 中的 MySQL 密码
   - 修改数据库中的管理员密码

2. **关闭调试日志**
   - 修改 `application.yml` 中的日志级别为 `info`

3. **启用 HTTPS**
   - 配置 SSL 证书
   - 使用 Nginx 反向代理

4. **资源限制**
   在 `docker-compose.yml` 中添加：
   ```yaml
   services:
     app:
       deploy:
         resources:
           limits:
             cpus: '1'
             memory: 1G
   ```

## 📄 License

MIT License

## 👥 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

如有问题，请提交 Issue 或联系项目维护者。
