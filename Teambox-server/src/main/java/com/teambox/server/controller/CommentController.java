package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.dto.CommentRequest;
import com.teambox.server.entity.Comment;
import com.teambox.server.service.CommentService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentController {
    private final CommentService commentService;
    private final CurrentUserUtil currentUserUtil;

    public CommentController(CommentService commentService, CurrentUserUtil currentUserUtil) {
        this.commentService = commentService; this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/docs/{resourceId}/comments")
    public Result<List<Comment>> getComments(@PathVariable Long resourceId) {
        return Result.success(commentService.getComments(resourceId));
    }

    @PostMapping("/docs/{resourceId}/comments")
    public Result<Comment> addComment(@PathVariable Long resourceId, @RequestBody CommentRequest req) {
        Long userId = currentUserUtil.getCurrentUserId();
        return Result.success(commentService.addComment(resourceId, userId, req));
    }

    @PutMapping("/comments/{id}/resolve")
    public Result<String> resolve(@PathVariable Long id) {
        commentService.resolveComment(id);
        return Result.success("ok");
    }

    @DeleteMapping("/comments/{id}")
    public Result<String> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success("ok");
    }
}
