package com.friendfinder.media.dto;

import com.friendfinder.media.model.MediaFile;

import java.time.Instant;

public record MediaFileResponse(
        Long id,
        Long ownerId,
        String ownerUsername,
        String mediaType,
        String usageType,
        String originalFilename,
        String contentType,
        Long fileSizeBytes,
        String url,
        Instant createdAt
) {

    public static MediaFileResponse from(MediaFile mediaFile) {
        return new MediaFileResponse(
                mediaFile.getMediaId(),
                mediaFile.getOwner().getUserId(),
                mediaFile.getOwner().getUsername(),
                mediaFile.getMediaType().name(),
                mediaFile.getUsageType().name(),
                mediaFile.getOriginalFilename(),
                mediaFile.getContentType(),
                mediaFile.getFileSizeBytes(),
                "/api/v1/media/" + mediaFile.getMediaId() + "/file",
                mediaFile.getCreatedAt()
        );
    }
}
