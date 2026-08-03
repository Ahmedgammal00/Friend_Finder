package com.friendfinder.friend.dto;

import com.friendfinder.post.model.Friendship;
import com.friendfinder.user.dto.UserSummary;

import java.time.Instant;

public record FriendResponse(
        UserSummary friend,
        Instant connectedAt
) {

    public static FriendResponse from(Friendship friendship, Long currentUserId) {
        return new FriendResponse(
                UserSummary.from(friendship.getUserOne().getUserId().equals(currentUserId)
                        ? friendship.getUserTwo()
                        : friendship.getUserOne()),
                friendship.getCreatedAt()
        );
    }
}
