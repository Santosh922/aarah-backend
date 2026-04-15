package com.aarah.backend.auth.service;

import com.aarah.backend.auth.enums.OtpPurpose;

/**
 * OtpService
 *
 * <p>
 * Defines operations for sending and verifying OTP.
 * This abstraction allows switching between different
 * providers (MSG91, Twilio, etc.) without changing business logic.
 */
public interface OtpService {

    /**
     * Sends OTP to the given mobile number.
     *
     * @param phoneNumber user's mobile number (10-digit format)
     */
    void sendOtp(String phoneNumber, OtpPurpose purpose);

    /**
     * Verifies the OTP entered by the user.
     *
     * @param phoneNumber user's mobile number
     * @param otp         OTP entered by user
     * @return true if OTP is valid, false otherwise
     */
    boolean verifyOtp(String phoneNumber, String otp, OtpPurpose purpose);

    /**
     * Invalidates OTP state for a phone+purpose pair.
     */
    void invalidateOtp(String phoneNumber, OtpPurpose purpose);
}