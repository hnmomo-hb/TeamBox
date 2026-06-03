package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.Notification;
import com.teambox.server.mapper.NotificationMapper;
import com.teambox.server.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper) { this.notificationMapper = notificationMapper; }

    @Override
    public List<Notification> getMyNotifications(Long userId) {
        return notificationMapper.selectList(
            new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime).last("LIMIT 20"));
    }

    @Override
    public void markAsRead(Long id) {
        Notification n = notificationMapper.selectById(id);
        if (n != null) { n.setIsRead(1); notificationMapper.updateById(n); }
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationMapper.selectCount(
            new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0));
    }

    @Override
    public void create(Long userId, String type, String content, Long resourceId) {
        Notification n = new Notification();
        n.setUserId(userId); n.setType(type); n.setContent(content); n.setResourceId(resourceId);
        n.setIsRead(0); n.setCreateTime(java.time.LocalDateTime.now());
        notificationMapper.insert(n);
    }
}
