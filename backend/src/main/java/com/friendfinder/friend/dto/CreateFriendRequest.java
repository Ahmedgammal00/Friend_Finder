package com.friendfinder.friend.dto;

import jakarta.validation.constraints.NotNull;

public record CreateFriendRequest(@NotNull Long receiverId) {
}
