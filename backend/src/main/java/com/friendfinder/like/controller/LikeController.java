package com.friendfinder.like.controller;

import com.friendfinder.like.dto.PostLikeResponse;
import com.friendfinder.like.service.LikeService;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/posts/{postId}/like")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    @Operation(summary = "Like a post")
    public PostLikeResponse like(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long postId
    ) {
        return likeService.like(user.getUsername(), postId);
    }

    @DeleteMapping
    @Operation(summary = "Unlike a post")
    public PostLikeResponse unlike(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long postId
    ) {
        return likeService.unlike(user.getUsername(), postId);
    }
}
