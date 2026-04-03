package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.OperationLog;
import com.school.student.mapper.OperationLogMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务
 */
@Service
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> {
    
    /**
     * 异步保存日志
     */
    @Async
    public void saveLogAsync(OperationLog log) {
        this.save(log);
    }
    
    /**
     * 分页查询日志
     */
    public IPage<OperationLog> pageList(int pageNum, int pageSize, String module, String keyword) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(OperationLog::getOperation, keyword)
                   .or()
                   .like(OperationLog::getUsername, keyword);
        }
        wrapper.orderByDesc(OperationLog::getCreatedAt);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }
}
