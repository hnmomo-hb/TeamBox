package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.DocSaveRequest;
import com.teambox.server.entity.DocContent;
import com.teambox.server.entity.Resource;
import com.teambox.server.entity.SpaceMember;
import com.teambox.server.mapper.DocContentMapper;
import com.teambox.server.mapper.ResourceMapper;
import com.teambox.server.mapper.SpaceMemberMapper;
import com.teambox.server.service.DocService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocServiceImpl implements DocService {

    private final DocContentMapper docContentMapper;
    private final ResourceMapper resourceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public DocServiceImpl(DocContentMapper docContentMapper,
                          ResourceMapper resourceMapper,
                          SpaceMemberMapper spaceMemberMapper,
                          CurrentUserUtil currentUserUtil) {
        this.docContentMapper = docContentMapper;
        this.resourceMapper = resourceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @Override
    public DocContent getLatestContent(Long resourceId) {
        checkResourceAccess(resourceId);
        return docContentMapper.selectLatestByResourceId(resourceId);
    }

    @Override
    public DocContent saveContent(Long resourceId, Long userId, DocSaveRequest request) {
        checkResourceAccess(resourceId);

        DocContent latest = docContentMapper.selectLatestByResourceId(resourceId);
        int nextVersion = (latest != null ? latest.getVersionNumber() : 0) + 1;

        DocContent doc = new DocContent();
        doc.setResourceId(resourceId);
        doc.setContentJson(request.getContentJson());
        doc.setPlainText(request.getPlainText());
        doc.setVersionNumber(nextVersion);
        doc.setCreatorId(userId);
        doc.setCreateTime(LocalDateTime.now());
        docContentMapper.insert(doc);
        return doc;
    }

    @Override
    public List<DocContent> getVersionList(Long resourceId) {
        checkResourceAccess(resourceId);
        return docContentMapper.selectVersionsByResourceId(resourceId);
    }

    @Override
    public DocContent getVersionDetail(Long versionId) {
        return docContentMapper.selectById(versionId);
    }

    private void checkResourceAccess(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        Long userId = currentUserUtil.getCurrentUserId();
        LambdaQueryWrapper<SpaceMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpaceMember::getSpaceId, resource.getSpaceId())
                .eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(wrapper) == 0) {
            throw new RuntimeException("无权访问该资源");
        }
    }
}
