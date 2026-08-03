package com.friendfinder.media.controller;

import com.friendfinder.media.dto.MediaFileResponse;
import com.friendfinder.common.api.PageResponse;
import com.friendfinder.media.model.MediaFile;
import com.friendfinder.media.model.MediaType;
import com.friendfinder.media.model.MediaUsageType;
import com.friendfinder.media.service.MediaService;
import com.friendfinder.user.model.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MediaController {

    private final MediaService mediaService;

    @GetMapping
    @Operation(summary = "List the current user's media")
    public PageResponse<MediaFileResponse> getMine(
            @AuthenticationPrincipal AppUser user,
            @RequestParam(required = false) MediaType type,
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return PageResponse.from(mediaService.getMine(user.getUsername(), type, pageable));
    }

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an image or video")
    public MediaFileResponse upload(
            @AuthenticationPrincipal AppUser user,
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "IMAGE") MediaType type,
            @RequestParam(defaultValue = "POST") MediaUsageType usageType
    ) {
        return mediaService.upload(user.getUsername(), file, type, usageType);
    }

    @GetMapping("/{mediaId}/file")
    @Operation(summary = "Read a stored media file")
    public ResponseEntity<Resource> file(@PathVariable Long mediaId) {
        MediaFile mediaFile = mediaService.getFile(mediaId);
        Resource resource = mediaService.loadFile(mediaFile);
        String contentType = mediaFile.getContentType() == null
                ? org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE
                : mediaFile.getContentType();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }
}
