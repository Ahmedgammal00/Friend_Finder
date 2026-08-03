package com.friendfinder.message.service;

import com.friendfinder.message.dto.MessageResponse;
import com.friendfinder.message.dto.SendMessageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MessageService {

    Page<MessageResponse> getThread(String username, Long otherUserId, Pageable pageable);

    long getUnreadCount(String username);

    MessageResponse send(String username, Long receiverId, SendMessageRequest request);
}
