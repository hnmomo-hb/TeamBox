package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.SheetSaveRequest;
import com.teambox.server.entity.SheetSnapshot;
import com.teambox.server.service.SheetService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/sheets")
public class SheetController {

    private final SheetService sheetService;
    private final CurrentUserUtil currentUserUtil;

    public SheetController(SheetService sheetService, CurrentUserUtil currentUserUtil) {
        this.sheetService = sheetService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/{resourceId}")
    public Result<SheetSnapshot> getLatest(@PathVariable Long resourceId) {
        return Result.success(sheetService.getLatest(resourceId));
    }

    @PostMapping("/{resourceId}/save")
    public Result<SheetSnapshot> save(@PathVariable Long resourceId, @RequestBody SheetSaveRequest request) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(sheetService.save(resourceId, userId, request.getSheetJson()));
    }

    @GetMapping("/{resourceId}/versions")
    public Result<List<SheetSnapshot>> getVersions(@PathVariable Long resourceId) {
        return Result.success(sheetService.getVersions(resourceId));
    }

    @GetMapping("/versions/{versionId}")
    public Result<SheetSnapshot> getVersion(@PathVariable Long versionId) {
        return Result.success(sheetService.getVersion(versionId));
    }

    @PostMapping("/{resourceId}/import")
    public Result<SheetSnapshot> importExcel(@PathVariable Long resourceId,
                                             @RequestParam("file") MultipartFile file) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(sheetService.importExcel(resourceId, userId, file));
    }

    @GetMapping("/{resourceId}/export")
    public ResponseEntity<byte[]> exportExcel(@PathVariable Long resourceId) {
        byte[] data = sheetService.exportExcel(resourceId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
