package com.teambox.server.service;

import com.teambox.server.dto.TagRequest;
import com.teambox.server.entity.Tag;

import java.util.List;

public interface TagService {

    List<Tag> getSpaceTags(Long spaceId);

    Tag createTag(Long spaceId, TagRequest request);

    void deleteTag(Long tagId);

    void addTagToResource(Long resourceId, Long tagId);

    void removeTagFromResource(Long resourceId, Long tagId);
}
