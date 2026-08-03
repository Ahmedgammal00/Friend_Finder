package com.friendfinder.comment.dto;

import com.friendfinder.comment.model.Comment;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long postId,
        Long authorId,
        String authorUsername,
        String authorFullName,
        String authorProfilePhotoUrl,
        String content,
        Instant createdAt
) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getCommentId(),
                comment.getPost().getPostId(),
                comment.getAuthor().getUserId(),
                comment.getAuthor().getUsername(),
                comment.getAuthor().getFullName(),
                comment.getAuthor().getProfilePhotoUrl(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}
