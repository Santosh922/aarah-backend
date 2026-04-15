package com.aarah.backend.auth.service.impl;

import com.aarah.backend.auth.entity.OtpCode;
import com.aarah.backend.auth.enums.OtpPurpose;
import com.aarah.backend.auth.repository.OtpCodeRepository;
import com.aarah.backend.exception.BadRequestException;
import com.aarah.backend.auth.service.OtpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@Service
public class Msg91OtpService implements OtpService {

    @Value("${msg.api.key}")
    private String authKey;

    @Value("${msg.sender}")
    private String sender; // MUST be 91XXXXXXXXXX

    @Value("${msg.template.name}")
    private String templateName;

    @Value("${msg.template.namespace}")
    private String namespace;

    private static final String URL =
            "https://api.msg91.com/api/v5/whatsapp/whatsapp-outbound-message/bulk/";

    private static final int OTP_TTL_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final int ATTEMPT_WINDOW_MINUTES = 15;

    private final RestTemplate restTemplate = new RestTemplate();
    private final OtpCodeRepository otpCodeRepository;

    public Msg91OtpService(OtpCodeRepository otpCodeRepository) {
        this.otpCodeRepository = otpCodeRepository;
    }

    @Override
    @Transactional
    public void sendOtp(String phoneNumber, OtpPurpose purpose) {
        String normalizedPhone = normalizePhoneNumber(phoneNumber);

        String otp = generateOtp();
        OtpCode existing = otpCodeRepository.findByPhoneNumberAndPurpose(normalizedPhone, purpose);
        Instant now = Instant.now();
        int carriedAttempts = 0;
        Instant windowStartedAt = now;
        if (existing != null && existing.getAttemptWindowStartedAt() != null &&
                now.isBefore(existing.getAttemptWindowStartedAt().plus(ATTEMPT_WINDOW_MINUTES, ChronoUnit.MINUTES))) {
            carriedAttempts = existing.getAttemptCount() == null ? 0 : existing.getAttemptCount();
            windowStartedAt = existing.getAttemptWindowStartedAt();
            if (carriedAttempts >= MAX_ATTEMPTS) {
                throw new BadRequestException("Too many OTP attempts. Try again later.");
            }
        }

        // Invalidate all previous OTP entries for this phone+purpose.
        otpCodeRepository.deleteByPhoneNumberAndPurpose(normalizedPhone, purpose);
        OtpCode row = new OtpCode(
                normalizedPhone,
                otp,
                now.plus(OTP_TTL_MINUTES, ChronoUnit.MINUTES),
                purpose
        );
        row.setAttemptCount(carriedAttempts);
        row.setAttemptWindowStartedAt(windowStartedAt);
        row.setCreatedAt(now);
        otpCodeRepository.save(row);

        HttpHeaders headers = new HttpHeaders();
        headers.set("authkey", authKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "integrated_number", sender,
                "content_type", "template",
                "payload", Map.of(
                        "messaging_product", "whatsapp",
                        "type", "template",
                        "template", Map.of(
                                "name", templateName,
                                "namespace", namespace,
                                "language", Map.of(
                                        "code", "en",
                                        "policy", "deterministic"
                                ),
                                "to_and_components", new Object[]{
                                        Map.of(
                                                "to", new String[]{formatPhoneNumber(normalizedPhone)},
                                                "components", Map.of(
                                                        "body_1", Map.of(
                                                                "type", "text",
                                                                "value", otp
                                                        ),
                                                        "button_1", Map.of(
                                                                "subtype", "url",
                                                                "type", "text",
                                                                "value", otp   // ⚠️ THIS IS CRITICAL
                                                        )
                                                )
                                        )
                                }
                        )
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(URL, request, String.class);

        log.info("event=otp_send phone_last4={} purpose={} result=success reason=provider_status_{}",
                last4(normalizedPhone), purpose, response.getStatusCode().value());

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to send OTP via MSG91");
        }
    }

    @Override
    @Transactional
    public boolean verifyOtp(String phoneNumber, String otp, OtpPurpose purpose) {
        String normalizedPhone = normalizePhoneNumber(phoneNumber);
        OtpCode row = otpCodeRepository.findByPhoneNumberAndPurpose(normalizedPhone, purpose);

        if (row == null) return false;

        Instant now = Instant.now();
        Instant windowStart = row.getAttemptWindowStartedAt() == null ? now : row.getAttemptWindowStartedAt();
        if (now.isAfter(windowStart.plus(ATTEMPT_WINDOW_MINUTES, ChronoUnit.MINUTES))) {
            row.setAttemptCount(0);
            row.setAttemptWindowStartedAt(now);
            otpCodeRepository.save(row);
        }

        if (row.getAttemptCount() != null && row.getAttemptCount() >= MAX_ATTEMPTS) {
            log.info("event=otp_verify phone_last4={} purpose={} result=fail reason=attempt_limit",
                    last4(normalizedPhone), purpose);
            return false;
        }

        if (now.isAfter(row.getExpiresAt())) {
            log.info("event=otp_verify phone_last4={} purpose={} result=fail reason=expired",
                    last4(normalizedPhone), purpose);
            return false;
        }

        if (!row.getCode().equals(otp)) {
            log.info("event=otp_verify phone_last4={} purpose={} result=fail reason=code_mismatch",
                    last4(normalizedPhone), purpose);

            int attempts = row.getAttemptCount() == null ? 0 : row.getAttemptCount();
            row.setAttemptCount(attempts + 1);
            otpCodeRepository.save(row);
            return false;
        }

        log.info("event=otp_verify phone_last4={} purpose={} result=success reason=code_match",
                last4(normalizedPhone), purpose);

        otpCodeRepository.deleteByPhoneNumberAndPurpose(normalizedPhone, purpose);
        return true;
    }

    private String generateOtp() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    private String formatPhoneNumber(String phoneNumber) {
        return phoneNumber.startsWith("91") ? phoneNumber : "91" + phoneNumber;
    }

    private String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        String normalized = phoneNumber.replaceAll("\\s+", "").replaceFirst("^\\+91", "");
        if (normalized.startsWith("91") && normalized.length() == 12) {
            normalized = normalized.substring(2);
        }
        if (normalized.length() != 10 || !normalized.matches("\\d+")) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        return normalized;
    }

    @Override
    @Transactional
    public void invalidateOtp(String phoneNumber, OtpPurpose purpose) {
        String normalizedPhone = normalizePhoneNumber(phoneNumber);
        otpCodeRepository.deleteByPhoneNumberAndPurpose(normalizedPhone, purpose);
    }

    private String last4(String phoneNumber) {
        return phoneNumber.length() <= 4 ? phoneNumber : phoneNumber.substring(phoneNumber.length() - 4);
    }

    @Scheduled(fixedDelayString = "${auth.otp.cleanup.interval.ms:600000}")
    @Transactional
    public void cleanupExpiredOtps() {
        int deleted = otpCodeRepository.deleteByExpiresAtBefore(Instant.now());
        if (deleted > 0) {
            log.info("event=otp_cleanup result=success reason=expired_rows_deleted count={}", deleted);
        }
    }
}