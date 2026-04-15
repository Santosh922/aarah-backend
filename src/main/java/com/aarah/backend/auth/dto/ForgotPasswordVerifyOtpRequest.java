package com.aarah.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * ForgotPasswordVerifyOtpRequest
 *
 * <p>
 * DTO used to verify OTP during forgot password flow.
 */
public class ForgotPasswordVerifyOtpRequest {

    /**
     * Email or phone number
     */
    @NotBlank(message = "Identifier is required")
    private String identifier;

    /**
     * OTP entered by user
     */
    @NotBlank(message = "OTP is required")
    private String otp;

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}