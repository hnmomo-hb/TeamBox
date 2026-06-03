package com.teambox.server.service;

import com.teambox.server.dto.TemplateCreateRequest;
import com.teambox.server.entity.DocTemplate;
import java.util.List;
import java.util.Map;

public interface TemplateService {
    List<DocTemplate> getPublicTemplates(String type, String category, String sort);
    List<DocTemplate> getSpaceTemplates(Long spaceId, String type, String category);
    DocTemplate getById(Long id);
    DocTemplate createTemplate(Long userId, TemplateCreateRequest req);
    void deleteTemplate(Long templateId);
    Map<String,Object> useTemplate(Long templateId, Long spaceId, Long parentId, Long userId);
    DocTemplate saveAsTemplate(Long userId, Long resourceId, String name, String desc, String cat);
}
