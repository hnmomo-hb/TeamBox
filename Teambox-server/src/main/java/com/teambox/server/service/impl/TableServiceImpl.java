package com.teambox.server.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.table.*;
import com.teambox.server.entity.*;
import com.teambox.server.mapper.*;
import com.teambox.server.service.TableService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TableServiceImpl implements TableService {

    private final TableSchemaMapper schemaMapper;
    private final TableRowMapper rowMapper;
    private final ResourceMapper resourceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public TableServiceImpl(TableSchemaMapper schemaMapper, TableRowMapper rowMapper,
                            ResourceMapper resourceMapper, SpaceMemberMapper spaceMemberMapper,
                            CurrentUserUtil currentUserUtil) {
        this.schemaMapper = schemaMapper;
        this.rowMapper = rowMapper;
        this.resourceMapper = resourceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @Override
    public List<FieldDefinition> getSchema(Long resourceId) {
        checkAccess(resourceId);
        TableSchema schema = getSchemaEntity(resourceId);
        if (schema == null) return getDefaultFields();
        return JSON.parseArray(schema.getFieldDefinitionsJson(), FieldDefinition.class);
    }

    @Override
    @Transactional
    public void updateSchema(Long resourceId, List<FieldDefinition> fields) {
        checkAccess(resourceId);
        TableSchema schema = getOrCreateSchemaEntity(resourceId);
        schema.setFieldDefinitionsJson(JSON.toJSONString(fields));
        schema.setUpdateTime(LocalDateTime.now());
        schemaMapper.updateById(schema);
    }

    @Override
    @Transactional
    public void addField(Long resourceId, AddFieldRequest request) {
        List<FieldDefinition> fields = getSchema(resourceId);
        FieldDefinition fd = new FieldDefinition();
        fd.setFieldId("f" + System.currentTimeMillis());
        fd.setName(request.getName());
        fd.setType(request.getType());
        fd.setOptions(request.getOptions());
        fields.add(fd);
        updateSchema(resourceId, fields);
    }

    @Override
    @Transactional
    public void removeField(Long resourceId, String fieldId) {
        checkAccess(resourceId);
        List<FieldDefinition> fields = getSchema(resourceId);
        fields.removeIf(f -> f.getFieldId().equals(fieldId));
        updateSchema(resourceId, fields);
        for (TableRow row : rowMapper.selectByResourceIdOrderBySort(resourceId)) {
            Map<String, Object> data = parseRowData(row.getRowDataJson());
            data.remove(fieldId);
            row.setRowDataJson(JSON.toJSONString(data));
            rowMapper.updateById(row);
        }
    }

    @Override
    public List<RowResponse> getRows(Long resourceId) {
        checkAccess(resourceId);
        List<TableRow> rows = rowMapper.selectByResourceIdOrderBySort(resourceId);
        List<RowResponse> result = new ArrayList<>();
        for (TableRow r : rows) {
            result.add(toRowResponse(r));
        }
        return result;
    }

    @Override
    @Transactional
    public RowResponse addRow(Long resourceId, Long userId, Map<String, Object> rowData) {
        checkAccess(resourceId);
        TableRow row = new TableRow();
        row.setResourceId(resourceId);
        row.setRowDataJson(JSON.toJSONString(rowData != null ? rowData : new HashMap<>()));
        row.setSortOrder((double) System.currentTimeMillis());
        row.setCreatorId(userId);
        row.setCreateTime(LocalDateTime.now());
        row.setUpdateTime(LocalDateTime.now());
        rowMapper.insert(row);
        return toRowResponse(row);
    }

    @Override
    @Transactional
    public RowResponse updateRow(Long resourceId, Long rowId, Map<String, Object> rowData) {
        checkAccess(resourceId);
        TableRow row = rowMapper.selectById(rowId);
        if (row == null) throw new RuntimeException("行不存在");
        if (rowData != null) row.setRowDataJson(JSON.toJSONString(rowData));
        row.setUpdateTime(LocalDateTime.now());
        rowMapper.updateById(row);
        return toRowResponse(row);
    }

    @Override
    @Transactional
    public void deleteRow(Long resourceId, Long rowId) {
        checkAccess(resourceId);
        rowMapper.deleteById(rowId);
    }

    @Override
    @Transactional
    public void moveRow(Long resourceId, Long rowId, Double targetSortOrder) {
        checkAccess(resourceId);
        TableRow row = rowMapper.selectById(rowId);
        if (row == null) throw new RuntimeException("行不存在");
        row.setSortOrder(targetSortOrder != null ? targetSortOrder : (double) System.currentTimeMillis());
        rowMapper.updateById(row);
    }

    @Override
    public List<RowResponse> getLinkedRecords(Long resourceId, String fieldId) {
        List<FieldDefinition> fields = getSchema(resourceId);
        FieldDefinition linkedField = fields.stream().filter(f -> f.getFieldId().equals(fieldId)).findFirst().orElse(null);
        if (linkedField == null || linkedField.getLinkedResourceId() == null) return new ArrayList<>();
        return getRows(linkedField.getLinkedResourceId());
    }

    // --- private ---

    private void checkAccess(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) throw new RuntimeException("资源不存在");
        Long userId = currentUserUtil.getCurrentUserId();
        LambdaQueryWrapper<SpaceMember> w = new LambdaQueryWrapper<>();
        w.eq(SpaceMember::getSpaceId, resource.getSpaceId()).eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(w) == 0) throw new RuntimeException("无权访问该资源");
    }

    private TableSchema getSchemaEntity(Long resourceId) {
        LambdaQueryWrapper<TableSchema> w = new LambdaQueryWrapper<>();
        w.eq(TableSchema::getResourceId, resourceId);
        return schemaMapper.selectOne(w);
    }

    private TableSchema getOrCreateSchemaEntity(Long resourceId) {
        TableSchema s = getSchemaEntity(resourceId);
        if (s == null) {
            s = new TableSchema();
            s.setResourceId(resourceId);
            s.setFieldDefinitionsJson(JSON.toJSONString(getDefaultFields()));
            s.setUpdateTime(LocalDateTime.now());
            schemaMapper.insert(s);
        }
        return s;
    }

    private List<FieldDefinition> getDefaultFields() {
        return new ArrayList<>(List.of(
            createField("f1", "名称", "text"),
            createField("f2", "状态", "select", List.of("待开始", "进行中", "已完成")),
            createField("f3", "优先级", "select", List.of("高", "中", "低")),
            createField("f4", "负责人", "text"),
            createField("f5", "截止日期", "date")
        ));
    }

    private FieldDefinition createField(String id, String name, String type) {
        FieldDefinition f = new FieldDefinition();
        f.setFieldId(id); f.setName(name); f.setType(type);
        return f;
    }

    private FieldDefinition createField(String id, String name, String type, List<String> options) {
        FieldDefinition f = createField(id, name, type);
        f.setOptions(options);
        return f;
    }

    private Map<String, Object> parseRowData(String json) {
        return JSON.parseObject(json, new TypeReference<Map<String, Object>>() {});
    }

    private RowResponse toRowResponse(TableRow r) {
        RowResponse resp = new RowResponse();
        resp.setId(r.getId());
        resp.setRowData(parseRowData(r.getRowDataJson()));
        resp.setSortOrder(r.getSortOrder());
        resp.setCreatorId(r.getCreatorId());
        resp.setCreateTime(r.getCreateTime());
        resp.setUpdateTime(r.getUpdateTime());
        return resp;
    }
}
