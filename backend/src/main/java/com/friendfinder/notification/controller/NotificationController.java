package com.friendfinder.notification.controller;

import com.friendfinder.notification.dto.NotificationResponse;
import com.friendfinder.notification.service.NotificationService;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "List current user notifications")
    public PageResponse<NotificationResponse> getNotifications(
            @AuthenticationPrincipal AppUser user,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @PageableDefault(size = 30) Pageable pageable
    ) {
        return PageResponse.from(notificationService.getNotifications(user.getUsername(), unreadOnly, pageable));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get current user unread notification count")
    public long getUnreadCount(@AuthenticationPrincipal AppUser user) {
        return notificationService.getUnreadCount(user.getUsername());
    }

    @PostMapping("/{notificationId}/read")
    @Operation(summary = "Mark one notification as read")
    public NotificationResponse markRead(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long notificationId
    ) {
        return notificationService.markRead(user.getUsername(), notificationId);
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public void markAllRead(@AuthenticationPrincipal AppUser user) {
        notificationService.markAllRead(user.getUsername());
    }
}
