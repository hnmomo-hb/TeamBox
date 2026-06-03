package com.teambox.server.dto;

import lombok.Data;

@Data
public class ResourceCreateRequest {
    private Long parentId;
    private String name;
    private String type;
    private Double sortOrder;
}
