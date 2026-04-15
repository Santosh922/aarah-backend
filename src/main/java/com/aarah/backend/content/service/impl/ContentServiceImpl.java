package com.aarah.backend.content.service.impl;

import com.aarah.backend.content.dto.*;
import com.aarah.backend.content.entity.Banner;
import com.aarah.backend.content.entity.InstagramPost;
import com.aarah.backend.content.entity.SiteSetting;
import com.aarah.backend.content.repository.BannerRepository;
import com.aarah.backend.content.repository.InstagramPostRepository;
import com.aarah.backend.content.repository.SiteSettingRepository;
import com.aarah.backend.content.service.ContentService;
import com.aarah.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CMS-style content backed by PostgreSQL.
 */
@Service
public class ContentServiceImpl implements ContentService {

    private final BannerRepository bannerRepository;
    private final InstagramPostRepository instagramPostRepository;
    private final SiteSettingRepository siteSettingRepository;

    public ContentServiceImpl(BannerRepository bannerRepository,
                              InstagramPostRepository instagramPostRepository,
                              SiteSettingRepository siteSettingRepository) {
        this.bannerRepository = bannerRepository;
        this.instagramPostRepository = instagramPostRepository;
        this.siteSettingRepository = siteSettingRepository;
    }

    @Override
    public List<BannerResponse> listBannersAdmin() {
        return bannerRepository.findAll().stream().map(this::toBanner).toList();
    }

    @Override
    @Transactional
    public BannerResponse createBanner(BannerRequest request) {
        Banner b = new Banner();
        b.setImageUrl(request.getImageUrl());
        b.setLinkUrl(request.getLinkUrl());
        b.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        b.setActive(true);
        return toBanner(bannerRepository.save(b));
    }

    @Override
    @Transactional
    public BannerResponse patchBanner(BannerPatchRequest request) {
        Banner b = bannerRepository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Banner not found"));
        if (request.getImageUrl() != null) {
            b.setImageUrl(request.getImageUrl());
        }
        if (request.getLinkUrl() != null) {
            b.setLinkUrl(request.getLinkUrl());
        }
        if (request.getSortOrder() != null) {
            b.setSortOrder(request.getSortOrder());
        }
        if (request.getActive() != null) {
            b.setActive(request.getActive());
        }
        return toBanner(bannerRepository.save(b));
    }

    @Override
    @Transactional
    public void deleteBanner(Long id) {
        Banner b = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banner not found"));
        b.setActive(false);
        bannerRepository.save(b);
    }

    @Override
    public List<BannerResponse> listBannersStorefront() {
        return bannerRepository.findByActiveIsTrueOrderBySortOrderAsc().stream()
                .map(this::toBanner)
                .toList();
    }

    @Override
    public List<InstagramResponse> listInstagramAdmin() {
        return instagramPostRepository.findAll().stream().map(this::toIg).toList();
    }

    @Override
    @Transactional
    public InstagramResponse createInstagram(InstagramRequest request) {
        InstagramPost p = new InstagramPost();
        p.setImageUrl(request.getImageUrl());
        p.setPermalink(request.getPermalink());
        p.setCaption(request.getCaption());
        p.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        p.setActive(true);
        return toIg(instagramPostRepository.save(p));
    }

    @Override
    @Transactional
    public InstagramResponse patchInstagram(InstagramPatchRequest request) {
        InstagramPost p = instagramPostRepository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Instagram post not found"));
        if (request.getImageUrl() != null) {
            p.setImageUrl(request.getImageUrl());
        }
        if (request.getPermalink() != null) {
            p.setPermalink(request.getPermalink());
        }
        if (request.getCaption() != null) {
            p.setCaption(request.getCaption());
        }
        if (request.getSortOrder() != null) {
            p.setSortOrder(request.getSortOrder());
        }
        if (request.getActive() != null) {
            p.setActive(request.getActive());
        }
        return toIg(instagramPostRepository.save(p));
    }

    @Override
    @Transactional
    public void deleteInstagram(Long id) {
        InstagramPost p = instagramPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instagram post not found"));
        p.setActive(false);
        instagramPostRepository.save(p);
    }

    @Override
    public List<InstagramResponse> listInstagramStorefront() {
        return instagramPostRepository.findByActiveIsTrueOrderBySortOrderAsc().stream()
                .map(this::toIg)
                .toList();
    }

    @Override
    public SiteSettingsMapResponse getSettingsStorefront() {
        return new SiteSettingsMapResponse(loadAllSettingsMap());
    }

    @Override
    public SiteSettingsMapResponse getSettingsAdmin() {
        return new SiteSettingsMapResponse(loadAllSettingsMap());
    }

    @Override
    @Transactional
    public void patchSettings(Map<String, String> partial) {
        for (Map.Entry<String, String> e : partial.entrySet()) {
            SiteSetting s = siteSettingRepository.findBySettingKey(e.getKey())
                    .orElseGet(SiteSetting::new);
            if (s.getId() == null) {
                s.setSettingKey(e.getKey());
            }
            s.setSettingValue(e.getValue());
            siteSettingRepository.save(s);
        }
    }

    private Map<String, String> loadAllSettingsMap() {
        return siteSettingRepository.findAll().stream()
                .collect(Collectors.toMap(SiteSetting::getSettingKey, SiteSetting::getSettingValue,
                        (a, b) -> b, HashMap::new));
    }

    private BannerResponse toBanner(Banner b) {
        return new BannerResponse(b.getId(), b.getImageUrl(), b.getLinkUrl(), b.getSortOrder(), b.isActive());
    }

    private InstagramResponse toIg(InstagramPost p) {
        return new InstagramResponse(p.getId(), p.getImageUrl(), p.getPermalink(), p.getCaption(),
                p.getSortOrder(), p.isActive());
    }
}
