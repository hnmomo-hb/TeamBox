package com.teambox.server.dto;

import lombok.Data;

@Data
public class TemplateCreateRequest {
    private String name;
    private String description;
    private String category;
    private String contentJson;
    private String type;
    private Integer scope;
    private Long spaceId;
    private String coverImage;
}
