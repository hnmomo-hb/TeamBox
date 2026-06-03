package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.DocSaveRequest;
import com.teambox.server.entity.DocContent;
import com.teambox.server.service.DocService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/docs")
public class DocController {

    private final DocService docService;
    private final CurrentUserUtil currentUserUtil;

    public DocController(DocService docService, CurrentUserUtil currentUserUtil) {
        this.docService = docService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/{resourceId}/online-users")
    public Result<List<Map<String,Object>>> getOnlineUsers(@PathVariable Long resourceId) {
        return Result.success(new ArrayList<>());
    }

    @GetMapping("/{resourceId}")
    public Result<DocContent> getContent(@PathVariable Long resourceId) {
        return Result.success(docService.getLatestContent(resourceId));
    }

    @PostMapping("/{resourceId}/save")
    public Result<DocContent> saveContent(@PathVariable Long resourceId,
                                          @RequestBody DocSaveRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(docService.saveContent(resourceId, userId, request));
    }

    @GetMapping("/{resourceId}/versions")
    public Result<List<DocContent>> getVersions(@PathVariable Long resourceId) {
        return Result.success(docService.getVersionList(resourceId));
    }

    @GetMapping("/versions/{versionId}")
    public Result<DocContent> getVersionDetail(@PathVariable Long versionId) {
        return Result.success(docService.getVersionDetail(versionId));
    }
}
