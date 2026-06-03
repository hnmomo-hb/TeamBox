package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.*;
import com.teambox.server.service.ResourceService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces/{spaceId}/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final CurrentUserUtil currentUserUtil;

    public ResourceController(ResourceService resourceService, CurrentUserUtil currentUserUtil) {
        this.resourceService = resourceService;
        this.currentUserUtil = currentUserUtil;
    }

    @PostMapping
    public Result<ResourceTreeNode> create(@PathVariable Long spaceId,
                                           @RequestBody ResourceCreateRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(resourceService.createResource(userId, spaceId, request));
    }

    @GetMapping("/tree")
    public Result<List<ResourceTreeNode>> getTree(@PathVariable Long spaceId) {
        return Result.success(resourceService.getTree(spaceId));
    }

    @GetMapping("/{id}")
    public Result<ResourceTreeNode> getById(@PathVariable Long spaceId,
                                            @PathVariable Long id) {
        return Result.success(resourceService.getById(id));
    }

    @PutMapping("/{id}")
    public Result<ResourceTreeNode> update(@PathVariable Long spaceId,
                                           @PathVariable Long id,
                                           @RequestBody ResourceUpdateRequest request) {
        return Result.success(resourceService.updateResource(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long spaceId,
                                 @PathVariable Long id) {
        resourceService.deleteResource(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/move")
    public Result<String> move(@PathVariable Long spaceId,
                               @PathVariable Long id,
                               @RequestBody ResourceMoveRequest request) {
        resourceService.moveResource(id, request);
        return Result.success("移动成功");
    }

    @GetMapping("/recycled")
    public Result<List<ResourceTreeNode>> getRecycled(@PathVariable Long spaceId) {
        return Result.success(resourceService.getRecycledResources(spaceId));
    }

    @PutMapping("/{id}/restore")
    public Result<String> restore(@PathVariable Long spaceId, @PathVariable Long id) {
        resourceService.restoreResource(id);
        return Result.success("恢复成功");
    }

    @DeleteMapping("/{id}/permanent")
    public Result<String> permanentDelete(@PathVariable Long spaceId, @PathVariable Long id) {
        resourceService.permanentlyDelete(id);
        return Result.success("永久删除");
    }
}
