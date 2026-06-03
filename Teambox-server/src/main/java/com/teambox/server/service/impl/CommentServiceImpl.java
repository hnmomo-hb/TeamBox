package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.dto.CommentRequest;
import com.teambox.server.entity.Comment;
import com.teambox.server.entity.Notification;
import com.teambox.server.entity.Resource;
import com.teambox.server.entity.User;
import com.teambox.server.mapper.CommentMapper;
import com.teambox.server.mapper.NotificationMapper;
import com.teambox.server.mapper.ResourceMapper;
import com.teambox.server.mapper.UserMapper;
import com.teambox.server.service.CommentService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CommentServiceImpl implements CommentService {
    private final CommentMapper commentMapper;
    private final NotificationMapper notificationMapper;
    private final ResourceMapper resourceMapper;
    private final UserMapper userMapper;

    public CommentServiceImpl(CommentMapper cm, NotificationMapper nm, ResourceMapper rm, UserMapper um) {
        this.commentMapper = cm; this.notificationMapper = nm; this.resourceMapper = rm; this.userMapper = um;
    }

    @Override
    public List<Comment> getComments(Long resourceId) {
        return commentMapper.selectList(
            new LambdaQueryWrapper<Comment>().eq(Comment::getResourceId, resourceId)
                .orderByAsc(Comment::getCreatedAt));
    }

    @Override
    public Comment addComment(Long resourceId, Long userId, CommentRequest req) {
        Comment c = new Comment();
        c.setResourceId(resourceId); c.setUserId(userId); c.setContent(req.getContent());
        c.setSelectionJson(req.getSelectionJson()); c.setParentId(req.getParentId());
        c.setResolved(false); c.setCreatedAt(LocalDateTime.now()); c.setUpdatedAt(LocalDateTime.now());
        commentMapper.insert(c);

        // notify parent comment author or doc creator
        Resource res = resourceMapper.selectById(resourceId);
        User commenter = userMapper.selectById(userId);
        String name = commenter != null ? commenter.getNickname() : "用户";
        String docName = res != null ? res.getName() : "";

        if (req.getParentId() != null) {
            Comment parent = commentMapper.selectById(req.getParentId());
            if (parent != null && !parent.getUserId().equals(userId)) {
                Notification n = new Notification();
                n.setUserId(parent.getUserId()); n.setType("COMMENT"); n.setResourceId(resourceId);
                n.setContent(name + " 回复了你在「" + docName + "」中的批注");
                n.setIsRead(0); n.setCreateTime(LocalDateTime.now());
                notificationMapper.insert(n);
            }
        }
        return c;
    }

    @Override
    public void resolveComment(Long id) {
        Comment c = commentMapper.selectById(id);
        if (c != null) { c.setResolved(!Boolean.TRUE.equals(c.getResolved())); c.setUpdatedAt(LocalDateTime.now()); commentMapper.updateById(c); }
    }

    @Override
    public void deleteComment(Long id) { commentMapper.deleteById(id); }
}
