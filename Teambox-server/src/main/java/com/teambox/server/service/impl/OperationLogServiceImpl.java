package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.teambox.server.entity.OperationLog;
import com.teambox.server.mapper.OperationLogMapper;
import com.teambox.server.service.OperationLogService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {
    private final OperationLogMapper logMapper;

    public OperationLogServiceImpl(OperationLogMapper logMapper) { this.logMapper = logMapper; }

    @Override
    public void log(Long userId, String username, String action, String targetType, Long targetId, String detail) {
        OperationLog l = new OperationLog();
        l.setUserId(userId); l.setUsername(username); l.setAction(action);
        l.setTargetType(targetType); l.setTargetId(targetId); l.setDetail(detail);
        l.setCreateTime(LocalDateTime.now());
        logMapper.insert(l);
    }

    @Override
    public List<OperationLog> getLogs(int page, int size, String action, Long userId2) {
        var pageObj = new Page<OperationLog>(page, size);
        var w = new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreateTime);
        if (action != null) w.eq(OperationLog::getAction, action);
        if (userId2 != null) w.eq(OperationLog::getUserId, userId2);
        return logMapper.selectPage(pageObj, w).getRecords();
    }
}
