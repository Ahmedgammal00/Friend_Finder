package com.friendfinder.media.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface MediaStorageService {

    StoredMedia store(MultipartFile file);

    Resource load(String storageName);

    record StoredMedia(String storageName) {}
}
