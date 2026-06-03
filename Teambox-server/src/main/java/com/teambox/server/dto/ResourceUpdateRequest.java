package com.teambox.server.dto;

import lombok.Data;

@Data
public class ResourceUpdateRequest {
    private String name;
    private Long parentId;
    private Double sortOrder;
}
