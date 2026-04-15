package com.aarah.backend.review.dto;

import com.aarah.backend.review.enums.ReviewStatus;

import java.time.LocalDateTime;

/**
 * Review row for admin or user.
 */
public class ReviewResponse {

    private Long id;
    private Long userId;
    private Long productId;
    private int rating;
    private String comment;
    private ReviewStatus status;
    private LocalDateTime createdAt;

    public ReviewResponse(Long id, Long userId, Long productId, int rating, String comment,
                          ReviewStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getProductId() {
        return productId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
