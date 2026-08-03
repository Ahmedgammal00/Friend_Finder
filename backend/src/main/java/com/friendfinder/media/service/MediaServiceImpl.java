package com.friendfinder.media.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.media.dto.MediaFileResponse;
import com.friendfinder.media.model.MediaFile;
import com.friendfinder.media.model.MediaType;
import com.friendfinder.media.model.MediaUsageType;
import com.friendfinder.media.repository.MediaFileRepository;
import com.friendfinder.media.storage.MediaStorageService;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private static final long MAX_FILE_SIZE = 25L * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
            "video/mp4", "video/webm", "video/quicktime"
    );

    private final AppUserRepository userRepository;
    private final MediaFileRepository mediaFileRepository;
    private final MediaStorageService storageService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional(readOnly = true)
    public Page<MediaFileResponse> getMine(String username, MediaType mediaType, Pageable pageable) {
        AppUser user = getUser(username);
        Page<MediaFile> media = mediaType == null
                ? mediaFileRepository.findByOwnerUserIdOrderByCreatedAtDesc(user.getUserId(), pageable)
                : mediaFileRepository.findByOwnerUserIdAndMediaTypeOrderByCreatedAtDesc(
                        user.getUserId(), mediaType, pageable
                );
        return media.map(MediaFileResponse::from);
    }

    @Override
    @Transactional
    public MediaFileResponse upload(
            String username,
            MultipartFile file,
            MediaType mediaType,
            MediaUsageType usageType
    ) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A media file is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Media files must be 25 MB or smaller");
        }
        if (mediaType == null || usageType == null) {
            throw new IllegalArgumentException("Media type and usage type are required");
        }

        String contentType = file.getContentType();
        validateContentType(mediaType, contentType);
        if (usageType != MediaUsageType.POST && mediaType != MediaType.IMAGE) {
            throw new IllegalArgumentException("Profile and cover photos must be images");
        }

        AppUser user = getUser(username);
        MediaStorageService.StoredMedia stored = storageService.store(file);
        MediaFile mediaFile = mediaFileRepository.save(new MediaFile(
                user,
                mediaType,
                usageType,
                stored.storageName(),
                file.getOriginalFilename(),
                contentType,
                file.getSize()
        ));
        activityLogService.record(
                user,
                mediaType == MediaType.IMAGE ? ActivityAction.UPLOAD_IMAGE : ActivityAction.UPLOAD_VIDEO,
                "MEDIA",
                mediaFile.getMediaId(),
                "{}"
        );
        return MediaFileResponse.from(mediaFile);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFile getFile(Long mediaId) {
        return mediaFileRepository.findById(mediaId)
                .orElseThrow(() -> new IllegalArgumentException("Media file was not found"));
    }

    @Override
    public Resource loadFile(MediaFile mediaFile) {
        return storageService.load(mediaFile.getStorageUrl());
    }

    private void validateContentType(MediaType mediaType, String contentType) {
        String normalizedType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (!ALLOWED_IMAGE_TYPES.contains(normalizedType) && !ALLOWED_VIDEO_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("Only image and video files are supported");
        }
        if (mediaType == MediaType.IMAGE && !ALLOWED_IMAGE_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("The selected file is not an image");
        }
        if (mediaType == MediaType.VIDEO && !ALLOWED_VIDEO_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("The selected file is not a video");
        }
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
