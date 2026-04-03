package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.Clazz;
import com.school.student.mapper.ClazzMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 班级服务类
 * 提供班级信息的增删改查和统计功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class ClazzService extends ServiceImpl<ClazzMapper, Clazz> {
    
    /**
     * 查询班级列表（含学生数量）
     * 通过关联查询获取每个班级的学生人数统计
     * 
     * @return 班级列表，包含学生数量字段
     */
    public List<Clazz> listWithStudentCount() {
        return baseMapper.selectListWithStudentCount();
    }
    
    /**
     * 查询所有班级（下拉选择用）
     * 按创建时间倒序排列，用于表单中的班级选择下拉框
     * 
     * @return 班级列表
     */
    public List<Clazz> listAll() {
        // 构建查询条件：按创建时间倒序
        return this.list(new LambdaQueryWrapper<Clazz>()
                .orderByDesc(Clazz::getCreatedAt));
    }
    
    /**
     * 保存班级信息
     * 根据ID判断是新增还是更新操作，并记录操作日志
     * 
     * @param clazz 班级对象
     * @return 保存是否成功
     */
    public boolean saveClazz(Clazz clazz) {
        // 判断是新增还是更新
        if (clazz.getId() == null) {
            log.info("新增班级: {}", clazz.getClassName());
        } else {
            log.info("更新班级: {}", clazz.getClassName());
        }
        // 使用 MyBatis-Plus 的 saveOrUpdate 方法自动判断
        return this.saveOrUpdate(clazz);
    }
    
    /**
     * 删除班级
     * 删除前记录日志，便于追踪
     * 
     * @param id 班级ID
     * @return 删除是否成功
     */
    public boolean deleteClazz(Long id) {
        // 先查询班级信息用于日志记录
        Clazz clazz = this.getById(id);
        if (clazz != null) {
            log.info("删除班级: {}", clazz.getClassName());
        }
        return this.removeById(id);
    }
    
    /**
     * 检查班级名称是否存在
     * 用于新增和编辑时的唯一性校验
     * 
     * @param className 班级名称
     * @param excludeId 排除的班级ID（编辑时排除自身）
     * @return 是否存在同名班级
     */
    public boolean existsByClassName(String className, Long excludeId) {
        // 构建查询条件
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Clazz::getClassName, className);
        // 编辑时排除当前记录
        if (excludeId != null) {
            wrapper.ne(Clazz::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
}
