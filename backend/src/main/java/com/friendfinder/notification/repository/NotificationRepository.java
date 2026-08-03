package com.friendfinder.notification.repository;

import com.friendfinder.notification.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    Page<Notification> findByRecipientUserIdAndReadFalseOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    long countByRecipientUserIdAndReadFalse(Long recipientId);

    List<Notification> findByRecipientUserIdAndReadFalse(Long recipientId);

    Optional<Notification> findByNotificationIdAndRecipientUserId(Long notificationId, Long recipientId);
}
