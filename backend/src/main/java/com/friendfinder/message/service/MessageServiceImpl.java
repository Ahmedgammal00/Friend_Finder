package com.friendfinder.message.service;

import com.friendfinder.message.dto.MessageResponse;
import com.friendfinder.message.dto.SendMessageRequest;
import com.friendfinder.message.model.Message;
import com.friendfinder.message.repository.MessageRepository;
import com.friendfinder.post.repository.FriendshipRepository;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final AppUserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    @Override
    @Transactional
    public Page<MessageResponse> getThread(String username, Long otherUserId, Pageable pageable) {
        AppUser currentUser = getUser(username);
        AppUser otherUser = getOtherUser(otherUserId);
        ensureFriends(currentUser, otherUser);
        messageRepository.findBySenderUserIdAndReceiverUserIdAndReadAtIsNull(otherUser.getUserId(), currentUser.getUserId())
                .forEach(message -> message.setReadAt(java.time.Instant.now()));
        return messageRepository.findThread(currentUser.getUserId(), otherUser.getUserId(), pageable)
                .map(MessageResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        return messageRepository.countByReceiverUserIdAndReadAtIsNull(getUser(username).getUserId());
    }

    @Override
    @Transactional
    public MessageResponse send(String username, Long receiverId, SendMessageRequest request) {
        AppUser sender = getUser(username);
        AppUser receiver = getOtherUser(receiverId);
        ensureFriends(sender, receiver);
        Message message = messageRepository.save(new Message(sender, receiver, request.content().trim()));
        return MessageResponse.from(message);
    }

    private void ensureFriends(AppUser first, AppUser second) {
        if (first.getUserId().equals(second.getUserId())) {
            throw new IllegalArgumentException("You cannot message yourself");
        }
        if (friendshipRepository.findBetween(first.getUserId(), second.getUserId()).isEmpty()) {
            throw new IllegalArgumentException("You can message accepted friends only");
        }
    }

    private AppUser getOtherUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
