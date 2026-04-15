package com.aarah.backend.discount.repository;

import com.aarah.backend.discount.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Discount persistence.
 */
public interface DiscountRepository extends JpaRepository<Discount, Long> {

    Optional<Discount> findByCodeIgnoreCaseAndActiveIsTrue(String code);

    List<Discount> findByActiveIsTrue();

    boolean existsByCodeIgnoreCase(String code);
}
