package com.teambox.server.service;

import com.teambox.server.entity.SheetSnapshot;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;

public interface SheetService {

    SheetSnapshot getLatest(Long resourceId);

    SheetSnapshot save(Long resourceId, Long userId, String sheetJson);

    List<SheetSnapshot> getVersions(Long resourceId);

    SheetSnapshot getVersion(Long versionId);

    SheetSnapshot importExcel(Long resourceId, Long userId, MultipartFile file);

    byte[] exportExcel(Long resourceId);
}
