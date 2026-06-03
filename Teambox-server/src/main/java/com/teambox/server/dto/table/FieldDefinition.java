package com.teambox.server.dto.table;

import lombok.Data;
import java.util.List;

@Data
public class FieldDefinition {
    private String fieldId;
    private String name;
    private String type;
    private List<String> options;
    private Long linkedResourceId;
}
