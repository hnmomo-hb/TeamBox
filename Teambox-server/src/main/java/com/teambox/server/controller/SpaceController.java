package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.*;
import com.teambox.server.service.SpaceService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces")
public class SpaceController {

    private final SpaceService spaceService;
    private final CurrentUserUtil currentUserUtil;

    public SpaceController(SpaceService spaceService, CurrentUserUtil currentUserUtil) {
        this.spaceService = spaceService;
        this.currentUserUtil = currentUserUtil;
    }

    @PostMapping
    public Result<SpaceResponse> create(@RequestBody SpaceCreateRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(spaceService.create(userId, request));
    }

    @GetMapping
    public Result<List<SpaceResponse>> list() {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(spaceService.listMySpaces(userId));
    }

    @GetMapping("/public")
    public Result<List<SpaceResponse>> listPublic() {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(spaceService.listPublicSpaces(userId));
    }

    @GetMapping("/{id}")
    public Result<SpaceResponse> getById(@PathVariable Long id) {
        return Result.success(spaceService.getById(id));
    }

    @PutMapping("/{id}")
    public Result<SpaceResponse> update(@PathVariable Long id, @RequestBody SpaceUpdateRequest request) {
        return Result.success(spaceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        spaceService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/members")
    public Result<String> addMember(@PathVariable Long id, @RequestBody MemberAddRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        spaceService.addMember(id, userId, request);
        return Result.success("添加成功");
    }

    @GetMapping("/{id}/members")
    public Result<List<MemberResponse>> listMembers(@PathVariable Long id) {
        return Result.success(spaceService.listMembers(id));
    }

    @PutMapping("/{id}/members/{mid}")
    public Result<String> updateMemberRole(@PathVariable Long id,
                                           @PathVariable Long mid,
                                           @RequestParam Integer role) {
        spaceService.updateMemberRole(id, mid, role);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}/members/{mid}")
    public Result<String> removeMember(@PathVariable Long id, @PathVariable Long mid) {
        spaceService.removeMember(id, mid);
        return Result.success("移除成功");
    }

    @PostMapping("/{id}/join")
    public Result<String> join(@PathVariable Long id) {
        Long userId = currentUserUtil.getCurrentUserId();
        spaceService.joinPublicSpace(id, userId);
        return Result.success("加入成功");
    }
}
