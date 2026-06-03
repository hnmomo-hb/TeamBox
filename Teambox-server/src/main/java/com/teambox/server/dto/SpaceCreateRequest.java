package com.teambox.server.dto;

import lombok.Data;

@Data
public class SpaceCreateRequest {
    private String name;
    private String description;
    private String icon;
    private Integer visibility;
    private java.util.List<Long> memberIds;
}
