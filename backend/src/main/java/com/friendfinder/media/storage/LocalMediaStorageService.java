package com.friendfinder.media.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
public class LocalMediaStorageService implements MediaStorageService {

    private final Path storageRoot;

    public LocalMediaStorageService(
            @Value("${app.storage.media-directory:../output/uploads}") String mediaDirectory
    ) {
        this.storageRoot = Paths.get(mediaDirectory).toAbsolutePath().normalize();
    }

    @Override
    public StoredMedia store(MultipartFile file) {
        try {
            Files.createDirectories(storageRoot);
            String originalFilename = StringUtils.cleanPath(
                    Objects.requireNonNullElse(file.getOriginalFilename(), "media")
            );
            String extension = extensionOf(originalFilename);
            String storedName = UUID.randomUUID() + extension;
            Path destination = storageRoot.resolve(storedName).normalize();
            if (!destination.startsWith(storageRoot)) {
                throw new IllegalArgumentException("Invalid media filename");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return new StoredMedia(storedName);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Media file could not be stored", exception);
        }
    }

    @Override
    public Resource load(String storageName) {
        try {
            Path file = storageRoot.resolve(storageName).normalize();
            if (!file.startsWith(storageRoot)) {
                throw new IllegalArgumentException("Invalid media path");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Media file was not found");
            }
            return resource;
        } catch (IOException exception) {
            throw new IllegalArgumentException("Media file could not be loaded", exception);
        }
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1 || filename.length() - dot > 12) {
            return "";
        }
        return filename.substring(dot).toLowerCase();
    }
}
