package com.aarah.backend.admin.controller;

import com.aarah.backend.upload.dto.UploadUrlResponse;
import com.aarah.backend.upload.service.ObjectStorageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Multipart upload (mock object storage).
 */
@RestController
@RequestMapping("/api/admin/upload")
public class AdminUploadController {

    private final ObjectStorageService objectStorageService;

    public AdminUploadController(ObjectStorageService objectStorageService) {
        this.objectStorageService = objectStorageService;
    }

    @PostMapping
    public UploadUrlResponse upload(@RequestParam("file") MultipartFile file) {
        return new UploadUrlResponse(objectStorageService.storeAndPublicUrl(file));
    }
}
