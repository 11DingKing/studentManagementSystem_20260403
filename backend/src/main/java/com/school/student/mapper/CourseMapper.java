package com.school.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.school.student.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 课程 Mapper
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
    
    /**
     * 查询所有课程（下拉选择用）
     */
    @Select("SELECT id, course_code, course_name FROM tb_course WHERE status = 1 ORDER BY course_code")
    List<Course> selectAllForSelect();
}
