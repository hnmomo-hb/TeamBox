package com.teambox.server.dto;

import lombok.Data;

@Data
public class DocSaveRequest {
    private String contentJson;
    private String plainText;
}
