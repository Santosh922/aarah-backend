package com.aarah.backend.favorite.dto;

/**
 * Item returned in storefront wishlist.
 */
public class WishlistItemResponse {

    private Long favoriteId;
    private Long productId;
    private String productName;
    private String productSlug;

    public WishlistItemResponse(Long favoriteId, Long productId, String productName, String productSlug) {
        this.favoriteId = favoriteId;
        this.productId = productId;
        this.productName = productName;
        this.productSlug = productSlug;
    }

    public Long getFavoriteId() {
        return favoriteId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductSlug() {
        return productSlug;
    }
}
