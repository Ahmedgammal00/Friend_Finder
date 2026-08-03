package com.friendfinder.friend.dto;

public record FriendConnectionStatusResponse(
        String status,
        Long requestId
) {
}
