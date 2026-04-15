package com.aarah.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * ForgotPasswordRequest
 *
 * <p>
 * DTO used to initiate forgot password flow.
 * User provides email or phone number.
 */
public class ForgotPasswordRequest {

    /**
     * Email or phone number of the user.
     */
    @NotBlank(message = "Identifier is required")
    private String identifier;

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}