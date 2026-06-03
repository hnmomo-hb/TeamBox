package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.TagRequest;
import com.teambox.server.entity.Tag;
import com.teambox.server.service.TagService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces/{spaceId}")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tags")
    public Result<List<Tag>> listTags(@PathVariable Long spaceId) {
        return Result.success(tagService.getSpaceTags(spaceId));
    }

    @PostMapping("/tags")
    public Result<Tag> createTag(@PathVariable Long spaceId,
                                 @RequestBody TagRequest request) {
        return Result.success(tagService.createTag(spaceId, request));
    }

    @DeleteMapping("/tags/{tagId}")
    public Result<String> deleteTag(@PathVariable Long spaceId,
                                    @PathVariable Long tagId) {
        tagService.deleteTag(tagId);
        return Result.success("删除成功");
    }

    @PostMapping("/resources/{resourceId}/tags/{tagId}")
    public Result<String> addTag(@PathVariable Long spaceId,
                                 @PathVariable Long resourceId,
                                 @PathVariable Long tagId) {
        tagService.addTagToResource(resourceId, tagId);
        return Result.success("添加成功");
    }

    @DeleteMapping("/resources/{resourceId}/tags/{tagId}")
    public Result<String> removeTag(@PathVariable Long spaceId,
                                    @PathVariable Long resourceId,
                                    @PathVariable Long tagId) {
        tagService.removeTagFromResource(resourceId, tagId);
        return Result.success("移除成功");
    }
}
