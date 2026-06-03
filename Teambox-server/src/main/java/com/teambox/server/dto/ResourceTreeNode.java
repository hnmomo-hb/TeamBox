package com.teambox.server.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResourceTreeNode {
    private Long id;
    private String name;
    private String type;
    private Long parentId;
    private Double sortOrder;
    private Long creatorId;
    private LocalDateTime createTime;
    private List<ResourceTreeNode> children;
}
