package com.teambox.server.service;

import com.teambox.server.entity.Notification;
import java.util.List;

public interface NotificationService {
    List<Notification> getMyNotifications(Long userId);
    void markAsRead(Long id);
    long getUnreadCount(Long userId);
    void create(Long userId, String type, String content, Long resourceId);
}
