# 学生管理系统 - 项目设计文档

## 1. 系统概述

面向初级用户的学生管理系统，采用前后端不分离架构（Spring Boot + Thymeleaf），提供学生信息、课程、成绩的完整管理功能。

## 2. 系统架构

```mermaid
flowchart TD
    subgraph 表现层
        A[Thymeleaf 模板引擎]
        B[Bootstrap 5 + 自定义CSS]
    end
    
    subgraph 控制层
        C[StudentController]
        D[CourseController]
        E[ScoreController]
        F[UserController]
        G[DashboardController]
    end
    
    subgraph 业务层
        H[StudentService]
        I[CourseService]
        J[ScoreService]
        K[UserService]
        L[LogService]
    end
    
    subgraph 数据层
        M[StudentMapper]
        N[CourseMapper]
        O[ScoreMapper]
        P[UserMapper]
        Q[OperationLogMapper]
    end
    
    subgraph 数据库
        R[(MySQL 8.3)]
    end
    
    A --> C & D & E & F & G
    C --> H
    D --> I
    E --> J
    F --> K
    G --> H & I & J
    H & I & J & K & L --> M & N & O & P & Q
    M & N & O & P & Q --> R
```

## 3. ER 图

```mermaid
erDiagram
    SYS_USER ||--o{ OPERATION_LOG : creates
    STUDENT ||--o{ SCORE : has
    COURSE ||--o{ SCORE : contains
    TB_CLASS ||--o{ STUDENT : contains
    
    SYS_USER {
        bigint id
        varchar username
        varchar password
        varchar real_name
        varchar email
        tinyint role
        tinyint status
        datetime created_at
        datetime updated_at
    }
    
    TB_CLASS {
        bigint id
        varchar class_name
        varchar grade
        varchar major
        varchar department
        datetime created_at
    }
    
    STUDENT {
        bigint id
        varchar student_no
        varchar name
        tinyint gender
        date birth_date
        varchar phone
        varchar email
        varchar address
        bigint class_id
        tinyint status
        datetime created_at
        datetime updated_at
    }
    
    COURSE {
        bigint id
        varchar course_code
        varchar course_name
        decimal credit
        int hours
        tinyint course_type
        varchar teacher
        tinyint status
        datetime created_at
    }
    
    SCORE {
        bigint id
        bigint student_id
        bigint course_id
        decimal score
        varchar semester
        tinyint status
        datetime created_at
        datetime updated_at
    }
    
    OPERATION_LOG {
        bigint id
        bigint user_id
        varchar module
        varchar operation
        varchar method
        varchar params
        varchar ip
        tinyint status
        varchar error_msg
        bigint cost_time
        datetime created_at
    }
```

## 4. 接口清单

### 4.1 用户模块 (UserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /login | 登录页面 |
| POST | /login | 执行登录 |
| GET | /logout | 退出登录 |
| GET | /user/list | 用户列表页 |
| GET | /user/add | 新增用户页 |
| POST | /user/save | 保存用户 |
| GET | /user/edit/{id} | 编辑用户页 |
| POST | /user/update | 更新用户 |
| POST | /user/delete/{id} | 删除用户 |

### 4.2 学生模块 (StudentController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /student/list | 学生列表页 |
| GET | /student/add | 新增学生页 |
| POST | /student/save | 保存学生 |
| GET | /student/edit/{id} | 编辑学生页 |
| POST | /student/update | 更新学生 |
| POST | /student/delete/{id} | 删除学生 |
| GET | /student/detail/{id} | 学生详情页 |

### 4.3 课程模块 (CourseController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /course/list | 课程列表页 |
| GET | /course/add | 新增课程页 |
| POST | /course/save | 保存课程 |
| GET | /course/edit/{id} | 编辑课程页 |
| POST | /course/update | 更新课程 |
| POST | /course/delete/{id} | 删除课程 |

### 4.4 成绩模块 (ScoreController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /score/list | 成绩列表页 |
| GET | /score/add | 新增成绩页 |
| POST | /score/save | 保存成绩 |
| GET | /score/edit/{id} | 编辑成绩页 |
| POST | /score/update | 更新成绩 |
| POST | /score/delete/{id} | 删除成绩 |
| GET | /score/student/{studentId} | 学生成绩单 |
| GET | /score/statistics | 成绩统计页 |

### 4.5 班级模块 (ClassController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /class/list | 班级列表页 |
| GET | /class/add | 新增班级页 |
| POST | /class/save | 保存班级 |
| GET | /class/edit/{id} | 编辑班级页 |
| POST | /class/update | 更新班级 |
| POST | /class/delete/{id} | 删除班级 |

### 4.6 仪表盘 (DashboardController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | / | 首页仪表盘 |
| GET | /dashboard | 仪表盘页面 |

## 5. UI/UX 规范

