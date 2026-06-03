package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.SearchResult;
import com.teambox.server.entity.Resource;
import com.teambox.server.entity.Space;
import com.teambox.server.entity.SpaceMember;
import com.teambox.server.mapper.*;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final ResourceMapper resourceMapper;
    private final SpaceMapper spaceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public SearchController(ResourceMapper resourceMapper, SpaceMapper spaceMapper,
                            SpaceMemberMapper spaceMemberMapper, CurrentUserUtil currentUserUtil) {
        this.resourceMapper = resourceMapper;
        this.spaceMapper = spaceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping
    public Result<List<SearchResult>> search(@RequestParam String keyword,
                                              @RequestParam(required = false) Long spaceId,
                                              @RequestParam(required = false) String type) {
        Long userId = currentUserUtil.getCurrentUserId();
        List<Long> mySpaceIds = spaceMemberMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SpaceMember>()
                .eq(SpaceMember::getUserId, userId))
            .stream().map(SpaceMember::getSpaceId).distinct().toList();

        if (mySpaceIds.isEmpty()) return Result.success(List.of());

        List<Resource> allResources = resourceMapper.selectBySpaceId(
            spaceId != null ? spaceId : mySpaceIds.get(0));

        if (spaceId == null) {
            allResources = new ArrayList<>();
            for (Long sid : mySpaceIds) {
                allResources.addAll(resourceMapper.selectBySpaceId(sid));
            }
        }

        List<SearchResult> results = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Resource r : allResources) {
            if (type != null && !r.getType().equalsIgnoreCase(type)) continue;
            if (r.getName() != null && r.getName().toLowerCase().contains(kw)) {
                results.add(toResult(r));
            }
        }
        return Result.success(results);
    }

    private SearchResult toResult(Resource r) {
        SearchResult sr = new SearchResult();
        sr.setId(r.getId()); sr.setName(r.getName()); sr.setType(r.getType());
        sr.setSpaceId(r.getSpaceId()); sr.setUpdateTime(r.getUpdateTime());
        Space s = spaceMapper.selectById(r.getSpaceId());
        sr.setSpaceName(s != null ? s.getName() : "");
        return sr;
    }
}
