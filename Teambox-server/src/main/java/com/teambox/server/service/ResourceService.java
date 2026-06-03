package com.teambox.server.service;

import com.teambox.server.dto.*;

import java.util.List;

public interface ResourceService {

    ResourceTreeNode createResource(Long userId, Long spaceId, ResourceCreateRequest request);

    List<ResourceTreeNode> getTree(Long spaceId);

    ResourceTreeNode getById(Long resourceId);

    ResourceTreeNode updateResource(Long resourceId, ResourceUpdateRequest request);

    void deleteResource(Long resourceId);

    void moveResource(Long resourceId, ResourceMoveRequest request);
    List<ResourceTreeNode> getRecycledResources(Long spaceId);
    void restoreResource(Long resourceId);
    void permanentlyDelete(Long resourceId);
}
