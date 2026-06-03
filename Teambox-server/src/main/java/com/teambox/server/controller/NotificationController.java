package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.entity.Notification;
import com.teambox.server.service.NotificationService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final CurrentUserUtil currentUserUtil;

    public NotificationController(NotificationService notificationService, CurrentUserUtil currentUserUtil) {
        this.notificationService = notificationService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping
    public Result<List<Notification>> list() {
        return Result.success(notificationService.getMyNotifications(currentUserUtil.getCurrentUserId()));
    }

    @GetMapping("/unread-count")
    public Result<Map<String,Long>> unreadCount() {
        return Result.success(Map.of("count", notificationService.getUnreadCount(currentUserUtil.getCurrentUserId())));
    }

    @PutMapping("/{id}/read")
    public Result<String> markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success("ok");
    }
}
