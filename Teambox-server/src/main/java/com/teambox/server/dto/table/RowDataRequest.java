package com.teambox.server.dto.table;

import lombok.Data;
import java.util.Map;

@Data
public class RowDataRequest {
    private Map<String, Object> rowData;
    private Double sortOrder;
}
