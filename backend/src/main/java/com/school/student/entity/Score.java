package com.school.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩实体类
 * 对应数据库表 tb_score
 * 存储学生的课程成绩信息
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Data
@TableName("tb_score")
public class Score {
    
    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生ID，外键关联 tb_student */
    private Long studentId;
    
    /** 课程ID，外键关联 tb_course */
    private Long courseId;
    
    /** 成绩分数 */
    private BigDecimal score;
    
    /** 学期（如：2024-2025-1） */
    private String semester;
    
    /** 成绩状态: 0-无效, 1-有效 */
    private Integer status;
    
    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /** 更新时间，插入和更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /** 学生学号（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private String studentNo;
    
    /** 学生姓名（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private String studentName;
    
    /** 课程编号（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private String courseCode;
    
    /** 课程名称（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private String courseName;
    
    /** 学分（非数据库字段，用于关联查询结果） */
    @TableField(exist = false)
    private BigDecimal credit;
    
    /**
     * 获取成绩等级
     * 根据分数判断成绩等级
     * 
     * @return 成绩等级（优秀/良好/中等/及格/不及格）
     */
    public String getScoreLevel() {
        if (score == null) return "未录入";
        double s = score.doubleValue();
        // 90分以上为优秀
        if (s >= 90) return "优秀";
        // 80-89分为良好
        if (s >= 80) return "良好";
        // 70-79分为中等
        if (s >= 70) return "中等";
        // 60-69分为及格
        if (s >= 60) return "及格";
        // 60分以下为不及格
        return "不及格";
    }
}
