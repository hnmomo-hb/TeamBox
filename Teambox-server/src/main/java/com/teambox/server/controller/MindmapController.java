package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.MindmapSaveRequest;
import com.teambox.server.entity.MindmapData;
import com.teambox.server.service.MindmapService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mindmaps")
public class MindmapController {

    private final MindmapService mindmapService;
    private final CurrentUserUtil currentUserUtil;

    public MindmapController(MindmapService mindmapService, CurrentUserUtil currentUserUtil) {
        this.mindmapService = mindmapService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/{resourceId}")
    public Result<MindmapData> getData(@PathVariable Long resourceId) {
        return Result.success(mindmapService.getByResourceId(resourceId));
    }

    @PutMapping("/{resourceId}")
    public Result<MindmapData> saveData(@PathVariable Long resourceId,
                                        @RequestBody MindmapSaveRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(mindmapService.save(resourceId, userId, request.getMindJson()));
    }

    @PostMapping("/{resourceId}/from-doc")
    public Result<MindmapData> generateFromDoc(@PathVariable Long resourceId) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(mindmapService.generateFromDoc(resourceId, userId));
    }
}