### 5.1 色彩体系
```css
:root {
    --primary-color: #4A90D9;      /* 主色调 - 学院蓝 */
    --primary-hover: #357ABD;      /* 主色悬停 */
    --success-color: #52C41A;      /* 成功绿 */
    --warning-color: #FAAD14;      /* 警告黄 */
    --danger-color: #FF4D4F;       /* 危险红 */
    --text-primary: #1F2937;       /* 主文字 */
    --text-secondary: #6B7280;     /* 次要文字 */
    --bg-primary: #F8FAFC;         /* 主背景 */
    --bg-card: #FFFFFF;            /* 卡片背景 */
    --border-color: #E5E7EB;       /* 边框色 */
}
```

### 5.2 字体规范
- 主字体：`-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Microsoft YaHei"`
- 标题字号：24px / 20px / 16px
- 正文字号：14px
- 辅助文字：12px

### 5.3 间距规范
- 页面边距：24px
- 卡片内边距：20px
- 元素间距：16px / 12px / 8px

### 5.4 圆角规范
- 卡片圆角：8px
- 按钮圆角：6px
- 输入框圆角：4px

### 5.5 阴影规范
- 卡片阴影：`0 2px 8px rgba(0, 0, 0, 0.08)`
- 悬停阴影：`0 4px 16px rgba(0, 0, 0, 0.12)`

## 6. 非功能需求

### 6.1 性能要求
- 页面加载时间 < 2秒
- 数据库查询响应 < 500ms
- 支持 100 并发用户

### 6.2 安全要求
- 密码 BCrypt 加密存储
- Session 会话管理
- SQL 注入防护（MyBatis-Plus 参数化查询）
- XSS 防护（Thymeleaf 自动转义）

### 6.3 可维护性
- 代码注释覆盖率 > 30%
- 统一异常处理
- 操作日志记录

## 7. 开发环境配置

### 7.1 必需软件
- JDK 21
- MySQL 8.3
- Maven 3.9+
- IDE: IntelliJ IDEA / VS Code

