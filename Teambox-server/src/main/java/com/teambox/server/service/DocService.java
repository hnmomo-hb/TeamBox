package com.teambox.server.service;

import com.teambox.server.dto.DocSaveRequest;
import com.teambox.server.entity.DocContent;

import java.util.List;

public interface DocService {

    DocContent getLatestContent(Long resourceId);

    DocContent saveContent(Long resourceId, Long userId, DocSaveRequest request);

    List<DocContent> getVersionList(Long resourceId);

    DocContent getVersionDetail(Long versionId);
}
