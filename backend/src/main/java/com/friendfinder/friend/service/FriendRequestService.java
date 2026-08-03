package com.friendfinder.friend.service;

import com.friendfinder.friend.dto.CreateFriendRequest;
import com.friendfinder.friend.dto.FriendConnectionStatusResponse;
import com.friendfinder.friend.dto.FriendRequestResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FriendRequestService {

    FriendRequestResponse send(String username, CreateFriendRequest request);

    Page<FriendRequestResponse> getReceived(String username, Pageable pageable);

    Page<FriendRequestResponse> getSent(String username, Pageable pageable);

    FriendConnectionStatusResponse getStatus(String username, Long otherUserId);

    FriendRequestResponse accept(String username, Long requestId);

    FriendRequestResponse reject(String username, Long requestId);
}
