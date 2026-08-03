package com.friendfinder.media.service;

import com.friendfinder.media.dto.MediaFileResponse;
import com.friendfinder.media.model.MediaFile;
import com.friendfinder.media.model.MediaType;
import com.friendfinder.media.model.MediaUsageType;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface MediaService {

    Page<MediaFileResponse> getMine(String username, MediaType mediaType, Pageable pageable);

    MediaFileResponse upload(
            String username,
            MultipartFile file,
            MediaType mediaType,
            MediaUsageType usageType
    );

    MediaFile getFile(Long mediaId);

    Resource loadFile(MediaFile mediaFile);
}
