package com.aarah.backend.review.service.impl;

import com.aarah.backend.exception.BadRequestException;
import com.aarah.backend.exception.ResourceNotFoundException;
import com.aarah.backend.order.repository.OrderItemRepository;
import com.aarah.backend.product.entity.Product;
import com.aarah.backend.product.repository.ProductRepository;
import com.aarah.backend.review.dto.ReviewCreateRequest;
import com.aarah.backend.review.dto.ReviewPatchRequest;
import com.aarah.backend.review.dto.ReviewResponse;
import com.aarah.backend.review.entity.Review;
import com.aarah.backend.review.enums.ReviewStatus;
import com.aarah.backend.review.repository.ReviewRepository;
import com.aarah.backend.review.service.ReviewService;
import com.aarah.backend.user.entity.User;
import com.aarah.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Enforces purchase-before-review.
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             UserRepository userRepository,
                             ProductRepository productRepository,
                             OrderItemRepository orderItemRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public List<ReviewResponse> listAllForAdmin() {
        return reviewRepository.findAllSortedByNewest().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReviewResponse patch(Long id, ReviewPatchRequest request) {
        Review r = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        r.setStatus(request.getStatus());
        return toResponse(reviewRepository.save(r));
    }

    @Override
    @Transactional
    public ReviewResponse create(Long userId, ReviewCreateRequest request) {
        if (reviewRepository.existsByUser_IdAndProduct_Id(userId, request.getProductId())) {
            throw new BadRequestException("Review already exists for this product");
        }
        if (!orderItemRepository.userHasPurchasedProduct(userId, request.getProductId())) {
            throw new BadRequestException("You can only review purchased products");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Review r = new Review();
        r.setUser(user);
        r.setProduct(product);
        r.setRating(request.getRating());
        r.setComment(request.getComment());
        r.setStatus(ReviewStatus.PENDING);
        return toResponse(reviewRepository.save(r));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ReviewResponse> listApprovedByProductId(Long productId) {
        return reviewRepository.findApprovedByProductId(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getUser().getId(),
                r.getProduct().getId(),
                r.getRating(),
                r.getComment(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
