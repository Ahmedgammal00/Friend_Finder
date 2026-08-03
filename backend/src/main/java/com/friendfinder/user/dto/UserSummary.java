package com.friendfinder.user.dto;

import com.friendfinder.user.model.AppUser;

public record UserSummary(
        Long id,
        String username,
        String fullName,
        String profilePhotoUrl
) {

    public static UserSummary from(AppUser user) {
        return new UserSummary(
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getProfilePhotoUrl()
        );
    }
}
