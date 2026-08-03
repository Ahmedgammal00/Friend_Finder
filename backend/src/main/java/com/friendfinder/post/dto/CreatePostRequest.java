package com.friendfinder.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePostRequest(
        @NotBlank @Size(max = 4000) String caption,
        @Size(max = 4) List<Long> mediaIds
) {

    public CreatePostRequest {
        mediaIds = mediaIds == null ? List.of() : List.copyOf(mediaIds);
    }

    public CreatePostRequest(String caption) {
        this(caption, List.of());
    }
}
