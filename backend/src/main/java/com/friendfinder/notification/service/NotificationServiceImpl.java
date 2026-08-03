package com.friendfinder.notification.service;

import com.friendfinder.notification.dto.NotificationResponse;
import com.friendfinder.notification.model.Notification;
import com.friendfinder.notification.model.NotificationType;
import com.friendfinder.notification.repository.NotificationRepository;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(String username, boolean unreadOnly, Pageable pageable) {
        AppUser user = getUser(username);
        Page<Notification> notifications = unreadOnly
                ? notificationRepository.findByRecipientUserIdAndReadFalseOrderByCreatedAtDesc(user.getUserId(), pageable)
                : notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(user.getUserId(), pageable);
        return notifications.map(NotificationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        return notificationRepository.countByRecipientUserIdAndReadFalse(getUser(username).getUserId());
    }

    @Override
    @Transactional
    public NotificationResponse markRead(String username, Long notificationId) {
        AppUser user = getUser(username);
        Notification notification = notificationRepository.findByNotificationIdAndRecipientUserId(notificationId, user.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Notification was not found"));
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(java.time.Instant.now());
        }
        return NotificationResponse.from(notification);
    }

    @Override
    @Transactional
    public void markAllRead(String username) {
        notificationRepository.findByRecipientUserIdAndReadFalse(getUser(username).getUserId())
                .forEach(notification -> {
                    notification.setRead(true);
                    notification.setReadAt(java.time.Instant.now());
                });
    }

    @Override
    @Transactional
    public void create(AppUser recipient, AppUser actor, NotificationType type, String entityType, Long entityId, String message) {
        if (recipient == null || actor != null && recipient.getUserId().equals(actor.getUserId())) {
            return;
        }
        notificationRepository.save(new Notification(recipient, actor, type, entityType, entityId, message));
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
