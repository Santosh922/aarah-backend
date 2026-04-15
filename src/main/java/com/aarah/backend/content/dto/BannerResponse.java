package com.aarah.backend.content.dto;

/**
 * Banner payload.
 */
public class BannerResponse {

    private Long id;
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;
    private boolean active;

    public BannerResponse(Long id, String imageUrl, String linkUrl, Integer sortOrder, boolean active) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.linkUrl = linkUrl;
        this.sortOrder = sortOrder;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public boolean isActive() {
        return active;
    }
}
