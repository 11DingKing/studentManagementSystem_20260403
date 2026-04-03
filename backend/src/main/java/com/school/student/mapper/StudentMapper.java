package com.school.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.student.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 学生 Mapper
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    /**
     * 分页查询学生列表（含班级名称）
     */
    @Select("""
        <script>
        SELECT s.*, c.class_name
        FROM tb_student s
        LEFT JOIN tb_class c ON s.class_id = c.id
        <where>
            <if test="keyword != null and keyword != ''">
                AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                     OR s.name LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="classId != null">
                AND s.class_id = #{classId}
            </if>
            <if test="status != null">
                AND s.status = #{status}
            </if>
        </where>
        ORDER BY s.created_at DESC
        </script>
    """)
    IPage<Student> selectPageWithClass(Page<Student> page, 
                                       @Param("keyword") String keyword,
                                       @Param("classId") Long classId,
                                       @Param("status") Integer status);
    
    /**
     * 根据ID查询学生（含班级名称）
     */
    @Select("""
        SELECT s.*, c.class_name
        FROM tb_student s
        LEFT JOIN tb_class c ON s.class_id = c.id
        WHERE s.id = #{id}
    """)
    Student selectByIdWithClass(@Param("id") Long id);
    
    /**
     * 查询所有学生（下拉选择用）
     */
    @Select("SELECT id, student_no, name FROM tb_student WHERE status = 1 ORDER BY student_no")
    List<Student> selectAllForSelect();
}
