package com.aarah.backend.auth.controller;

import com.aarah.backend.auth.dto.LoginRequest;
import com.aarah.backend.auth.dto.LoginResponse;
import com.aarah.backend.auth.dto.*;
import com.aarah.backend.auth.service.impl.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication entrypoints under {@code /api/auth}.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;

    /**
     * @param authService auth business logic
     */
    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Admin email/password login → JWT.
     *
     * @param request credentials
     * @return token wrapper
     */
    @PostMapping("/admin/login")
    public LoginResponse adminLogin(@Valid @RequestBody LoginRequest request) {
        return authService.adminLogin(request);
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
    }

    @PostMapping("/register/resend-otp")
    public void resendRegisterOtp(@Valid @RequestBody SendOtpRequest request) {
        authService.resendRegistrationOtp(request);
    }

    @PostMapping("/register/verify-otp")
    public LoginResponse verifyRegisterOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return authService.verifyRegistrationOtp(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/whatsapp/send-otp")
    public void sendWhatsappOtp(@Valid @RequestBody SendOtpRequest request) {
        authService.sendLoginOtp(request);
    }

    /**
     * Verifies OTP and returns a JWT (creates a minimal user on first login).
     *
     * @param request phone + otp
     * @return token wrapper
     */
    @PostMapping("/whatsapp/verify-otp")
    public LoginResponse verifyWhatsapp(@Valid @RequestBody WhatsappLoginRequest request) {
        return authService.whatsappLogin(request);
    }

    @PostMapping("/password/forgot/send-otp")
    public void sendForgotOtp(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.sendForgotPasswordOtp(request);
    }

    @PostMapping("/password/forgot/verify-otp")
    public void verifyForgotOtp(@Valid @RequestBody ForgotPasswordVerifyOtpRequest request) {
        authService.verifyForgotPasswordOtp(request);
    }

    @PostMapping("/password/forgot/reset")
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
    }

    @PostMapping("/password/change")
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication) {
        authService.changePassword(request, authentication.getName());
    }

    @PostMapping("/admin/password/forgot/send-otp")
    public void sendAdminForgotOtp(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.sendAdminForgotPasswordOtp(request);
    }

    @PostMapping("/admin/password/forgot/verify-otp")
    public void verifyAdminForgotOtp(@Valid @RequestBody ForgotPasswordVerifyOtpRequest request) {
        authService.verifyAdminForgotPasswordOtp(request);
    }

    @PostMapping("/admin/password/forgot/reset")
    public void resetAdminPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetAdminPassword(request);
    }

    @PostMapping("/admin/password/change")
    public void changeAdminPassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication) {
        authService.changeAdminPassword(request, authentication.getName());
    }
}
