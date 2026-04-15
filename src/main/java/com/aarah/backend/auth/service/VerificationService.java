package com.aarah.backend.auth.service;

/**
 * VerificationService
 *
 * <p>
 * Manages temporary verification state of phone numbers
 * after successful OTP verification.
 */
public interface VerificationService {

    /**
     * Marks a phone number as verified.
     *
     * @param phoneNumber user's mobile number
     */
    void markVerified(String phoneNumber);

    /**
     * Checks if a phone number is verified.
     *
     * @param phoneNumber user's mobile number
     * @return true if verified and not expired
     */
    boolean isVerified(String phoneNumber);

    /**
     * Removes verification after use (optional cleanup).
     *
     * @param phoneNumber user's mobile number
     */
    void clearVerification(String phoneNumber);
}