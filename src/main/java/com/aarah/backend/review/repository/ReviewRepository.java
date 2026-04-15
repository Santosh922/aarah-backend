package com.aarah.backend.review.repository;

import com.aarah.backend.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Review persistence.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByUser_IdAndProduct_Id(Long userId, Long productId);

    @Query("select r from Review r order by r.createdAt desc")
    List<Review> findAllSortedByNewest();

    /**
     * Lists approved reviews for a product.
     *
     * @param productId product id
     * @return approved reviews newest first
     */
    @Query("""
            select r from Review r
            where r.product.id = :productId and r.status = com.aarah.backend.review.enums.ReviewStatus.APPROVED
            order by r.createdAt desc
            """)
    List<Review> findApprovedByProductId(@Param("productId") Long productId);
}
