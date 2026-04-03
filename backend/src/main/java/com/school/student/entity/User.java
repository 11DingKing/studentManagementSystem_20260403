package com.school.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String realName;
    
    private String email;
    
    /** 角色: 0-管理员, 1-教师 */
    private Integer role;
    
    /** 状态: 0-禁用, 1-启用 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 角色名称（非数据库字段）
    @TableField(exist = false)
    private String roleName;
    
    public String getRoleName() {
        if (role == null) return "";
        return switch (role) {
            case 0 -> "管理员";
            case 1 -> "教师";
            default -> "未知";
        };
    }
    
    public String getStatusName() {
        if (status == null) return "";
        return status == 1 ? "启用" : "禁用";
    }
}
