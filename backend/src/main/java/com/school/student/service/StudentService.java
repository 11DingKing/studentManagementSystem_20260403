package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.Student;
import com.school.student.mapper.StudentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 学生服务类
 * 提供学生信息的增删改查和统计功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    /**
     * 分页查询学生列表（含班级信息）
     * 支持多条件组合查询：关键词、班级、状态
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词（学号或姓名），可为空
     * @param classId 班级ID，可为空
     * @param status 学生状态（0-休学, 1-在读, 2-毕业, 3-退学），可为空
     * @return 分页结果，包含学生列表和分页信息
     */
    public IPage<Student> pageList(int pageNum, int pageSize, String keyword, Long classId, Integer status) {
        // 调用自定义 Mapper 方法，关联查询班级信息
        return baseMapper.selectPageWithClass(new Page<>(pageNum, pageSize), keyword, classId, status);
    }
    
    /**
     * 根据ID查询学生（含班级信息）
     * 用于详情页面展示，包含关联的班级名称
     * 
     * @param id 学生ID
     * @return 学生对象，包含班级信息
     */
    public Student getByIdWithClass(Long id) {
        return baseMapper.selectByIdWithClass(id);
    }
    
    /**
     * 查询所有学生（下拉选择用）
     * 用于成绩录入等场景的学生选择下拉框
     * 
     * @return 学生列表，仅包含ID、学号、姓名等基本信息
     */
    public List<Student> listAllForSelect() {
        return baseMapper.selectAllForSelect();
    }
    
    /**
     * 保存学生信息
     * 根据ID判断是新增还是更新操作，并记录操作日志
     * 
     * @param student 学生对象
     * @return 保存是否成功
     */
    public boolean saveStudent(Student student) {
        // 判断是新增还是更新，记录不同的日志
        if (student.getId() == null) {
            log.info("新增学生: {} - {}", student.getStudentNo(), student.getName());
        } else {
            log.info("更新学生: {} - {}", student.getStudentNo(), student.getName());
        }
        // 使用 MyBatis-Plus 的 saveOrUpdate 方法自动判断
        return this.saveOrUpdate(student);
    }
    
    /**
     * 删除学生
     * 删除前记录日志，便于追踪
     * 注意：删除学生前应检查是否有关联的成绩记录
     * 
     * @param id 学生ID
     * @return 删除是否成功
     */
    public boolean deleteStudent(Long id) {
        // 先查询学生信息用于日志记录
        Student student = this.getById(id);
        if (student != null) {
            log.info("删除学生: {} - {}", student.getStudentNo(), student.getName());
        }
        return this.removeById(id);
    }
    
    /**
     * 检查学号是否存在
     * 用于新增和编辑时的唯一性校验
     * 
     * @param studentNo 学号
     * @param excludeId 排除的学生ID（编辑时排除自身）
     * @return 是否存在相同学号
     */
    public boolean existsByStudentNo(String studentNo, Long excludeId) {
        // 构建查询条件
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, studentNo);
        // 编辑时排除当前记录
        if (excludeId != null) {
            wrapper.ne(Student::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
    
    /**
     * 统计学生总数
     * 用于仪表盘数据展示
     * 
     * @return 学生总数
     */
    public long countTotal() {
        return this.count();
    }
    
    /**
     * 统计在读学生数
     * 用于仪表盘数据展示，仅统计状态为1（在读）的学生
     * 
     * @return 在读学生数
     */
    public long countActive() {
        return this.count(new LambdaQueryWrapper<Student>().eq(Student::getStatus, 1));
    }
}
