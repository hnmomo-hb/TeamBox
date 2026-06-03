package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.table.*;
import com.teambox.server.service.TableService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;
    private final CurrentUserUtil currentUserUtil;

    public TableController(TableService tableService, CurrentUserUtil currentUserUtil) {
        this.tableService = tableService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/{resourceId}/schema")
    public Result<List<FieldDefinition>> getSchema(@PathVariable Long resourceId) {
        return Result.success(tableService.getSchema(resourceId));
    }

    @PutMapping("/{resourceId}/schema")
    public Result<String> updateSchema(@PathVariable Long resourceId,
                                       @RequestBody List<FieldDefinition> fields) {
        tableService.updateSchema(resourceId, fields);
        return Result.success("ok");
    }

    @PostMapping("/{resourceId}/fields")
    public Result<String> addField(@PathVariable Long resourceId,
                                   @RequestBody AddFieldRequest request) {
        tableService.addField(resourceId, request);
        return Result.success("ok");
    }

    @DeleteMapping("/{resourceId}/fields/{fieldId}")
    public Result<String> removeField(@PathVariable Long resourceId,
                                      @PathVariable String fieldId) {
        tableService.removeField(resourceId, fieldId);
        return Result.success("ok");
    }

    @GetMapping("/{resourceId}/rows")
    public Result<List<RowResponse>> getRows(@PathVariable Long resourceId) {
        return Result.success(tableService.getRows(resourceId));
    }

    @PostMapping("/{resourceId}/rows")
    public Result<RowResponse> addRow(@PathVariable Long resourceId,
                                      @RequestBody RowDataRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(tableService.addRow(resourceId, userId, request.getRowData()));
    }

    @PutMapping("/{resourceId}/rows/{rowId}")
    public Result<RowResponse> updateRow(@PathVariable Long resourceId,
                                         @PathVariable Long rowId,
                                         @RequestBody RowDataRequest request) {
        return Result.success(tableService.updateRow(resourceId, rowId, request.getRowData()));
    }

    @DeleteMapping("/{resourceId}/rows/{rowId}")
    public Result<String> deleteRow(@PathVariable Long resourceId,
                                    @PathVariable Long rowId) {
        tableService.deleteRow(resourceId, rowId);
        return Result.success("ok");
    }

    @PutMapping("/{resourceId}/rows/{rowId}/move")
    public Result<String> moveRow(@PathVariable Long resourceId,
                                  @PathVariable Long rowId,
                                  @RequestBody Map<String, Double> body) {
        tableService.moveRow(resourceId, rowId, body.get("sortOrder"));
        return Result.success("ok");
    }

    @GetMapping("/{resourceId}/linked/{fieldId}/records")
    public Result<List<RowResponse>> getLinkedRecords(@PathVariable Long resourceId,
                                                       @PathVariable String fieldId) {
        return Result.success(tableService.getLinkedRecords(resourceId, fieldId));
    }

    @PostMapping("/{resourceId}/rows/batch-update")
    public Result<String> batchUpdate(@PathVariable Long resourceId,
                                      @RequestBody List<Map<String, Object>> updates) {
        for (Map<String, Object> up : updates) {
            Long rowId = ((Number) up.get("id")).longValue();
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) up.get("rowData");
            tableService.updateRow(resourceId, rowId, data);
        }
        return Result.success("ok");
    }
}
