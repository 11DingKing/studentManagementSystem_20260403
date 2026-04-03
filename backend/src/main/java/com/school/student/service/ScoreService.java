package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.Score;
import com.school.student.mapper.ScoreMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 成绩服务类
 * 提供成绩信息的增删改查、统计分析功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class ScoreService extends ServiceImpl<ScoreMapper, Score> {
    
    /**
     * 分页查询成绩列表（含学生和课程信息）
     * 支持多条件组合查询：关键词、学期、课程
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词（学号或姓名），可为空
     * @param semester 学期筛选，可为空
     * @param courseId 课程ID筛选，可为空
     * @return 分页结果，包含成绩列表和分页信息
     */
    public IPage<Score> pageList(int pageNum, int pageSize, String keyword, String semester, Long courseId) {
        // 调用自定义 Mapper 方法，关联查询学生和课程信息
        return baseMapper.selectPageWithDetail(new Page<>(pageNum, pageSize), keyword, semester, courseId);
    }
    
    /**
     * 查询学生成绩单
     * 获取指定学生的所有成绩记录，用于成绩单页面
     * 
     * @param studentId 学生ID
     * @return 成绩列表，包含课程信息
     */
    public List<Score> listByStudentId(Long studentId) {
        return baseMapper.selectByStudentId(studentId);
    }
    
    /**
     * 根据ID查询成绩（含详情）
     * 用于编辑页面，包含学生和课程的详细信息
     * 
     * @param id 成绩ID
     * @return 成绩对象，包含学生和课程信息
     */
    public Score getByIdWithDetail(Long id) {
        return baseMapper.selectByIdWithDetail(id);
    }
    
    /**
     * 查询所有学期
     * 用于筛选下拉框，获取系统中所有不重复的学期
     * 
     * @return 学期列表（如：2024-2025-1）
     */
    public List<String> listAllSemesters() {
        return baseMapper.selectAllSemesters();
    }
    
    /**
     * 保存成绩信息
     * 根据ID判断是新增还是更新操作，并记录操作日志
     * 
     * @param score 成绩对象
     * @return 保存是否成功
     */
    public boolean saveScore(Score score) {
        // 判断是新增还是更新，记录不同的日志
        if (score.getId() == null) {
            log.info("新增成绩: 学生ID={}, 课程ID={}, 成绩={}", 
                    score.getStudentId(), score.getCourseId(), score.getScore());
        } else {
            log.info("更新成绩: ID={}, 成绩={}", score.getId(), score.getScore());
        }
        // 使用 MyBatis-Plus 的 saveOrUpdate 方法自动判断
        return this.saveOrUpdate(score);
    }
    
    /**
     * 删除成绩
     * 删除前记录日志，便于追踪
     * 
     * @param id 成绩ID
     * @return 删除是否成功
     */
    public boolean deleteScore(Long id) {
        // 先查询成绩信息用于日志记录
        Score score = this.getById(id);
        if (score != null) {
            log.info("删除成绩: ID={}", id);
        }
        return this.removeById(id);
    }
    
    /**
     * 检查成绩是否已存在
     * 用于新增和编辑时的唯一性校验
     * 同一学生、同一课程、同一学期只能有一条成绩记录
     * 
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     * @param excludeId 排除的成绩ID（编辑时排除自身）
     * @return 是否存在重复成绩
     */
    public boolean existsScore(Long studentId, Long courseId, String semester, Long excludeId) {
        // 构建查询条件：学生、课程、学期三者组合唯一
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStudentId, studentId)
               .eq(Score::getCourseId, courseId)
               .eq(Score::getSemester, semester);
        // 编辑时排除当前记录
        if (excludeId != null) {
            wrapper.ne(Score::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
    
    /**
     * 成绩统计 - 按课程
     * 统计每门课程的平均分、最高分、最低分、及格率等
     * 
     * @return 统计结果列表
     */
    public List<Map<String, Object>> statisticsByCourse() {
        return baseMapper.selectStatisticsByCourse();
    }
    
    /**
     * 成绩分布统计
     * 统计各分数段的人数分布（优秀、良好、中等、及格、不及格）
     * 
     * @return 分布统计结果
     */
    public Map<String, Object> scoreDistribution() {
        return baseMapper.selectScoreDistribution();
    }
    
    /**
     * 统计成绩总数
     * 用于仪表盘数据展示
     * 
     * @return 成绩记录总数
     */
    public long countTotal() {
        return this.count();
    }
}
