package com.friendfinder.comment.controller;

import com.friendfinder.comment.dto.CommentResponse;
import com.friendfinder.comment.dto.CreateCommentRequest;
import com.friendfinder.comment.service.CommentService;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.ASC;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/posts/{postId}/comments")
    @Operation(summary = "List comments for a post")
    public PageResponse<CommentResponse> getComments(
            @PathVariable Long postId,
            @PageableDefault(size = 20, sort = "createdAt", direction = ASC) Pageable pageable
    ) {
        return PageResponse.from(commentService.getComments(postId, pageable));
    }

    @PostMapping("/posts/{postId}/comments")
    @Operation(summary = "Add a comment to a post")
    public CommentResponse addComment(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return commentService.addComment(user.getUsername(), postId, request);
    }

    @DeleteMapping("/comments/{commentId}")
    @Operation(summary = "Delete a comment owned by the current user")
    public void deleteComment(
            @AuthenticationPrincipal AppUser user,
            @PathVariable Long commentId
    ) {
        commentService.deleteComment(user.getUsername(), commentId);
    }
}
