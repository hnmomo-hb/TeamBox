package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.*;
import com.teambox.server.entity.Resource;
import com.teambox.server.entity.SpaceMember;
import com.teambox.server.mapper.ResourceMapper;
import com.teambox.server.mapper.SpaceMemberMapper;
import com.teambox.server.service.ResourceService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceMapper resourceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public ResourceServiceImpl(ResourceMapper resourceMapper,
                               SpaceMemberMapper spaceMemberMapper,
                               CurrentUserUtil currentUserUtil) {
        this.resourceMapper = resourceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @Override
    @Transactional
    public ResourceTreeNode createResource(Long userId, Long spaceId, ResourceCreateRequest request) {
        checkMember(spaceId, userId);

        Resource resource = new Resource();
        resource.setSpaceId(spaceId);
        resource.setParentId(request.getParentId());
        resource.setName(request.getName());
        resource.setType(request.getType() != null ? request.getType() : "DOC");
        resource.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0.0);
        resource.setCreatorId(userId);
        resourceMapper.insert(resource);

        return toTreeNode(resource);
    }

    @Override
    public List<ResourceTreeNode> getTree(Long spaceId) {
        checkMember(spaceId, currentUserUtil.getCurrentUserId());
        List<Resource> allResources = resourceMapper.selectBySpaceId(spaceId);
        return buildTree(allResources, null);
    }

    @Override
    public ResourceTreeNode getById(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        checkMember(resource.getSpaceId(), currentUserUtil.getCurrentUserId());
        return toTreeNode(resource);
    }

    @Override
    public ResourceTreeNode updateResource(Long resourceId, ResourceUpdateRequest request) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        checkMember(resource.getSpaceId(), currentUserUtil.getCurrentUserId());

        if (request.getName() != null) resource.setName(request.getName());
        if (request.getParentId() != null) resource.setParentId(request.getParentId());
        if (request.getSortOrder() != null) resource.setSortOrder(request.getSortOrder());
        resourceMapper.updateById(resource);

        return toTreeNode(resource);
    }

    @Override
    public void deleteResource(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        checkMember(resource.getSpaceId(), currentUserUtil.getCurrentUserId());
        resourceMapper.deleteById(resourceId);
    }

    @Override
    public void moveResource(Long resourceId, ResourceMoveRequest request) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        checkMember(resource.getSpaceId(), currentUserUtil.getCurrentUserId());

        resource.setParentId(request.getTargetParentId());
        resource.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : resource.getSortOrder());
        resourceMapper.updateById(resource);
    }

    // ---- 权限 ----

    @Override
    public List<ResourceTreeNode> getRecycledResources(Long spaceId) {
        checkMember(spaceId, currentUserUtil.getCurrentUserId());
        return resourceMapper.selectRecycledBySpaceId(spaceId).stream()
                .map(this::toTreeNode).collect(Collectors.toList());
    }

    @Override
    public void restoreResource(Long resourceId) {
        Resource r = resourceMapper.selectByIdIgnoreLogic(resourceId);
        if (r == null) throw new RuntimeException("资源不存在");
        checkMember(r.getSpaceId(), currentUserUtil.getCurrentUserId());
        r.setIsDeleted(0);
        resourceMapper.updateById(r);
    }

    @Override
    public void permanentlyDelete(Long resourceId) {
        Resource r = resourceMapper.selectByIdIgnoreLogic(resourceId);
        if (r == null) throw new RuntimeException("资源不存在");
        checkMember(r.getSpaceId(), currentUserUtil.getCurrentUserId());
        resourceMapper.permanentDelete(resourceId);
    }

    private void checkMember(Long spaceId, Long userId) {
        LambdaQueryWrapper<SpaceMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpaceMember::getSpaceId, spaceId)
                .eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(wrapper) == 0) {
            throw new RuntimeException("你不是该空间的成员，无权操作");
        }
    }

    // ---- 树构建 ----

    private List<ResourceTreeNode> buildTree(List<Resource> allResources, Long parentId) {
        List<ResourceTreeNode> nodes = new ArrayList<>();

        List<Resource> children = allResources.stream()
                .filter(r -> {
                    if (parentId == null) return r.getParentId() == null;
                    return parentId.equals(r.getParentId());
                })
                .collect(Collectors.toList());

        for (Resource r : children) {
            ResourceTreeNode node = toTreeNode(r);
            node.setChildren(buildTree(allResources, r.getId()));
            nodes.add(node);
        }
        return nodes;
    }

    private ResourceTreeNode toTreeNode(Resource r) {
        ResourceTreeNode node = new ResourceTreeNode();
        node.setId(r.getId());
        node.setName(r.getName());
        node.setType(r.getType());
        node.setParentId(r.getParentId());
        node.setSortOrder(r.getSortOrder());
        node.setCreatorId(r.getCreatorId());
        node.setCreateTime(r.getCreateTime());
        return node;
    }
}
