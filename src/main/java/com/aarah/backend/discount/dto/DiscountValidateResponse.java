package com.aarah.backend.discount.dto;

import java.math.BigDecimal;

/**
 * Result of coupon validation.
 */
public class DiscountValidateResponse {

    private boolean valid;
    private String message;
    private BigDecimal discountAmount;

    public DiscountValidateResponse(boolean valid, String message, BigDecimal discountAmount) {
        this.valid = valid;
        this.message = message;
        this.discountAmount = discountAmount;
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
}
