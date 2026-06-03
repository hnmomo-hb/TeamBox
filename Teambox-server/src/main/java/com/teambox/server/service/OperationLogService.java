package com.teambox.server.service;

import com.teambox.server.entity.OperationLog;
import java.util.List;

public interface OperationLogService {
    void log(Long userId, String username, String action, String targetType, Long targetId, String detail);
    List<OperationLog> getLogs(int page, int size, String action, Long userId2);
}
