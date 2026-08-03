package com.friendfinder.message.controller;

import com.friendfinder.message.dto.MessageResponse;
import com.friendfinder.message.dto.SendMessageRequest;
import com.friendfinder.message.service.MessageService;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.ASC;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/unread-count")
    @Operation(summary = "Get current user unread message count")
    public long getUnreadCount(@AuthenticationPrincipal AppUser user) {
        return messageService.getUnreadCount(user.getUsername());
    }

    @GetMapping("/thread/{otherUserId}")
    @Operation(summary = "Get a direct message thread with a friend")
    public PageResponse<MessageResponse> getThread(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long otherUserId,
            @PageableDefault(size = 50, sort = "createdAt", direction = ASC) Pageable pageable
    ) {
        return PageResponse.from(messageService.getThread(user.getUsername(), otherUserId, pageable));
    }

    @PostMapping("/{receiverId}")
    @Operation(summary = "Send a direct message to a friend")
    public MessageResponse send(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long receiverId,
            @Valid @RequestBody SendMessageRequest request
    ) {
        return messageService.send(user.getUsername(), receiverId, request);
    }
}
