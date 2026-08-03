package com.friendfinder.notification.service;

import com.friendfinder.notification.dto.NotificationResponse;
import com.friendfinder.notification.model.NotificationType;
import com.friendfinder.user.model.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    Page<NotificationResponse> getNotifications(String username, boolean unreadOnly, Pageable pageable);

    long getUnreadCount(String username);

    NotificationResponse markRead(String username, Long notificationId);

    void markAllRead(String username);

    void create(AppUser recipient, AppUser actor, NotificationType type, String entityType, Long entityId, String message);
}
