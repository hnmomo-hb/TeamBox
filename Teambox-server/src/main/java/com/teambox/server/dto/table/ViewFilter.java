package com.teambox.server.dto.table;

import lombok.Data;

@Data
public class ViewFilter {
    private String fieldId;
    private String sortField;
    private String sortDirection;
    private String groupField;
    private String filterField;
    private String filterValue;
}
