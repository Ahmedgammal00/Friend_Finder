package com.friendfinder.auth.dto;

import com.friendfinder.user.dto.UserResponse;

public record AuthResponse(String token, UserResponse user) {
}