### 7.2 数据库配置
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/student_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
```

## 8. 项目进度安排

### 8.1 总体时间规划

| 阶段 | 任务 | 工期 | 交付物 | 负责人 |
|------|------|------|--------|--------|
| 第一阶段 | 数据库设计与创建 | 1天 | schema.sql, ER图 | 数据库工程师 |
| 第二阶段 | 后端基础架构搭建 | 1天 | 实体类、Mapper、配置类 | 后端工程师 |
| 第三阶段 | 核心功能开发 | 3天 | Service、Controller | 后端工程师 |
| 第四阶段 | 前端页面开发 | 2天 | HTML模板、CSS、JS | 前端工程师 |
| 第五阶段 | 测试与优化 | 1天 | 测试报告、优化文档 | 测试工程师 |
| **总计** | | **8天** | | |

### 8.2 详细任务分解

#### 第一阶段：数据库设计与创建（1天）

**任务清单：**
- [ ] 需求分析和表结构设计（2小时）
- [ ] 创建数据库和表结构（2小时）
- [ ] 设计表关系和外键约束（1小时）
- [ ] 编写初始化数据脚本（2小时）
- [ ] 测试数据库完整性（1小时）

**交付物：**
- schema.sql（数据库初始化脚本）
- ER图（实体关系图）
- 数据字典文档

**验收标准：**
- 所有表符合第三范式
- 外键约束正确建立
- 初始数据完整且合理

#### 第二阶段：后端基础架构搭建（1天）

**任务清单：**
- [ ] 创建 Spring Boot 项目（1小时）
- [ ] 配置 MyBatis-Plus（1小时）
- [ ] 创建实体类（Entity）（2小时）
- [ ] 创建 Mapper 接口（2小时）
- [ ] 配置全局异常处理（1小时）
- [ ] 配置日志和拦截器（1小时）

**交付物：**
- 项目基础框架
- 实体类和 Mapper
- 配置类

**验收标准：**
- 项目可正常启动
- 数据库连接成功
- 基础配置完整

#### 第三阶段：核心功能开发（3天）

**Day 1：用户和学生模块**
- [ ] UserService 和 UserController（2小时）
- [ ] StudentService 和 StudentController（3小时）
- [ ] 登录功能和拦截器（2小时）
- [ ] 单元测试（1小时）

**Day 2：课程和成绩模块**
- [ ] CourseService 和 CourseController（2小时）
- [ ] ScoreService 和 ScoreController（3小时）
- [ ] 成绩统计功能（2小时）
- [ ] 单元测试（1小时）

**Day 3：班级和日志模块**
- [ ] ClazzService 和 ClazzController（2小时）
- [ ] OperationLogService（1小时）
- [ ] AOP 日志切面（2小时）
- [ ] 仪表盘统计（2小时）
- [ ] 集成测试（1小时）

**交付物：**
- 完整的业务逻辑层
- 完整的控制器层
- 单元测试和集成测试

**验收标准：**
- 所有 API 接口正常工作
- 测试覆盖率 > 60%
- 无严重 Bug

#### 第四阶段：前端页面开发（2天）

**Day 1：基础页面**
- [ ] 登录页面（1小时）
- [ ] 布局模板（2小时）
- [ ] 仪表盘页面（2小时）
- [ ] 学生管理页面（3小时）

**Day 2：功能页面**
- [ ] 课程管理页面（2小时）
- [ ] 成绩管理页面（3小时）
- [ ] 班级和用户管理页面（2小时）
- [ ] 样式优化和响应式调整（1小时）

**交付物：**
- 完整的 HTML 模板
- CSS 样式文件
- JavaScript 交互脚本

**验收标准：**
- 所有页面正常显示
- 交互功能完整
- 响应式布局正常

#### 第五阶段：测试与优化（1天）

**任务清单：**
- [ ] 功能测试（2小时）
- [ ] 性能测试（2小时）
- [ ] 安全测试（1小时）
- [ ] Bug 修复（2小时）
- [ ] 文档完善（1小时）

**交付物：**
- 测试报告
- Bug 修复记录
- 完整的项目文档

**验收标准：**
- 无严重和高危 Bug
- 性能指标达标
- 文档完整

### 8.3 里程碑

| 里程碑 | 日期 | 标志 |
|--------|------|------|
| M1：数据库完成 | Day 1 | 数据库可正常使用 |
| M2：后端框架完成 | Day 2 | 项目可正常启动 |
| M3：核心功能完成 | Day 5 | 所有 API 可用 |
| M4：前端完成 | Day 7 | 所有页面可访问 |
| M5：项目交付 | Day 8 | 通过验收测试 |

### 8.4 风险管理

| 风险 | 概率 | 影响 | 应对措施 |
|------|------|------|----------|
| 技术难点延期 | 中 | 高 | 提前技术预研，准备备选方案 |
| 需求变更 | 低 | 中 | 严格需求评审，控制变更范围 |
| 人员变动 | 低 | 高 | 代码规范化，文档完整 |
| 环境问题 | 中 | 中 | 使用 Docker 统一环境 |

## 9. 质量保障措施

### 9.1 代码质量保障

#### 9.1.1 代码规范

**命名规范：**
- 类名：大驼峰命名（PascalCase），如 `StudentController`
- 方法名：小驼峰命名（camelCase），如 `getStudentList`
- 变量名：小驼峰命名，如 `studentName`
- 常量名：全大写下划线分隔，如 `MAX_PAGE_SIZE`
- 包名：全小写，如 `com.school.student.service`

**注释规范：**
- 类注释：说明类的功能和职责
- 方法注释：说明方法的功能、参数、返回值
- 复杂逻辑注释：说明算法思路和关键步骤
- 注释覆盖率要求：≥ 30%

**代码示例：**
```java
/**
 * 学生服务类
 * 提供学生信息的增删改查和统计功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    /**
     * 分页查询学生列表（含班级信息）
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词（学号或姓名）
     * @param classId 班级ID，可为空
     * @param status 学生状态，可为空
     * @return 分页结果
     */
    public IPage<Student> pageList(int pageNum, int pageSize, String keyword, 
                                   Long classId, Integer status) {
        return baseMapper.selectPageWithClass(
            new Page<>(pageNum, pageSize), keyword, classId, status);
    }
}
```

#### 9.1.2 代码审查

**审查流程：**
1. 开发人员自查（Self Review）
2. 同行评审（Peer Review）
3. 技术负责人审查（Tech Lead Review）

**审查清单：**
- [ ] 代码符合命名规范
- [ ] 注释完整且准确
- [ ] 无明显性能问题
- [ ] 无安全漏洞
- [ ] 异常处理完整
- [ ] 日志记录合理
- [ ] 单元测试覆盖

#### 9.1.3 静态代码分析

**工具：**
- SonarQube：代码质量分析
- Checkstyle：代码风格检查
- SpotBugs：Bug 检测

**质量指标：**
- 代码重复率 < 5%
- 圈复杂度 < 15
- 代码异味 = 0
- 安全漏洞 = 0

### 9.2 测试保障

#### 9.2.1 单元测试

**要求：**
- 测试覆盖率 ≥ 60%
- 核心业务逻辑覆盖率 ≥ 80%
- 使用 JUnit 5 + Mockito

**示例：**
```java
@SpringBootTest
class StudentServiceTest {
    
    @Autowired
    private StudentService studentService;
    
