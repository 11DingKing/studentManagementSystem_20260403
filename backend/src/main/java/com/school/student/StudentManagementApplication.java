package com.school.student;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学生管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.school.student.mapper")
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
        System.out.println("========================================");
        System.out.println("  学生管理系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  默认账号: admin / admin123");
        System.out.println("========================================");
    }
}
