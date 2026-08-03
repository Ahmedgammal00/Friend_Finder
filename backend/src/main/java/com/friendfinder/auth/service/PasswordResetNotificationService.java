package com.friendfinder.auth.service;

import com.friendfinder.user.model.AppUser;

public interface PasswordResetNotificationService {

    void send(AppUser user, String rawToken);
}
