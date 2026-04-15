package com.aarah.backend.upload.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Placeholder Linode S3-compatible upload; returns a public URL without persisting bytes.
 */
@Service
public class ObjectStorageService {

    /**
     * Pretends to upload and returns a stable mock object URL.
     *
     * @param file uploaded multipart file
     * @return HTTPS URL clients may store on entities
     */
    public String storeAndPublicUrl(MultipartFile file) {
        String safe = file.getOriginalFilename() != null ? file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_") : "file";
        return "https://us-east-1.linodeobjects.com/aarah-mock/" + UUID.randomUUID() + "_" + safe;
    }
}
