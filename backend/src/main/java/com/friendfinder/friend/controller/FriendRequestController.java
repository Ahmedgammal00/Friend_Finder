package com.friendfinder.friend.controller;

import com.friendfinder.friend.dto.CreateFriendRequest;
import com.friendfinder.friend.dto.FriendConnectionStatusResponse;
import com.friendfinder.friend.dto.FriendRequestResponse;
import com.friendfinder.friend.service.FriendRequestService;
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

@RestController
@RequestMapping("/api/v1/friend-requests")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class FriendRequestController {

    private final FriendRequestService friendRequestService;

    @PostMapping
    @Operation(summary = "Send a friend request")
    public FriendRequestResponse send(
            @AuthenticationPrincipal AppUser user,
            @Valid @RequestBody CreateFriendRequest request
    ) {
        return friendRequestService.send(user.getUsername(), request);
    }

    @GetMapping("/received")
    @Operation(summary = "List pending received friend requests")
    public PageResponse<FriendRequestResponse> getReceived(
            @AuthenticationPrincipal AppUser user,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return PageResponse.from(friendRequestService.getReceived(user.getUsername(), pageable));
    }

    @GetMapping("/sent")
    @Operation(summary = "List pending sent friend requests")
    public PageResponse<FriendRequestResponse> getSent(
            @AuthenticationPrincipal AppUser user,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return PageResponse.from(friendRequestService.getSent(user.getUsername(), pageable));
    }

    @GetMapping("/status/{otherUserId}")
    @Operation(summary = "Get the connection status with another user")
    public FriendConnectionStatusResponse getStatus(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long otherUserId
    ) {
        return friendRequestService.getStatus(user.getUsername(), otherUserId);
    }

    @PostMapping("/{requestId}/accept")
    @Operation(summary = "Accept a friend request")
    public FriendRequestResponse accept(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long requestId
    ) {
        return friendRequestService.accept(user.getUsername(), requestId);
    }

    @PostMapping("/{requestId}/reject")
    @Operation(summary = "Reject a friend request")
    public FriendRequestResponse reject(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long requestId
    ) {
        return friendRequestService.reject(user.getUsername(), requestId);
    }
}
