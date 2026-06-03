package com.teambox.server.service;

import com.teambox.server.dto.CommentRequest;
import com.teambox.server.entity.Comment;
import java.util.List;

public interface CommentService {
    List<Comment> getComments(Long resourceId);
    Comment addComment(Long resourceId, Long userId, CommentRequest req);
    void resolveComment(Long id);
    void deleteComment(Long id);
}
