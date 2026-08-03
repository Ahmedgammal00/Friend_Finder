package com.friendfinder.friend.controller;

import com.friendfinder.friend.dto.FriendResponse;
import com.friendfinder.friend.service.FriendshipService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class FriendshipController {

    private final FriendshipService friendshipService;

    @GetMapping
    @Operation(summary = "List the current user's accepted friends")
    public PageResponse<FriendResponse> getFriends(
            @AuthenticationPrincipal AppUser user,
            @PageableDefault(size = 20, sort = "createdAt", direction = DESC) Pageable pageable
    ) {
        return PageResponse.from(friendshipService.getFriends(user.getUsername(), pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List a user's accepted friends")
    public PageResponse<FriendResponse> getUserFriends(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = DESC) Pageable pageable
    ) {
        return PageResponse.from(friendshipService.getFriendsForUser(userId, pageable));
    }
}
