package com.friendfinder.friend.service;

import com.friendfinder.friend.dto.FriendResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FriendshipService {

    Page<FriendResponse> getFriends(String username, Pageable pageable);

    Page<FriendResponse> getFriendsForUser(Long userId, Pageable pageable);
}
