package com.school.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.student.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

/**
 * 成绩 Mapper
 */
@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
    
    /**
     * 分页查询成绩列表（含学生和课程信息）
     */
    @Select("""
        <script>
        SELECT sc.*, 
               s.student_no, s.name as student_name,
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        LEFT JOIN tb_student s ON sc.student_id = s.id
        LEFT JOIN tb_course c ON sc.course_id = c.id
        <where>
            <if test="keyword != null and keyword != ''">
                AND (s.student_no LIKE CONCAT('%', #{keyword}, '%') 
                     OR s.name LIKE CONCAT('%', #{keyword}, '%')
                     OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="semester != null and semester != ''">
                AND sc.semester = #{semester}
            </if>
            <if test="courseId != null">
                AND sc.course_id = #{courseId}
            </if>
        </where>
        ORDER BY sc.created_at DESC
        </script>
    """)
    IPage<Score> selectPageWithDetail(Page<Score> page,
                                      @Param("keyword") String keyword,
                                      @Param("semester") String semester,
                                      @Param("courseId") Long courseId);
    
    /**
     * 查询学生成绩单
     */
    @Select("""
        SELECT sc.*, 
               s.student_no, s.name as student_name,
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        LEFT JOIN tb_student s ON sc.student_id = s.id
        LEFT JOIN tb_course c ON sc.course_id = c.id
        WHERE sc.student_id = #{studentId}
        ORDER BY sc.semester DESC, c.course_code
    """)
    List<Score> selectByStudentId(@Param("studentId") Long studentId);
    
    /**
     * 根据ID查询成绩（含详情）
     */
    @Select("""
        SELECT sc.*, 
               s.student_no, s.name as student_name,
               c.course_code, c.course_name, c.credit
        FROM tb_score sc
        LEFT JOIN tb_student s ON sc.student_id = s.id
        LEFT JOIN tb_course c ON sc.course_id = c.id
        WHERE sc.id = #{id}
    """)
    Score selectByIdWithDetail(@Param("id") Long id);
    
    /**
     * 查询所有学期
     */
    @Select("SELECT DISTINCT semester FROM tb_score ORDER BY semester DESC")
    List<String> selectAllSemesters();
    
    /**
     * 成绩统计 - 按课程
     */
    @Select("""
        SELECT c.course_name,
               COUNT(*) as total_count,
               AVG(sc.score) as avg_score,
               MAX(sc.score) as max_score,
               MIN(sc.score) as min_score,
               SUM(CASE WHEN sc.score >= 60 THEN 1 ELSE 0 END) as pass_count
        FROM tb_score sc
        LEFT JOIN tb_course c ON sc.course_id = c.id
        WHERE sc.status = 1
        GROUP BY sc.course_id, c.course_name
        ORDER BY avg_score DESC
    """)
    List<Map<String, Object>> selectStatisticsByCourse();
    
    /**
     * 成绩分布统计
     */
    @Select("""
        SELECT 
            SUM(CASE WHEN score >= 90 THEN 1 ELSE 0 END) as excellent,
            SUM(CASE WHEN score >= 80 AND score < 90 THEN 1 ELSE 0 END) as good,
            SUM(CASE WHEN score >= 70 AND score < 80 THEN 1 ELSE 0 END) as medium,
            SUM(CASE WHEN score >= 60 AND score < 70 THEN 1 ELSE 0 END) as pass,
            SUM(CASE WHEN score < 60 THEN 1 ELSE 0 END) as fail
        FROM tb_score
        WHERE status = 1
    """)
    Map<String, Object> selectScoreDistribution();
}
