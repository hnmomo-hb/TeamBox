package com.teambox.server.dto;

import lombok.Data;

@Data
public class SpaceUpdateRequest {
    private String name;
    private String description;
    private String icon;
    private Integer visibility;
}
