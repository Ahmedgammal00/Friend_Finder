package com.friendfinder.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 150) String fullName,
        @Size(max = 1000) String about,
        @Size(max = 1024) String profilePhotoUrl,
        @Size(max = 1024) String coverPhotoUrl
) {
}
