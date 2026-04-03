-- =====================================================
-- 学生管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.3
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- 注意: 数据库由Docker自动创建，此脚本仅创建表结构和初始数据
-- =====================================================

-- 设置客户端字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- =====================================================
-- 1. 用户表 (sys_user)
-- =====================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色: 0-管理员, 1-教师, 2-学生',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    INDEX idx_status (status),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 2. 班级表 (tb_class)
-- =====================================================
DROP TABLE IF EXISTS tb_class;
CREATE TABLE tb_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    grade VARCHAR(20) NOT NULL COMMENT '年级(如: 2024级)',
    major VARCHAR(50) NOT NULL COMMENT '专业',
    department VARCHAR(50) NOT NULL COMMENT '院系',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_class_name (class_name),
    INDEX idx_grade (grade),
    INDEX idx_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- =====================================================
-- 3. 学生表 (tb_student)
-- =====================================================
DROP TABLE IF EXISTS tb_student;
CREATE TABLE tb_student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_no VARCHAR(20) NOT NULL COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT NOT NULL DEFAULT 1 COMMENT '性别: 1-男, 2-女',
    birth_date DATE DEFAULT NULL COMMENT '出生日期',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    address VARCHAR(200) DEFAULT NULL COMMENT '家庭住址',
    class_id BIGINT DEFAULT NULL COMMENT '班级ID',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-休学, 1-在读, 2-毕业, 3-退学',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_no (student_no),
    INDEX idx_name (name),
    INDEX idx_class_id (class_id),
    INDEX idx_status (status),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES tb_class(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- =====================================================
-- 4. 课程表 (tb_course)
-- =====================================================
DROP TABLE IF EXISTS tb_course;
CREATE TABLE tb_course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_code VARCHAR(20) NOT NULL COMMENT '课程编号',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit DECIMAL(3,1) NOT NULL DEFAULT 0.0 COMMENT '学分',
    hours INT NOT NULL DEFAULT 0 COMMENT '学时',
    course_type TINYINT NOT NULL DEFAULT 1 COMMENT '课程类型: 1-必修, 2-选修, 3-公共课',
    teacher VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-停开, 1-开设',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_course_code (course_code),
    INDEX idx_course_name (course_name),
    INDEX idx_course_type (course_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- =====================================================
-- 5. 成绩表 (tb_score)
-- =====================================================
DROP TABLE IF EXISTS tb_score;
CREATE TABLE tb_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    score DECIMAL(5,2) DEFAULT NULL COMMENT '成绩',
    semester VARCHAR(20) NOT NULL COMMENT '学期(如: 2024-2025-1)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-无效, 1-有效',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_course_semester (student_id, course_id, semester),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_semester (semester),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES tb_student(id) ON DELETE CASCADE,
    CONSTRAINT fk_score_course FOREIGN KEY (course_id) REFERENCES tb_course(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩表';

-- =====================================================
-- 6. 操作日志表 (sys_operation_log)
-- =====================================================
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT DEFAULT NULL COMMENT '操作用户ID',
    username VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    module VARCHAR(50) NOT NULL COMMENT '操作模块',
    operation VARCHAR(100) NOT NULL COMMENT '操作描述',
    method VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    params TEXT DEFAULT NULL COMMENT '请求参数',
    ip VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-失败, 1-成功',
    error_msg TEXT DEFAULT NULL COMMENT '错误信息',
    cost_time BIGINT DEFAULT 0 COMMENT '耗时(毫秒)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_module (module),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- =====================================================
-- 初始数据
-- =====================================================

-- 插入默认管理员 (密码: admin123, BCrypt加密)
INSERT INTO sys_user (username, password, real_name, email, role, status) VALUES
('admin', '$2a$10$3ZRPua0Z6JvtqB2ucGY6l.WVDXiGAROmWtpg2Cm/T22EeGSI57AcC', '系统管理员', 'admin@school.edu', 0, 1),
('teacher01', '$2a$10$3ZRPua0Z6JvtqB2ucGY6l.WVDXiGAROmWtpg2Cm/T22EeGSI57AcC', '张老师', 'zhang@school.edu', 1, 1);

-- 插入班级数据
INSERT INTO tb_class (class_name, grade, major, department) VALUES
('计算机2401班', '2024级', '计算机科学与技术', '信息工程学院'),
('计算机2402班', '2024级', '计算机科学与技术', '信息工程学院'),
('软件2401班', '2024级', '软件工程', '信息工程学院'),
('数学2401班', '2024级', '数学与应用数学', '理学院'),
('物理2401班', '2024级', '应用物理学', '理学院');

-- 插入学生数据
INSERT INTO tb_student (student_no, name, gender, birth_date, phone, email, address, class_id, status) VALUES
('2024010101', '张三', 1, '2005-03-15', '13800138001', 'zhangsan@stu.edu', '北京市海淀区', 1, 1),
('2024010102', '李四', 1, '2005-06-20', '13800138002', 'lisi@stu.edu', '上海市浦东新区', 1, 1),
('2024010103', '王芳', 2, '2005-09-10', '13800138003', 'wangfang@stu.edu', '广州市天河区', 1, 1),
('2024010201', '赵明', 1, '2005-01-25', '13800138004', 'zhaoming@stu.edu', '深圳市南山区', 2, 1),
('2024010202', '刘洋', 2, '2005-12-08', '13800138005', 'liuyang@stu.edu', '杭州市西湖区', 2, 1),
('2024020101', '陈静', 2, '2005-04-18', '13800138006', 'chenjing@stu.edu', '成都市武侯区', 3, 1),
('2024020102', '周强', 1, '2005-07-22', '13800138007', 'zhouqiang@stu.edu', '重庆市渝北区', 3, 1),
('2024030101', '吴敏', 2, '2005-11-30', '13800138008', 'wumin@stu.edu', '南京市鼓楼区', 4, 1),
('2024040101', '郑伟', 1, '2005-02-14', '13800138009', 'zhengwei@stu.edu', '武汉市洪山区', 5, 1);

-- 插入课程数据
INSERT INTO tb_course (course_code, course_name, credit, hours, course_type, teacher, status) VALUES
('CS101', '计算机导论', 3.0, 48, 1, '李教授', 1),
('CS102', '程序设计基础', 4.0, 64, 1, '王教授', 1),
('CS201', '数据结构', 4.0, 64, 1, '张教授', 1),
('CS202', '数据库原理', 3.5, 56, 1, '刘教授', 1),
('CS301', '操作系统', 4.0, 64, 1, '陈教授', 1),
('MA101', '高等数学', 5.0, 80, 1, '赵教授', 1),
('MA102', '线性代数', 3.0, 48, 1, '钱教授', 1),
('EN101', '大学英语', 2.0, 32, 3, '孙老师', 1),
('PE101', '体育', 1.0, 32, 3, '周老师', 1),
('CS401', '人工智能导论', 3.0, 48, 2, '吴教授', 1);

-- 插入成绩数据
INSERT INTO tb_score (student_id, course_id, score, semester, status) VALUES
(1, 1, 85.5, '2024-2025-1', 1),
(1, 2, 92.0, '2024-2025-1', 1),
(1, 6, 78.5, '2024-2025-1', 1),
(1, 7, 88.0, '2024-2025-1', 1),
(1, 8, 82.0, '2024-2025-1', 1),
(2, 1, 78.0, '2024-2025-1', 1),
(2, 2, 85.5, '2024-2025-1', 1),
(2, 6, 72.0, '2024-2025-1', 1),
(2, 7, 80.0, '2024-2025-1', 1),
(3, 1, 90.0, '2024-2025-1', 1),
(3, 2, 95.5, '2024-2025-1', 1),
(3, 6, 88.0, '2024-2025-1', 1),
(4, 1, 82.0, '2024-2025-1', 1),
(4, 2, 79.5, '2024-2025-1', 1),
(5, 1, 88.5, '2024-2025-1', 1),
(5, 2, 91.0, '2024-2025-1', 1),
(6, 1, 76.0, '2024-2025-1', 1),
(6, 2, 83.0, '2024-2025-1', 1),
(7, 1, 94.0, '2024-2025-1', 1),
(7, 2, 89.5, '2024-2025-1', 1);
