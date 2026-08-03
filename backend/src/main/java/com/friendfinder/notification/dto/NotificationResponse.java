package com.friendfinder.notification.dto;

import com.friendfinder.notification.model.Notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        Long actorId,
        String actorUsername,
        String actorFullName,
        String actorProfilePhotoUrl,
        String type,
        String entityType,
        Long entityId,
        String message,
        boolean read,
        Instant createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getActor() == null ? null : notification.getActor().getUserId(),
                notification.getActor() == null ? null : notification.getActor().getUsername(),
                notification.getActor() == null ? null : notification.getActor().getFullName(),
                notification.getActor() == null ? null : notification.getActor().getProfilePhotoUrl(),
                notification.getType().name(),
                notification.getEntityType(),
                notification.getEntityId(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
