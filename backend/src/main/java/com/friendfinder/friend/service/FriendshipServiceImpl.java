package com.friendfinder.friend.service;

import com.friendfinder.friend.dto.FriendResponse;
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
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final AppUserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<FriendResponse> getFriends(String username, Pageable pageable) {
        AppUser user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
        return getFriendsForUser(user.getUserId(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FriendResponse> getFriendsForUser(Long userId, Pageable pageable) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
        return friendshipRepository.findByUserOneUserIdOrUserTwoUserId(
                        user.getUserId(), user.getUserId(), pageable
                )
                .map(friendship -> FriendResponse.from(friendship, user.getUserId()));
    }
}
