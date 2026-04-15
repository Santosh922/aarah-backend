package com.aarah.backend.content.service;

import com.aarah.backend.content.dto.*;

import java.util.List;
import java.util.Map;

/**
 * Banners, Instagram feed, and site settings.
 */
public interface ContentService {

    List<BannerResponse> listBannersAdmin();

    BannerResponse createBanner(BannerRequest request);

    BannerResponse patchBanner(BannerPatchRequest request);

    void deleteBanner(Long id);

    List<BannerResponse> listBannersStorefront();

    List<InstagramResponse> listInstagramAdmin();

    InstagramResponse createInstagram(InstagramRequest request);

    InstagramResponse patchInstagram(InstagramPatchRequest request);

    void deleteInstagram(Long id);

    List<InstagramResponse> listInstagramStorefront();

    SiteSettingsMapResponse getSettingsStorefront();

    SiteSettingsMapResponse getSettingsAdmin();

    void patchSettings(Map<String, String> partial);
}
