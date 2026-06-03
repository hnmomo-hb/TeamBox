package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.entity.OperationLog;
import com.teambox.server.service.OperationLogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {
    private final OperationLogService logService;

    public LogController(OperationLogService logService) { this.logService = logService; }

    @GetMapping
    public Result<List<OperationLog>> getLogs(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "20") int size,
                                               @RequestParam(required = false) String action,
                                               @RequestParam(required = false) Long userId) {
        return Result.success(logService.getLogs(page, size, action, userId));
    }
}
