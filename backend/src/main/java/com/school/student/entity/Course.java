package com.school.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 * 对应数据库表 tb_course
 * 存储课程的基本信息和状态
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Data
@TableName("tb_course")
public class Course {
    
    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 课程编号，唯一标识 */
    private String courseCode;
    
    /** 课程名称 */
    private String courseName;
    
    /** 学分 */
    private BigDecimal credit;
    
    /** 学时 */
    private Integer hours;
    
    /** 课程类型: 1-必修, 2-选修, 3-公共课 */
    private Integer courseType;
    
    /** 授课教师 */
    private String teacher;
    
    /** 课程状态: 0-停开, 1-开设 */
    private Integer status;
    
    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 获取课程类型名称
     * 将课程类型代码转换为中文显示
     * 
     * @return 课程类型名称（必修/选修/公共课）
     */
    public String getCourseTypeName() {
        if (courseType == null) return "";
        return switch (courseType) {
            case 1 -> "必修";
            case 2 -> "选修";
            case 3 -> "公共课";
            default -> "未知";
        };
    }
    
    /**
     * 获取课程状态名称
     * 将状态代码转换为中文显示
     * 
     * @return 状态名称（开设/停开）
     */
    public String getStatusName() {
        if (status == null) return "";
        return status == 1 ? "开设" : "停开";
    }
}
