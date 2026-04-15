package com.aarah.backend.admin.controller;

import com.aarah.backend.content.dto.SiteSettingsMapResponse;
import com.aarah.backend.content.service.ContentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Site-wide key-value settings (admin).
 */
@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingsController {

    private final ContentService contentService;

    public AdminSettingsController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public SiteSettingsMapResponse get() {
        return contentService.getSettingsAdmin();
    }

    @PatchMapping
    public void patch(@RequestBody Map<String, String> body) {
        contentService.patchSettings(body);
    }
}