    @Test
    @DisplayName("测试分页查询学生列表")
    void testPageList() {
        IPage<Student> page = studentService.pageList(1, 10, null, null, null);
        assertNotNull(page);
        assertTrue(page.getTotal() > 0);
    }
}
```

#### 9.2.2 集成测试

**测试范围：**
- API 接口测试
- 数据库操作测试
- 事务测试
- 异常处理测试

**工具：**
- Spring Boot Test
- MockMvc
- TestContainers

#### 9.2.3 功能测试

**测试用例：**
- 正常流程测试
- 异常流程测试
- 边界值测试
- 兼容性测试

**测试矩阵：**

| 功能模块 | 测试用例数 | 通过率要求 |
|----------|-----------|-----------|
| 用户管理 | 15 | 100% |
| 学生管理 | 20 | 100% |
| 课程管理 | 15 | 100% |
| 成绩管理 | 25 | 100% |
| 班级管理 | 10 | 100% |

#### 9.2.4 性能测试

**性能指标：**
- 页面加载时间 < 2秒
- API 响应时间 < 500ms
- 数据库查询时间 < 200ms
- 并发用户数 ≥ 100

**测试工具：**
- JMeter：压力测试
- Chrome DevTools：前端性能分析

### 9.3 安全保障

#### 9.3.1 安全措施

**认证和授权：**
- Session 会话管理
- 登录拦截器
- 密码 BCrypt 加密

**数据安全：**
- SQL 注入防护（MyBatis-Plus 参数化查询）
- XSS 防护（Thymeleaf 自动转义）
- CSRF 防护（Spring Security）

**日志审计：**
- 操作日志记录
- 异常日志记录
- 登录日志记录

#### 9.3.2 安全测试

**测试项目：**
- [ ] SQL 注入测试
- [ ] XSS 攻击测试
- [ ] CSRF 攻击测试
- [ ] 权限绕过测试
- [ ] 敏感信息泄露测试

### 9.4 文档保障

#### 9.4.1 文档要求

**必需文档：**
- [ ] README.md（项目说明）
- [ ] project_design.md（项目设计）
- [ ] API 文档（接口说明）
- [ ] 数据库文档（表结构说明）
- [ ] 部署文档（部署指南）

**文档质量标准：**
- 内容完整准确
- 格式规范统一
- 及时更新维护
- 易于理解使用

#### 9.4.2 代码注释

**注释覆盖率：**
- 总体注释覆盖率 ≥ 30%
- 公共 API 注释覆盖率 = 100%
- 复杂逻辑注释覆盖率 ≥ 80%

**注释内容：**
- 类的功能和职责
- 方法的功能、参数、返回值
- 复杂算法的思路
- 重要业务规则的说明

### 9.5 持续集成

#### 9.5.1 CI/CD 流程

```mermaid
graph LR
    A[代码提交] --> B[代码检查]
    B --> C[单元测试]
    C --> D[构建镜像]
    D --> E[集成测试]
    E --> F[部署测试环境]
    F --> G[自动化测试]
    G --> H{测试通过?}
    H -->|是| I[部署生产环境]
    H -->|否| J[通知开发人员]
```

#### 9.5.2 质量门禁

**代码提交前：**
- [ ] 代码格式化
- [ ] 本地单元测试通过
- [ ] 代码自查完成

**合并前：**
- [ ] 代码审查通过
- [ ] 单元测试覆盖率达标
- [ ] 静态代码分析通过
- [ ] 集成测试通过

**发布前：**
- [ ] 功能测试通过
- [ ] 性能测试通过
- [ ] 安全测试通过
- [ ] 文档更新完成

### 9.6 监控和反馈

#### 9.6.1 运行监控

**监控指标：**
- 系统可用性 ≥ 99.9%
- 错误率 < 0.1%
- 平均响应时间 < 500ms
- CPU 使用率 < 70%
- 内存使用率 < 80%

**监控工具：**
- Spring Boot Actuator
- Prometheus
- Grafana

#### 9.6.2 问题反馈

**反馈渠道：**
- Issue 跟踪系统
- 用户反馈表单
- 日志分析

**处理流程：**
1. 问题记录和分类
2. 优先级评估
3. 分配处理人员
4. 问题修复和验证
5. 用户反馈和关闭

### 9.7 质量度量

#### 9.7.1 质量指标

| 指标 | 目标值 | 实际值 | 状态 |
|------|--------|--------|------|
| 代码注释覆盖率 | ≥ 30% | - | 待测量 |
| 单元测试覆盖率 | ≥ 60% | - | 待测量 |
| Bug 密度 | < 5个/千行 | - | 待测量 |
| 代码重复率 | < 5% | - | 待测量 |
| 性能达标率 | 100% | - | 待测量 |

#### 9.7.2 质量报告

**报告内容：**
- 质量指标统计
- 问题分析和总结
- 改进建议和计划
- 风险评估和预警

**报告频率：**
- 每日构建报告
- 每周质量报告
- 每月总结报告
- 项目结束报告

## 10. 开发环境配置
