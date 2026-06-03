package com.teambox.server.dto;

import lombok.Data;

@Data
public class ResourceMoveRequest {
    private Long targetParentId;
    private Double sortOrder;
}
