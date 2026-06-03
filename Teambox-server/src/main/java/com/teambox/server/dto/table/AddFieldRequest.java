package com.teambox.server.dto.table;

import lombok.Data;
import java.util.List;

@Data
public class AddFieldRequest {
    private String name;
    private String type;
    private List<String> options;
}
