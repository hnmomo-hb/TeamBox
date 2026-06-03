package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.Resource;
import com.teambox.server.entity.SheetSnapshot;
import com.teambox.server.entity.SpaceMember;
import com.teambox.server.mapper.ResourceMapper;
import com.teambox.server.mapper.SheetSnapshotMapper;
import com.teambox.server.mapper.SpaceMemberMapper;
import com.teambox.server.service.SheetService;
import com.teambox.server.util.CurrentUserUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SheetServiceImpl implements SheetService {

    private final SheetSnapshotMapper snapshotMapper;
    private final ResourceMapper resourceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public SheetServiceImpl(SheetSnapshotMapper snapshotMapper,
                            ResourceMapper resourceMapper,
                            SpaceMemberMapper spaceMemberMapper,
                            CurrentUserUtil currentUserUtil) {
        this.snapshotMapper = snapshotMapper;
        this.resourceMapper = resourceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @Override
    public SheetSnapshot getLatest(Long resourceId) {
        checkAccess(resourceId);
        return snapshotMapper.selectLatestByResourceId(resourceId);
    }

    @Override
    public SheetSnapshot save(Long resourceId, Long userId, String sheetJson) {
        checkAccess(resourceId);
        SheetSnapshot latest = snapshotMapper.selectLatestByResourceId(resourceId);
        int nextVersion = (latest != null ? latest.getVersionNumber() : 0) + 1;

        SheetSnapshot snapshot = new SheetSnapshot();
        snapshot.setResourceId(resourceId);
        snapshot.setVersionNumber(nextVersion);
        snapshot.setSheetJson(sheetJson);
        snapshot.setCreatorId(userId);
        snapshot.setCreateTime(LocalDateTime.now());
        snapshotMapper.insert(snapshot);
        return snapshot;
    }

    @Override
    public List<SheetSnapshot> getVersions(Long resourceId) {
        checkAccess(resourceId);
        return snapshotMapper.selectVersionsByResourceId(resourceId);
    }

    @Override
    public SheetSnapshot getVersion(Long versionId) {
        return snapshotMapper.selectById(versionId);
    }

    @Override
    public SheetSnapshot importExcel(Long resourceId, Long userId, MultipartFile file) {
        checkAccess(resourceId);
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int maxRows = sheet.getLastRowNum() + 1;
            int maxCols = 0;

            List<List<String>> data = new ArrayList<>();
            for (int r = 0; r < maxRows; r++) {
                Row row = sheet.getRow(r);
                List<String> rowData = new ArrayList<>();
                if (row != null) {
                    maxCols = Math.max(maxCols, row.getLastCellNum());
                    for (int c = 0; c < row.getLastCellNum(); c++) {
                        Cell cell = row.getCell(c);
                        rowData.add(getCellValue(cell));
                    }
                }
                data.add(rowData);
            }

            StringBuilder json = new StringBuilder("{\"data\":[");
            for (int i = 0; i < data.size(); i++) {
                if (i > 0) json.append(",");
                json.append("[");
                List<String> row = data.get(i);
                for (int j = 0; j < row.size(); j++) {
                    if (j > 0) json.append(",");
                    json.append(escapeJson(row.get(j)));
                }
                json.append("]");
            }
            json.append("],\"cols\":").append(Math.max(maxCols, 10))
                .append(",\"rows\":").append(Math.max(maxRows, 20))
                .append("}");

            return save(resourceId, userId, json.toString());
        } catch (Exception e) {
            throw new RuntimeException("导入Excel失败: " + e.getMessage());
        }
    }

    @Override
    public byte[] exportExcel(Long resourceId) {
        checkAccess(resourceId);
        SheetSnapshot snapshot = snapshotMapper.selectLatestByResourceId(resourceId);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sheet1");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            if (snapshot != null && snapshot.getSheetJson() != null) {
                String json = snapshot.getSheetJson();
                List<List<String>> data = parseSheetJson(json);
                for (int r = 0; r < data.size(); r++) {
                    Row row = sheet.createRow(r);
                    List<String> rowData = data.get(r);
                    for (int c = 0; c < rowData.size(); c++) {
                        Cell cell = row.createCell(c);
                        cell.setCellValue(rowData.get(c));
                        if (r == 0) cell.setCellStyle(headerStyle);
                    }
                }
                for (int c = 0; c < (data.isEmpty() ? 0 : data.get(0).size()); c++) {
                    sheet.autoSizeColumn(c);
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    private void checkAccess(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) throw new RuntimeException("资源不存在");
        Long userId = currentUserUtil.getCurrentUserId();
        LambdaQueryWrapper<SpaceMember> w = new LambdaQueryWrapper<>();
        w.eq(SpaceMember::getSpaceId, resource.getSpaceId()).eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(w) == 0) throw new RuntimeException("无权访问该资源");
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toString();
                }
                double v = cell.getNumericCellValue();
                yield v == (long) v ? String.valueOf((long) v) : String.valueOf(v);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private String escapeJson(String s) {
        if (s == null || s.isEmpty()) return "\"\"";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    private List<List<String>> parseSheetJson(String json) {
        List<List<String>> result = new ArrayList<>();
        try {
            int dataStart = json.indexOf("\"data\":[");
            if (dataStart < 0) return result;
            int pos = json.indexOf('[', dataStart + 7);
            if (pos < 0) return result;
            int depth = 0, start = pos;
            for (int i = pos; i < json.length(); i++) {
                char ch = json.charAt(i);
                if (ch == '[') depth++;
                else if (ch == ']') { depth--; if (depth == 0) { parseRows(json.substring(start, i + 1), result); break; } }
            }
        } catch (Exception ignored) {}
        return result;
    }

    private void parseRows(String rowsJson, List<List<String>> result) {
        int depth = 0, start = -1;
        for (int i = 1; i < rowsJson.length() - 1; i++) {
            char ch = rowsJson.charAt(i);
            if (ch == '[') { depth++; if (depth == 1) start = i; }
            else if (ch == ']') { depth--; if (depth == 0 && start >= 0) { parseRow(rowsJson.substring(start, i + 1), result); start = -1; } }
        }
    }

    private void parseRow(String rowJson, List<List<String>> result) {
        List<String> row = new ArrayList<>();
        boolean inString = false;
        StringBuilder cell = new StringBuilder();
        for (int i = 1; i < rowJson.length() - 1; i++) {
            char ch = rowJson.charAt(i);
            if (ch == '"' && (i == 0 || rowJson.charAt(i - 1) != '\\')) { inString = !inString; continue; }
            if (ch == ',' && !inString) { row.add(cell.toString()); cell = new StringBuilder(); continue; }
            if (!inString && ch == '"') continue;
            cell.append(ch);
        }
        row.add(cell.toString());
        result.add(row);
    }
}
