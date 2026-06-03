package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.TagRequest;
import com.teambox.server.entity.ResourceTag;
import com.teambox.server.entity.Tag;
import com.teambox.server.mapper.ResourceTagMapper;
import com.teambox.server.mapper.TagMapper;
import com.teambox.server.service.TagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;
    private final ResourceTagMapper resourceTagMapper;

    public TagServiceImpl(TagMapper tagMapper, ResourceTagMapper resourceTagMapper) {
        this.tagMapper = tagMapper;
        this.resourceTagMapper = resourceTagMapper;
    }

    @Override
    public List<Tag> getSpaceTags(Long spaceId) {
        return tagMapper.selectList(
                new LambdaQueryWrapper<Tag>().eq(Tag::getSpaceId, spaceId));
    }

    @Override
    public Tag createTag(Long spaceId, TagRequest request) {
        Tag tag = new Tag();
        tag.setSpaceId(spaceId);
        tag.setName(request.getName());
        tag.setColor(request.getColor() != null ? request.getColor() : "#3370FF");
        tagMapper.insert(tag);
        return tag;
    }

    @Override
    public void deleteTag(Long tagId) {
        tagMapper.deleteById(tagId);
        resourceTagMapper.delete(new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getTagId, tagId));
    }

    @Override
    public void addTagToResource(Long resourceId, Long tagId) {
        ResourceTag rt = new ResourceTag();
        rt.setResourceId(resourceId);
        rt.setTagId(tagId);
        resourceTagMapper.insert(rt);
    }

    @Override
    public void removeTagFromResource(Long resourceId, Long tagId) {
        resourceTagMapper.delete(
                new LambdaQueryWrapper<ResourceTag>()
                        .eq(ResourceTag::getResourceId, resourceId)
                        .eq(ResourceTag::getTagId, tagId));
    }
}
