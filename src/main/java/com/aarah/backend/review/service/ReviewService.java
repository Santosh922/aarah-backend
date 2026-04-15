package com.aarah.backend.review.service;

import com.aarah.backend.review.dto.ReviewCreateRequest;
import com.aarah.backend.review.dto.ReviewPatchRequest;
import com.aarah.backend.review.dto.ReviewResponse;

import java.util.List;

/**
 * Review submission and moderation.
 */
public interface ReviewService {

    List<ReviewResponse> listAllForAdmin();

    ReviewResponse patch(Long id, ReviewPatchRequest request);

    ReviewResponse create(Long userId, ReviewCreateRequest request);

    /**
     * Lists approved reviews for a product.
     *
     * @param productId product id
     * @return review list
     */
    List<ReviewResponse> listApprovedByProductId(Long productId);
}
