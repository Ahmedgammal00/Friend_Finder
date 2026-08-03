package com.friendfinder.friend.dto;

import com.friendfinder.friend.model.FriendRequest;
import com.friendfinder.user.dto.UserSummary;

import java.time.Instant;

public record FriendRequestResponse(
        Long id,
        UserSummary sender,
        UserSummary receiver,
        String status,
        Instant createdAt,
        Instant respondedAt
) {

    public static FriendRequestResponse from(FriendRequest request) {
        return new FriendRequestResponse(
                request.getRequestId(),
                UserSummary.from(request.getSender()),
                UserSummary.from(request.getReceiver()),
                request.getStatus().name(),
                request.getCreatedAt(),
                request.getRespondedAt()
        );
    }
}
