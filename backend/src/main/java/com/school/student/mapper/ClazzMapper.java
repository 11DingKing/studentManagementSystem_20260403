package com.school.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.school.student.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 班级 Mapper
 */
@Mapper
public interface ClazzMapper extends BaseMapper<Clazz> {
    
    /**
     * 查询班级列表（含学生数量）
     */
    @Select("""
        SELECT c.*, 
               (SELECT COUNT(*) FROM tb_student s WHERE s.class_id = c.id) as student_count
        FROM tb_class c
        ORDER BY c.created_at DESC
    """)
    List<Clazz> selectListWithStudentCount();
}
