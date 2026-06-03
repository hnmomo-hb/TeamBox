package com.teambox.server.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private String selectionJson;
    private Long parentId;
}
