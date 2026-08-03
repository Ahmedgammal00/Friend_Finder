package com.friendfinder.post.controller;

import com.friendfinder.post.dto.CreatePostRequest;
import com.friendfinder.post.dto.PostResponse;
import com.friendfinder.post.dto.UpdatePostRequest;
import com.friendfinder.post.service.PostService;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PostController {

    private final PostService postService;

    @GetMapping("/feed")
    @Operation(summary = "Get the current user's feed")
    public PageResponse<PostResponse> getFeed(
            @AuthenticationPrincipal AppUser user,
            @PageableDefault(size = 10, sort = "createdAt", direction = DESC) Pageable pageable
    ) {
        return PageResponse.from(postService.getFeed(user.getUsername(), pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get posts authored by a user")
    public PageResponse<PostResponse> getUserPosts(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long userId,
            @PageableDefault(size = 10, sort = "createdAt", direction = DESC) Pageable pageable
    ) {
        return PageResponse.from(postService.getUserPosts(userId, user.getUserId(), pageable));
    }

    @PostMapping
    @Operation(summary = "Create a text post")
    public PostResponse createPost(
            @AuthenticationPrincipal AppUser user,
            @Valid @RequestBody CreatePostRequest request
    ) {
        return postService.createPost(user.getUsername(), request);
    }

    @PatchMapping("/{postId}")
    @Operation(summary = "Edit a post owned by the current user")
    public PostResponse updatePost(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long postId,
            @Valid @RequestBody UpdatePostRequest request
    ) {
        return postService.updatePost(user.getUsername(), postId, request);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a post owned by the current user")
    public void deletePost(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long postId
    ) {
        postService.deletePost(user.getUsername(), postId);
    }
}
