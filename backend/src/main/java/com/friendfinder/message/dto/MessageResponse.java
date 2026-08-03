package com.friendfinder.message.dto;

import com.friendfinder.message.model.Message;

import java.time.Instant;

public record MessageResponse(
        Long id,
        Long senderId,
        String senderUsername,
        String senderFullName,
        Long receiverId,
        String content,
        Instant createdAt,
        Instant readAt
) {

    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getMessageId(),
                message.getSender().getUserId(),
                message.getSender().getUsername(),
                message.getSender().getFullName(),
                message.getReceiver().getUserId(),
                message.getContent(),
                message.getCreatedAt(),
                message.getReadAt()
        );
    }
}
