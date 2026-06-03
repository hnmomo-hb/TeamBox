package com.teambox.server.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SpaceResponse {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private Integer visibility;
    private Long creatorId;
    private String creatorName;
    private Integer memberCount;
    private LocalDateTime createTime;
    private Boolean isJoined;
    private Integer role;
}
