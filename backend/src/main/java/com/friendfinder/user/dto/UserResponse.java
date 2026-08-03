package com.friendfinder.user.dto;

import com.friendfinder.user.model.AppUser;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String about,
        String profilePhotoUrl,
        String coverPhotoUrl,
        Instant joinedAt
) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAbout(),
                user.getProfilePhotoUrl(),
                user.getCoverPhotoUrl(),
                user.getCreatedAt()
        );
    }
}
