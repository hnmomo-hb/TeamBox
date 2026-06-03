package com.teambox.server.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SearchResult {
    private Long id;
    private String name;
    private String type;
    private Long spaceId;
    private String spaceName;
    private LocalDateTime updateTime;
}
