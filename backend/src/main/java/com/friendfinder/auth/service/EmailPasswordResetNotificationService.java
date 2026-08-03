package com.friendfinder.auth.service;

import com.friendfinder.user.model.AppUser;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class EmailPasswordResetNotificationService implements PasswordResetNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailPasswordResetNotificationService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Value("${app.password-reset.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Override
    public void send(AppUser user, String rawToken) {
        String resetLink = buildResetLink(rawToken);
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailHost.isBlank()) {
            log.warn("Password reset email is not configured. Development reset link for {}: {}", user.getEmail(), resetLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        if (!mailFrom.isBlank()) {
            message.setFrom(mailFrom);
        }
        message.setSubject("Friend Finder password reset");
        message.setText("Hello " + user.getFullName() + ",\n\n"
                + "Use this link to choose a new password. It expires in 30 minutes:\n"
                + resetLink + "\n\n"
                + "If you did not request this, you can ignore this email.");
        mailSender.send(message);
    }

    private String buildResetLink(String rawToken) {
        String baseUrl = frontendUrl.endsWith("/") ? frontendUrl.substring(0, frontendUrl.length() - 1) : frontendUrl;
        return baseUrl + "/reset-password?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
    }
}
