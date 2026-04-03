package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.Course;
import com.school.student.mapper.CourseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

/**
 * 课程服务类
 * 提供课程信息的增删改查和统计功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class CourseService extends ServiceImpl<CourseMapper, Course> {
    
    /**
     * 分页查询课程列表
     * 支持多条件组合查询：关键词、课程类型
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词（课程编号、课程名称或教师），可为空
     * @param courseType 课程类型（1-必修, 2-选修, 3-实践），可为空
     * @return 分页结果，包含课程列表和分页信息
     */
    public IPage<Course> pageList(int pageNum, int pageSize, String keyword, Integer courseType) {
        // 构建查询条件
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        // 关键词模糊查询：课程编号、课程名称、教师
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Course::getCourseCode, keyword)
                   .or()
                   .like(Course::getCourseName, keyword)
                   .or()
                   .like(Course::getTeacher, keyword);
        }
        // 课程类型精确查询
        if (courseType != null) {
            wrapper.eq(Course::getCourseType, courseType);
        }
        // 按创建时间倒序排列
        wrapper.orderByDesc(Course::getCreatedAt);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }
    
    /**
     * 查询所有课程（下拉选择用）
     * 用于成绩录入等场景的课程选择下拉框
     * 
     * @return 课程列表，仅包含ID、课程编号、课程名称等基本信息
     */
    public List<Course> listAllForSelect() {
        return baseMapper.selectAllForSelect();
    }
    
    /**
     * 保存课程信息
     * 根据ID判断是新增还是更新操作，并记录操作日志
     * 
     * @param course 课程对象
     * @return 保存是否成功
     */
    public boolean saveCourse(Course course) {
        // 判断是新增还是更新，记录不同的日志
        if (course.getId() == null) {
            log.info("新增课程: {} - {}", course.getCourseCode(), course.getCourseName());
        } else {
            log.info("更新课程: {} - {}", course.getCourseCode(), course.getCourseName());
        }
        // 使用 MyBatis-Plus 的 saveOrUpdate 方法自动判断
        return this.saveOrUpdate(course);
    }
    
    /**
     * 删除课程
     * 删除前记录日志，便于追踪
     * 注意：删除课程前应检查是否有关联的成绩记录
     * 
     * @param id 课程ID
     * @return 删除是否成功
     */
    public boolean deleteCourse(Long id) {
        // 先查询课程信息用于日志记录
        Course course = this.getById(id);
        if (course != null) {
            log.info("删除课程: {} - {}", course.getCourseCode(), course.getCourseName());
        }
        return this.removeById(id);
    }
    
    /**
     * 检查课程编号是否存在
     * 用于新增和编辑时的唯一性校验
     * 
     * @param courseCode 课程编号
     * @param excludeId 排除的课程ID（编辑时排除自身）
     * @return 是否存在相同课程编号
     */
    public boolean existsByCourseCode(String courseCode, Long excludeId) {
        // 构建查询条件
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getCourseCode, courseCode);
        // 编辑时排除当前记录
        if (excludeId != null) {
            wrapper.ne(Course::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
    
    /**
     * 统计课程总数
     * 用于仪表盘数据展示
     * 
     * @return 课程总数
     */
    public long countTotal() {
        return this.count();
    }
    
    /**
     * 统计开设课程数
     * 用于仪表盘数据展示，仅统计状态为1（开设）的课程
     * 
     * @return 开设课程数
     */
    public long countActive() {
        return this.count(new LambdaQueryWrapper<Course>().eq(Course::getStatus, 1));
    }
}
