package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.WorkbenchResponse;
import com.teambox.server.entity.*;
import com.teambox.server.mapper.*;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/workbench")
public class WorkbenchController {
    private final ResourceMapper resourceMapper;
    private final SpaceMapper spaceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final NotificationMapper notificationMapper;
    private final FavoriteMapper favoriteMapper;
    private final CurrentUserUtil currentUserUtil;

    public WorkbenchController(ResourceMapper resourceMapper, SpaceMapper spaceMapper,
                               SpaceMemberMapper spaceMemberMapper, NotificationMapper notificationMapper,
                               FavoriteMapper favoriteMapper,
                               CurrentUserUtil currentUserUtil) {
        this.resourceMapper = resourceMapper;
        this.spaceMapper = spaceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.notificationMapper = notificationMapper;
        this.favoriteMapper = favoriteMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping
    public Result<WorkbenchResponse> get() {
        Long userId = currentUserUtil.getCurrentUserId();
        WorkbenchResponse resp = new WorkbenchResponse();

        // My spaces
        List<Long> spaceIds = spaceMemberMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SpaceMember>()
                .eq(SpaceMember::getUserId, userId))
            .stream().map(SpaceMember::getSpaceId).distinct().collect(Collectors.toList());

        List<Space> spaces = new ArrayList<>();
        for (Long sid : spaceIds) {
            Space s = spaceMapper.selectById(sid);
            if (s != null) spaces.add(s);
        }
        resp.setMySpaces(spaces.stream().map(s -> {
            var item = new WorkbenchResponse.SpaceItem();
            item.setId(s.getId()); item.setName(s.getName()); item.setIcon(s.getIcon());
            long cnt = spaceMemberMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SpaceMember>()
                    .eq(SpaceMember::getSpaceId, s.getId()));
            item.setMemberCount((int) cnt);
            return item;
        }).collect(Collectors.toList()));

        // Recent resources
        List<Resource> recent = new ArrayList<>();
        for (Long sid : spaceIds) {
            recent.addAll(resourceMapper.selectBySpaceId(sid));
        }
        recent.sort((a, b) -> {
            var at = a.getUpdateTime() != null ? a.getUpdateTime() : a.getCreateTime();
            var bt = b.getUpdateTime() != null ? b.getUpdateTime() : b.getCreateTime();
            if (at == null && bt == null) return 0;
            if (at == null) return 1;
            if (bt == null) return -1;
            return bt.compareTo(at);
        });
        resp.setRecentResources(recent.stream().limit(12).map(r -> {
            var item = new WorkbenchResponse.RecentItem();
            item.setId(r.getId()); item.setName(r.getName()); item.setType(r.getType());
            item.setSpaceId(r.getSpaceId());
            Space s = spaceMapper.selectById(r.getSpaceId());
            item.setSpaceName(s != null ? s.getName() : "");
            var t = r.getUpdateTime() != null ? r.getUpdateTime() : r.getCreateTime();
            item.setUpdateTime(t != null ? t.toString() : "");
            return item;
        }).collect(Collectors.toList()));

        // Favorites
        List<Favorite> favs = favoriteMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
        resp.setFavoriteResources(favs.stream().limit(6).map(f -> {
            var item = new WorkbenchResponse.FavoriteItem();
            Resource r = resourceMapper.selectById(f.getResourceId());
            if (r != null) {
                item.setId(r.getId()); item.setName(r.getName()); item.setType(r.getType());
                item.setSpaceId(r.getSpaceId());
                Space s = spaceMapper.selectById(r.getSpaceId());
                item.setSpaceName(s != null ? s.getName() : "");
            }
            return item;
        }).filter(i -> i.getId() != null).collect(Collectors.toList()));

        // Notifications
        List<Notification> notifs = notificationMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId).orderByDesc(Notification::getCreateTime).last("LIMIT 10"));
        resp.setNotifications(notifs.stream().map(n -> {
            var item = new WorkbenchResponse.NotifItem();
            item.setId(n.getId()); item.setType(n.getType()); item.setContent(n.getContent());
            item.setResourceId(n.getResourceId()); item.setIsRead(n.getIsRead());
            item.setCreateTime(n.getCreateTime() != null ? n.getCreateTime().toString() : "");
            return item;
        }).collect(Collectors.toList()));

        return Result.success(resp);
    }
}
