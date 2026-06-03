package com.teambox.server.dto.table;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class RowResponse {
    private Long id;
    private Map<String, Object> rowData;
    private Double sortOrder;
    private Long creatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
