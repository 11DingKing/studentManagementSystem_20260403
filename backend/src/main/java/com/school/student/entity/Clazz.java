package com.school.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 班级实体类
 * 对应数据库表 tb_class
 * 存储班级的基本信息
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Data
@TableName("tb_class")
public class Clazz {
    
    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 班级名称（如：计算机2401班） */
    private String className;
    
    /** 年级（如：2024） */
    private String grade;
    
    /** 专业（如：计算机科学与技术） */
    private String major;
    
    /** 院系（如：计算机学院） */
    private String department;
    
    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /** 班级学生数量（非数据库字段，用于统计查询结果） */
    @TableField(exist = false)
    private Integer studentCount;
}
