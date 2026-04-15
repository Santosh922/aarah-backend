package com.aarah.backend.content.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Create banner.
 */
public class BannerRequest {

    @NotBlank
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
