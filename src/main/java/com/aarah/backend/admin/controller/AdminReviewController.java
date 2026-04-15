package com.aarah.backend.admin.controller;

import com.aarah.backend.review.dto.ReviewPatchRequest;
import com.aarah.backend.review.dto.ReviewResponse;
import com.aarah.backend.review.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Review moderation.
 */
@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> list() {
        return reviewService.listAllForAdmin();
    }

    @PatchMapping("/{id}")
    public ReviewResponse patch(@PathVariable Long id, @Valid @RequestBody ReviewPatchRequest request) {
        return reviewService.patch(id, request);
    }
}
