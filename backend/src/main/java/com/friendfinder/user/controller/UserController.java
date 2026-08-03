package com.friendfinder.user.controller;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.user.dto.UserResponse;
import com.friendfinder.user.dto.UserSummary;
import com.friendfinder.user.dto.UpdateProfileRequest;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final AppUserRepository userRepository;
    private final ActivityLogService activityLogService;

    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal AppUser user) {
        return UserResponse.from(user);
    }

    @PatchMapping("/me")
    public UserResponse updateCurrentUser(
            @AuthenticationPrincipal AppUser user,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        if (request.fullName() != null && !request.fullName().trim().isEmpty()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.about() != null) {
            user.setAbout(request.about().trim());
        }
        if (request.profilePhotoUrl() != null) {
            user.setProfilePhotoUrl(request.profilePhotoUrl().trim());
        }
        if (request.coverPhotoUrl() != null) {
            user.setCoverPhotoUrl(request.coverPhotoUrl().trim());
        }
        AppUser savedUser = userRepository.save(user);
        activityLogService.record(savedUser, ActivityAction.UPDATE_PROFILE, "USER", savedUser.getUserId(), "{}");
        return UserResponse.from(savedUser);
    }

    @GetMapping("/search")
    public PageResponse<UserSummary> searchUsers(
            @AuthenticationPrincipal AppUser user,
            @RequestParam Map<String, String> queryParameters,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        String normalizedQuery = queryParameters.getOrDefault("q", queryParameters.getOrDefault("query", "")).trim();
        if (normalizedQuery.length() < 1) {
            return PageResponse.from(Page.empty(pageable));
        }
        return PageResponse.from(userRepository.findDistinctByUserIdNotAndUsernameContainingIgnoreCaseOrUserIdNotAndFullNameContainingIgnoreCase(
                        user.getUserId(),
                        normalizedQuery,
                        user.getUserId(),
                        normalizedQuery,
                        pageable
                ).map(UserSummary::from));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/suggestions")
    public PageResponse<UserSummary> getSuggestions(
            @AuthenticationPrincipal AppUser user,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return PageResponse.from(userRepository.findSuggestedUsers(user.getUserId(), pageable)
                .map(UserSummary::from));
    }
}
