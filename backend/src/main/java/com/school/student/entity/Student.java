package com.school.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生实体类
 * 对应数据库表 tb_student
 * 存储学生的基本信息和状态
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Data
@TableName("tb_student")
public class Student {
    
    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学号，唯一标识 */
    private String studentNo;
    
    /** 学生姓名 */
    private String name;
    
    /** 性别: 1-男, 2-女 */
    private Integer gender;
    
    /** 出生日期 */
    private LocalDate birthDate;
    
    /** 联系电话 */
    private String phone;
    
    /** 电子邮箱 */
    private String email;
    
    /** 家庭住址 */
    private String address;
    
    /** 所属班级ID，外键关联 tb_class */
    private Long classId;
    
    /** 学生状态: 0-休学, 1-在读, 2-毕业, 3-退学 */
    private Integer status;
    
    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /** 更新时间，插入和更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /** 班级名称（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private String className;
    
    /**
     * 获取性别名称
     * 将性别代码转换为中文显示
     * 
     * @return 性别名称（男/女）
     */
    public String getGenderName() {
        if (gender == null) return "";
        return gender == 1 ? "男" : "女";
    }
    
    /**
     * 获取状态名称
     * 将状态代码转换为中文显示
     * 
     * @return 状态名称（休学/在读/毕业/退学）
     */
    public String getStatusName() {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "休学";
            case 1 -> "在读";
            case 2 -> "毕业";
            case 3 -> "退学";
            default -> "未知";
        };
    }
}
