package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.TemplateCreateRequest;
import com.teambox.server.entity.*;
import com.teambox.server.mapper.*;
import com.teambox.server.service.TemplateService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TemplateServiceImpl implements TemplateService {
    private final DocTemplateMapper templateMapper;
    private final ResourceMapper resourceMapper;
    private final DocContentMapper docContentMapper;

    public TemplateServiceImpl(DocTemplateMapper templateMapper, ResourceMapper resourceMapper, DocContentMapper docContentMapper) {
        this.templateMapper = templateMapper; this.resourceMapper = resourceMapper; this.docContentMapper = docContentMapper;
    }

    @Override
    public List<DocTemplate> getPublicTemplates(String type, String category, String sort) {
        var w = new LambdaQueryWrapper<DocTemplate>().eq(DocTemplate::getScope, 2);
        if (type != null) w.eq(DocTemplate::getType, type);
        if (category != null && !"ALL".equals(category)) w.eq(DocTemplate::getCategory, category);
        if ("new".equals(sort)) w.orderByDesc(DocTemplate::getCreateTime);
        else w.orderByDesc(DocTemplate::getUseCount);
        return templateMapper.selectList(w);
    }

    @Override
    public List<DocTemplate> getSpaceTemplates(Long spaceId, String type, String category) {
        var w = new LambdaQueryWrapper<DocTemplate>().eq(DocTemplate::getSpaceId, spaceId);
        if (type != null) w.eq(DocTemplate::getType, type);
        if (category != null && !"ALL".equals(category)) w.eq(DocTemplate::getCategory, category);
        return templateMapper.selectList(w);
    }

    @Override
    public DocTemplate getById(Long id) {
        return templateMapper.selectById(id);
    }

    @Override
    public DocTemplate createTemplate(Long userId, TemplateCreateRequest req) {
        DocTemplate t = new DocTemplate();
        t.setName(req.getName()); t.setDescription(req.getDescription());
        t.setCategory(req.getCategory()); t.setContentJson(req.getContentJson());
        t.setType(req.getType() != null ? req.getType() : "DOC");
        t.setScope(req.getScope() != null ? req.getScope() : 1);
        t.setSpaceId(req.getSpaceId()); t.setUseCount(0); t.setCreatorId(userId);
        templateMapper.insert(t);
        return t;
    }

    @Override
    public void deleteTemplate(Long templateId) { templateMapper.deleteById(templateId); }

    @Override
    public Map<String,Object> useTemplate(Long templateId, Long spaceId, Long parentId, Long userId) {
        DocTemplate t = templateMapper.selectById(templateId);
        if (t == null) throw new RuntimeException("模板不存在");
        t.setUseCount(t.getUseCount() + 1); templateMapper.updateById(t);

        Resource r = new Resource();
        r.setSpaceId(spaceId); r.setParentId(parentId); r.setName(t.getName()); r.setType(t.getType());
        r.setSortOrder(0.0); r.setCreatorId(userId);
        resourceMapper.insert(r);

        if ("DOC".equals(t.getType()) && t.getContentJson() != null) {
            DocContent dc = new DocContent();
            dc.setResourceId(r.getId()); dc.setContentJson(t.getContentJson()); dc.setPlainText("");
            dc.setVersionNumber(1); dc.setCreatorId(userId); dc.setCreateTime(LocalDateTime.now());
            docContentMapper.insert(dc);
        }

        Map<String,Object> m = new HashMap<>();
        m.put("resourceId", r.getId()); m.put("name", r.getName()); m.put("type", r.getType());
        return m;
    }

    @Override
    public DocTemplate saveAsTemplate(Long userId, Long resourceId, String name, String desc, String cat) {
        Resource r = resourceMapper.selectById(resourceId);
        if (r == null) throw new RuntimeException("资源不存在");
        String contentJson = "";
        if ("DOC".equals(r.getType())) {
            DocContent dc = docContentMapper.selectLatestByResourceId(resourceId);
            if (dc != null) contentJson = dc.getContentJson();
        }
        DocTemplate t = new DocTemplate();
        t.setName(name != null ? name : r.getName()); t.setDescription(desc); t.setCategory(cat);
        t.setContentJson(contentJson); t.setType(r.getType()); t.setScope(2); t.setUseCount(0); t.setCreatorId(userId);
        templateMapper.insert(t);
        return t;
    }
}
