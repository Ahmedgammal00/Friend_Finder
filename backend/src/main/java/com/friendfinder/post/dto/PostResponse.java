package com.friendfinder.post.dto;

import com.friendfinder.media.dto.MediaFileResponse;
import com.friendfinder.post.model.Post;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public record PostResponse(
        Long id,
        Long authorId,
        String authorUsername,
        String authorFullName,
        String authorProfilePhotoUrl,
        String caption,
        Instant createdAt,
        long likesCount,
        long commentsCount,
        boolean likedByCurrentUser,
        List<MediaFileResponse> media
) {

    public static PostResponse from(Post post) {
        return from(post, 0, 0, false);
    }

    public static PostResponse from(Post post, long likesCount, long commentsCount, boolean likedByCurrentUser) {
        return new PostResponse(
                post.getPostId(),
                post.getAuthor().getUserId(),
                post.getAuthor().getUsername(),
                post.getAuthor().getFullName(),
                post.getAuthor().getProfilePhotoUrl(),
                post.getCaption(),
                post.getCreatedAt(),
                likesCount,
                commentsCount,
                likedByCurrentUser,
                post.getMedia().stream()
                        .map(postMedia -> MediaFileResponse.from(postMedia.getMediaFile()))
                        .collect(Collectors.toList())
        );
    }
}
