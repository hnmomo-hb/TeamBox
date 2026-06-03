package com.teambox.server.service;

import com.teambox.server.dto.table.*;
import java.util.List;
import java.util.Map;

public interface TableService {

    List<FieldDefinition> getSchema(Long resourceId);

    void updateSchema(Long resourceId, List<FieldDefinition> fields);

    void addField(Long resourceId, AddFieldRequest request);

    void removeField(Long resourceId, String fieldId);

    List<RowResponse> getRows(Long resourceId);

    RowResponse addRow(Long resourceId, Long userId, Map<String, Object> rowData);

    RowResponse updateRow(Long resourceId, Long rowId, Map<String, Object> rowData);

    void deleteRow(Long resourceId, Long rowId);

    void moveRow(Long resourceId, Long rowId, Double targetSortOrder);
    List<RowResponse> getLinkedRecords(Long resourceId, String fieldId);
}
