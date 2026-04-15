package com.aarah.backend.discount.dto;

import com.aarah.backend.discount.enums.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Discount exposed to API clients.
 */
public class DiscountResponse {

    private Long id;
    private String code;
    private DiscountType type;
    private BigDecimal value;
    private BigDecimal minCartValue;
    private LocalDateTime expiresAt;
    private boolean active;

    public DiscountResponse(Long id, String code, DiscountType type, BigDecimal value,
                            BigDecimal minCartValue, LocalDateTime expiresAt, boolean active) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.value = value;
        this.minCartValue = minCartValue;
        this.expiresAt = expiresAt;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public DiscountType getType() {
        return type;
    }

    public BigDecimal getValue() {
        return value;
    }

    public BigDecimal getMinCartValue() {
        return minCartValue;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isActive() {
        return active;
    }
}
