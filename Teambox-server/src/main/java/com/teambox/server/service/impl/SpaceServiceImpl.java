package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.*;
import com.teambox.server.entity.Space;
import com.teambox.server.entity.SpaceMember;
import com.teambox.server.entity.User;
import com.teambox.server.mapper.SpaceMapper;
import com.teambox.server.mapper.SpaceMemberMapper;
import com.teambox.server.mapper.UserMapper;
import com.teambox.server.service.NotificationService;
import com.teambox.server.service.SpaceService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SpaceServiceImpl implements SpaceService {

    private final SpaceMapper spaceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final UserMapper userMapper;
    private final CurrentUserUtil currentUserUtil;
    private final NotificationService notificationService;

    public SpaceServiceImpl(SpaceMapper spaceMapper,
                            SpaceMemberMapper spaceMemberMapper,
                            UserMapper userMapper,
                            CurrentUserUtil currentUserUtil,
                            NotificationService notificationService) {
        this.spaceMapper = spaceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.userMapper = userMapper;
        this.currentUserUtil = currentUserUtil;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public SpaceResponse create(Long userId, SpaceCreateRequest request) {
        Integer vis = request.getVisibility() != null ? request.getVisibility() : 0;
        if (vis == 1 && (request.getMemberIds() == null || request.getMemberIds().isEmpty())) {
            throw new RuntimeException("请至少邀请一位成员");
        }

        Space space = new Space();
        space.setName(request.getName());
        space.setDescription(request.getDescription());
        space.setIcon(request.getIcon() != null ? request.getIcon() : "Folder");
        space.setVisibility(vis);
        space.setCreatorId(userId);
        spaceMapper.insert(space);

        SpaceMember creatorMember = new SpaceMember();
        creatorMember.setSpaceId(space.getId());
        creatorMember.setUserId(userId);
        creatorMember.setRole(1);
        spaceMemberMapper.insert(creatorMember);

        if (request.getMemberIds() != null) {
            for (Long memberId : request.getMemberIds()) {
                if (memberId.equals(userId)) continue;
                SpaceMember sm = new SpaceMember();
                sm.setSpaceId(space.getId());
                sm.setUserId(memberId);
                sm.setRole(2);
                spaceMemberMapper.insert(sm);
                // Send notification
                User inviter = userMapper.selectById(userId);
                notificationService.create(memberId, "SPACE_INVITE",
                    (inviter != null ? inviter.getNickname() : "用户") + " 邀请你加入空间「" + space.getName() + "」",
                    space.getId());
            }
        }

        return toSpaceResponse(space);
    }

    @Override
    public List<SpaceResponse> listMySpaces(Long userId) {
        List<Long> memberSpaceIds = spaceMemberMapper.selectList(
                        new LambdaQueryWrapper<SpaceMember>().eq(SpaceMember::getUserId, userId))
                .stream()
                .map(SpaceMember::getSpaceId)
                .distinct()
                .collect(Collectors.toList());

        LambdaQueryWrapper<Space> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Space::getCreatorId, userId);
        if (!memberSpaceIds.isEmpty()) {
            wrapper.or().in(Space::getId, memberSpaceIds);
        }
        wrapper.orderByDesc(Space::getCreateTime);

        List<Space> spaces = spaceMapper.selectList(wrapper);
        return spaces.stream()
                .map(this::toSpaceResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SpaceResponse getById(Long spaceId) {
        Space space = spaceMapper.selectById(spaceId);
        if (space == null) {
            throw new RuntimeException("空间不存在");
        }
        return toSpaceResponse(space);
    }

    @Override
    public SpaceResponse update(Long spaceId, SpaceUpdateRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        checkIsAdmin(spaceId, userId);

        Space space = spaceMapper.selectById(spaceId);
        if (space == null) {
            throw new RuntimeException("空间不存在");
        }
        if (request.getName() != null) space.setName(request.getName());
        if (request.getDescription() != null) space.setDescription(request.getDescription());
        if (request.getIcon() != null) space.setIcon(request.getIcon());
        if (request.getVisibility() != null) space.setVisibility(request.getVisibility());
        spaceMapper.updateById(space);
        return toSpaceResponse(space);
    }

    @Override
    public void delete(Long spaceId) {
        Long userId = currentUserUtil.getCurrentUserId();
        checkIsAdmin(spaceId, userId);

        Space space = spaceMapper.selectById(spaceId);
        if (space == null) {
            throw new RuntimeException("空间不存在");
        }
        spaceMapper.deleteById(spaceId);
    }

    @Override
    public void addMember(Long spaceId, Long operatorUserId, MemberAddRequest request) {
        checkIsAdmin(spaceId, operatorUserId);

        LambdaQueryWrapper<SpaceMember> existing = new LambdaQueryWrapper<>();
        existing.eq(SpaceMember::getSpaceId, spaceId)
                .eq(SpaceMember::getUserId, request.getUserId());
        if (spaceMemberMapper.selectCount(existing) > 0) {
            throw new RuntimeException("该用户已是空间成员");
        }

        SpaceMember member = new SpaceMember();
        member.setSpaceId(spaceId);
        member.setUserId(request.getUserId());
        member.setRole(request.getRole() != null ? request.getRole() : 2);
        spaceMemberMapper.insert(member);
    }

    @Override
    public void removeMember(Long spaceId, Long memberId) {
        Long userId = currentUserUtil.getCurrentUserId();
        checkIsAdmin(spaceId, userId);

        spaceMemberMapper.deleteById(memberId);
    }

    @Override
    public List<MemberResponse> listMembers(Long spaceId) {
        List<SpaceMember> members = spaceMemberMapper.selectList(
                new LambdaQueryWrapper<SpaceMember>().eq(SpaceMember::getSpaceId, spaceId));

        List<MemberResponse> result = new ArrayList<>();
        for (SpaceMember m : members) {
            User user = userMapper.selectById(m.getUserId());
            MemberResponse resp = new MemberResponse();
            resp.setId(m.getId());
            resp.setUserId(m.getUserId());
            resp.setRole(m.getRole());
            if (user != null) {
                resp.setUsername(user.getUsername());
                resp.setNickname(user.getNickname());
                resp.setAvatar(user.getAvatar());
            }
            result.add(resp);
        }
        return result;
    }

    @Override
    public void updateMemberRole(Long spaceId, Long memberId, Integer role) {
        Long userId = currentUserUtil.getCurrentUserId();
        checkIsAdmin(spaceId, userId);

        SpaceMember member = spaceMemberMapper.selectById(memberId);
        if (member == null || !member.getSpaceId().equals(spaceId)) {
            throw new RuntimeException("成员不存在");
        }
        member.setRole(role);
        spaceMemberMapper.updateById(member);
    }

    @Override
    public List<SpaceResponse> listPublicSpaces(Long userId) {
        LambdaQueryWrapper<Space> w = new LambdaQueryWrapper<>();
        w.eq(Space::getVisibility, 2).orderByDesc(Space::getCreateTime);
        return spaceMapper.selectList(w).stream()
                .map(s -> toSpaceResponse(s, userId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void joinPublicSpace(Long spaceId, Long userId) {
        Space space = spaceMapper.selectById(spaceId);
        if (space == null || space.getVisibility() != 2) throw new RuntimeException("空间不存在或非公开空间");
        LambdaQueryWrapper<SpaceMember> existing = new LambdaQueryWrapper<>();
        existing.eq(SpaceMember::getSpaceId, spaceId).eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(existing) > 0) return;
        SpaceMember sm = new SpaceMember();
        sm.setSpaceId(spaceId); sm.setUserId(userId); sm.setRole(2);
        spaceMemberMapper.insert(sm);
    }

    private SpaceResponse toSpaceResponse(Space space, Long currentUserId) {
        SpaceResponse resp = toSpaceResponse(space);
        LambdaQueryWrapper<SpaceMember> w = new LambdaQueryWrapper<>();
        w.eq(SpaceMember::getSpaceId, space.getId()).eq(SpaceMember::getUserId, currentUserId);
        SpaceMember myMembership = spaceMemberMapper.selectOne(w);
        resp.setIsJoined(myMembership != null);
        resp.setRole(myMembership != null ? myMembership.getRole() : null);
        return resp;
    }

    private void checkIsAdmin(Long spaceId, Long userId) {
        LambdaQueryWrapper<SpaceMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpaceMember::getSpaceId, spaceId)
                .eq(SpaceMember::getUserId, userId)
                .eq(SpaceMember::getRole, 1);
        if (spaceMemberMapper.selectCount(wrapper) == 0) {
            throw new RuntimeException("仅管理员可执行此操作");
        }
    }

    private SpaceResponse toSpaceResponse(Space space) {
        User creator = userMapper.selectById(space.getCreatorId());
        long memberCount = spaceMemberMapper.selectCount(
                new LambdaQueryWrapper<SpaceMember>().eq(SpaceMember::getSpaceId, space.getId()));

        SpaceResponse resp = new SpaceResponse();
        resp.setId(space.getId());
        resp.setName(space.getName());
        resp.setDescription(space.getDescription());
        resp.setIcon(space.getIcon());
        resp.setVisibility(space.getVisibility());
        resp.setCreatorId(space.getCreatorId());
        resp.setCreatorName(creator != null ? creator.getNickname() : "未知");
        resp.setMemberCount((int) memberCount);
        resp.setCreateTime(space.getCreateTime());
        return resp;
    }
}
