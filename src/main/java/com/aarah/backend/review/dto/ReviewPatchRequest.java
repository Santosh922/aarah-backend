package com.aarah.backend.review.dto;

import com.aarah.backend.review.enums.ReviewStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Admin moderation update.
 */
public class ReviewPatchRequest {

    @NotNull
    private ReviewStatus status;

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus status) {
        this.status = status;
    }
}
