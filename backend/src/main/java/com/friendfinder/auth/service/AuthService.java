package com.friendfinder.auth.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.auth.dto.AuthResponse;
import com.friendfinder.auth.dto.ForgotPasswordRequest;
import com.friendfinder.auth.dto.LoginRequest;
import com.friendfinder.auth.dto.PasswordResetResponse;
import com.friendfinder.auth.dto.RegisterRequest;
import com.friendfinder.auth.dto.ResetPasswordRequest;
import com.friendfinder.auth.model.PasswordResetToken;
import com.friendfinder.auth.repository.PasswordResetTokenRepository;
import com.friendfinder.security.JwtService;
import com.friendfinder.user.dto.UserResponse;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ActivityLogService activityLogService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordResetNotificationService passwordResetNotificationService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username is already in use");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already in use");
        }

        AppUser user = new AppUser(
                username,
                email,
                passwordEncoder.encode(request.password()),
                request.fullName().trim()
        );
        AppUser savedUser = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(savedUser), UserResponse.from(savedUser));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        AppUser user = userRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> userRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), request.password())
        );
        AppUser authenticatedUser = (AppUser) authentication.getPrincipal();
        activityLogService.record(authenticatedUser, ActivityAction.LOGIN, "USER", authenticatedUser.getUserId(), "{}");
        return new AuthResponse(jwtService.generateToken(authenticatedUser), UserResponse.from(authenticatedUser));
    }

    @Transactional(readOnly = true)
    public void logout(AppUser user) {
        activityLogService.record(user, ActivityAction.LOGOUT, "USER", user.getUserId(), "{}");
    }

    @Transactional
    public PasswordResetResponse requestPasswordReset(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(request.email().trim())
                .ifPresent(user -> {
                    Instant now = Instant.now();
                    passwordResetTokenRepository.invalidateActiveTokens(user.getUserId(), now);

                    String rawToken = generateResetToken();
                    PasswordResetToken resetToken = new PasswordResetToken(
                            user,
                            hashToken(rawToken),
                            now.plus(Duration.ofMinutes(30))
                    );
                    passwordResetTokenRepository.save(resetToken);
                    passwordResetNotificationService.send(user, rawToken);
                });

        return new PasswordResetResponse(
                "If an account exists for this email, a password reset link has been sent."
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Instant now = Instant.now();
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenHashAndUsedAtIsNull(hashToken(request.token().trim()))
                .filter(token -> token.isUsable(now))
                .orElseThrow(() -> new IllegalArgumentException("Reset link is invalid or expired"));

        AppUser user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        resetToken.markUsed(now);
    }

    private String generateResetToken() {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hash.append(String.format("%02x", value));
            }
            return hash.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Unable to create password reset token", exception);
        }
    }
}
