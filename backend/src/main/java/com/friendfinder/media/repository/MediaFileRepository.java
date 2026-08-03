package com.friendfinder.media.repository;

import com.friendfinder.media.model.MediaFile;
import com.friendfinder.media.model.MediaType;
import com.friendfinder.media.model.MediaUsageType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {

    Page<MediaFile> findByOwnerUserIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    Page<MediaFile> findByOwnerUserIdAndMediaTypeOrderByCreatedAtDesc(
            Long ownerId,
            MediaType mediaType,
            Pageable pageable
    );

    List<MediaFile> findAllByMediaIdInAndOwnerUserIdAndUsageType(
            List<Long> mediaIds,
            Long ownerId,
            MediaUsageType usageType
    );
}
