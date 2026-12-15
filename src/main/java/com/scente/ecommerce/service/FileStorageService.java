package com.scente.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final String UPLOAD_DIR =
        "src/main/resources/static/image/";

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;

        try {
            String original = file.getOriginalFilename();
            String safe     = (original != null)
                ? original.replaceAll("[^a-zA-Z0-9.\\-_]", "_")
                : "upload";
            String filename = UUID.randomUUID() + "_" + safe;

            Path uploadPath = Paths.get(UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(),
                       uploadPath.resolve(filename),
                       StandardCopyOption.REPLACE_EXISTING);

            return "/image/" + filename;
        } catch (IOException e) {
            throw new RuntimeException(
                "Failed to store image: " + e.getMessage(), e);
        }
    }

    public void delete(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;
        try {
            String filename = imageUrl.replaceFirst("^/image/", "");
            Files.deleteIfExists(Paths.get(UPLOAD_DIR, filename));
        } catch (IOException e) {
            System.err.println("Warning: could not delete image: "
                + e.getMessage());
        }
    }
}