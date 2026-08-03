package com.friendfinder.friend.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.friend.dto.CreateFriendRequest;
import com.friendfinder.friend.dto.FriendConnectionStatusResponse;
import com.friendfinder.friend.dto.FriendRequestResponse;
import com.friendfinder.friend.model.FriendRequest;
import com.friendfinder.friend.model.FriendRequestStatus;
import com.friendfinder.friend.repository.FriendRequestRepository;
import com.friendfinder.notification.model.NotificationType;
import com.friendfinder.notification.service.NotificationService;
import com.friendfinder.post.model.Friendship;
import com.friendfinder.post.repository.FriendshipRepository;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class FriendRequestServiceImpl implements FriendRequestService {

    private final FriendRequestRepository requestRepository;
    private final FriendshipRepository friendshipRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public FriendRequestResponse send(String username, CreateFriendRequest request) {
        AppUser sender = getUser(username);
        AppUser receiver = userRepository.findById(request.receiverId())
                .orElseThrow(() -> new IllegalArgumentException("Receiver was not found"));

        if (sender.getUserId().equals(receiver.getUserId())) {
            throw new IllegalArgumentException("You cannot send a friend request to yourself");
        }
        if (friendshipRepository.findBetween(sender.getUserId(), receiver.getUserId()).isPresent()) {
            throw new IllegalArgumentException("You are already friends");
        }
        if (requestRepository.findBetweenWithStatus(
                sender.getUserId(), receiver.getUserId(), FriendRequestStatus.PENDING
        ).isPresent()) {
            throw new IllegalArgumentException("A pending friend request already exists");
        }

        FriendRequest saved = requestRepository.save(new FriendRequest(sender, receiver));
        activityLogService.record(sender, ActivityAction.SEND_FRIEND_REQUEST, "FRIEND_REQUEST", saved.getRequestId(), "{}");
        notificationService.create(
                receiver,
                sender,
                NotificationType.FRIEND_REQUEST,
                "FRIEND_REQUEST",
                saved.getRequestId(),
                sender.getFullName() + " sent you a friend request."
        );
        return FriendRequestResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FriendRequestResponse> getReceived(String username, Pageable pageable) {
        AppUser receiver = getUser(username);
        return requestRepository.findByReceiverUserIdAndStatusOrderByCreatedAtDesc(
                        receiver.getUserId(), FriendRequestStatus.PENDING, pageable
                )
                .map(FriendRequestResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FriendRequestResponse> getSent(String username, Pageable pageable) {
        AppUser sender = getUser(username);
        return requestRepository.findBySenderUserIdAndStatusOrderByCreatedAtDesc(
                        sender.getUserId(), FriendRequestStatus.PENDING, pageable
                )
                .map(FriendRequestResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public FriendConnectionStatusResponse getStatus(String username, Long otherUserId) {
        AppUser user = getUser(username);
        AppUser otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));

        if (friendshipRepository.findBetween(user.getUserId(), otherUser.getUserId()).isPresent()) {
            return new FriendConnectionStatusResponse("FRIENDS", null);
        }

        return requestRepository.findBetweenWithStatus(
                        user.getUserId(), otherUser.getUserId(), FriendRequestStatus.PENDING
                )
                .map(request -> new FriendConnectionStatusResponse(
                        request.getSender().getUserId().equals(user.getUserId())
                                ? "PENDING_SENT" : "PENDING_RECEIVED",
                        request.getRequestId()
                ))
                .orElseGet(() -> new FriendConnectionStatusResponse("NONE", null));
    }

    @Override
    @Transactional
    public FriendRequestResponse accept(String username, Long requestId) {
        AppUser receiver = getUser(username);
        FriendRequest request = getPendingRequest(receiver, requestId);
        request.setStatus(FriendRequestStatus.ACCEPTED);
        request.setRespondedAt(Instant.now());

        AppUser first = request.getSender().getUserId() < request.getReceiver().getUserId()
                ? request.getSender() : request.getReceiver();
        AppUser second = first == request.getSender() ? request.getReceiver() : request.getSender();
        friendshipRepository.findBetween(first.getUserId(), second.getUserId())
                .orElseGet(() -> friendshipRepository.save(new Friendship(first, second)));

        notificationService.create(
                request.getSender(),
                request.getReceiver(),
                NotificationType.FRIEND_ACCEPTED,
                "FRIEND_REQUEST",
                request.getRequestId(),
                request.getReceiver().getFullName() + " accepted your friend request."
        );
        activityLogService.record(receiver, ActivityAction.ACCEPT_FRIEND_REQUEST, "FRIEND_REQUEST", requestId, "{}");

        return FriendRequestResponse.from(request);
    }

    @Override
    @Transactional
    public FriendRequestResponse reject(String username, Long requestId) {
        AppUser receiver = getUser(username);
        FriendRequest request = getPendingRequest(receiver, requestId);
        request.setStatus(FriendRequestStatus.REJECTED);
        request.setRespondedAt(Instant.now());
        activityLogService.record(receiver, ActivityAction.REJECT_FRIEND_REQUEST, "FRIEND_REQUEST", requestId, "{}");
        return FriendRequestResponse.from(request);
    }

    private FriendRequest getPendingRequest(AppUser receiver, Long requestId) {
        FriendRequest request = requestRepository.findForReceiver(requestId, receiver.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Friend request was not found"));
        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new IllegalArgumentException("Friend request is no longer pending");
        }
        return request;
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
