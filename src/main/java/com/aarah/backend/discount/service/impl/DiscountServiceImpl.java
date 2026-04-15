package com.aarah.backend.discount.service.impl;

import com.aarah.backend.discount.dto.*;
import com.aarah.backend.discount.entity.Discount;
import com.aarah.backend.discount.enums.DiscountType;
import com.aarah.backend.discount.repository.DiscountRepository;
import com.aarah.backend.discount.service.DiscountService;
import com.aarah.backend.exception.BadRequestException;
import com.aarah.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Coupon rules: expiry, minimum cart, flat vs percentage.
 */
@Service
public class DiscountServiceImpl implements DiscountService {

    private final DiscountRepository discountRepository;

    public DiscountServiceImpl(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    @Override
    public List<DiscountResponse> listAll() {
        return discountRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DiscountResponse create(DiscountRequest request) {
        if (discountRepository.existsByCodeIgnoreCase(request.getCode().trim())) {
            throw new BadRequestException("Code already exists");
        }
        Discount d = new Discount();
        d.setCode(request.getCode().trim().toUpperCase());
        d.setType(request.getType());
        d.setValue(request.getValue());
        d.setMinCartValue(request.getMinCartValue());
        d.setExpiresAt(request.getExpiresAt());
        d.setActive(true);
        validateValue(d);
        return toResponse(discountRepository.save(d));
    }

    @Override
    @Transactional
    public DiscountResponse patch(DiscountPatchRequest request) {
        Discount d = discountRepository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Discount not found"));
        if (request.getCode() != null) {
            d.setCode(request.getCode().trim().toUpperCase());
        }
        if (request.getType() != null) {
            d.setType(request.getType());
        }
        if (request.getValue() != null) {
            d.setValue(request.getValue());
        }
        if (request.getMinCartValue() != null) {
            d.setMinCartValue(request.getMinCartValue());
        }
        if (request.getExpiresAt() != null) {
            d.setExpiresAt(request.getExpiresAt());
        }
        if (request.getActive() != null) {
            d.setActive(request.getActive());
        }
        validateValue(d);
        return toResponse(discountRepository.save(d));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Discount d = discountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discount not found"));
        d.setActive(false);
        discountRepository.save(d);
    }

    @Override
    public List<DiscountResponse> listActiveStorefront() {
        return discountRepository.findByActiveIsTrue().stream()
                .filter(d -> d.getExpiresAt() == null || d.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DiscountValidateResponse validate(DiscountValidateRequest request) {
        var opt = discountRepository.findByCodeIgnoreCaseAndActiveIsTrue(request.getCode().trim());
        if (opt.isEmpty()) {
            return new DiscountValidateResponse(false, "Invalid coupon", BigDecimal.ZERO);
        }
        Discount d = opt.get();
        if (d.getExpiresAt() != null && d.getExpiresAt().isBefore(LocalDateTime.now())) {
            return new DiscountValidateResponse(false, "Coupon expired", BigDecimal.ZERO);
        }
        if (d.getMinCartValue() != null && request.getCartSubtotal().compareTo(d.getMinCartValue()) < 0) {
            return new DiscountValidateResponse(false, "Minimum cart value not met", BigDecimal.ZERO);
        }

        BigDecimal amount = computeDiscount(d, request.getCartSubtotal());
        return new DiscountValidateResponse(true, "OK", amount);
    }

    private void validateValue(Discount d) {
        if (d.getType() == DiscountType.PERCENTAGE
                && (d.getValue().compareTo(BigDecimal.ZERO) < 0 || d.getValue().compareTo(new BigDecimal("100")) > 0)) {
            throw new BadRequestException("Percentage must be between 0 and 100");
        }
        if (d.getType() == DiscountType.FLAT && d.getValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Flat amount must be non-negative");
        }
    }

    private BigDecimal computeDiscount(Discount d, BigDecimal subtotal) {
        if (d.getType() == DiscountType.FLAT) {
            return d.getValue().min(subtotal).setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal.multiply(d.getValue())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    private DiscountResponse toResponse(Discount d) {
        return new DiscountResponse(
                d.getId(),
                d.getCode(),
                d.getType(),
                d.getValue(),
                d.getMinCartValue(),
                d.getExpiresAt(),
                d.isActive()
        );
    }
}
