package com.aarah.backend.auth.entity;

import com.aarah.backend.auth.enums.OtpPurpose;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * Persisted OTP for WhatsApp login, with expiry.
 */
@Entity
@Table(name = "otp_codes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_otp_phone_purpose", columnNames = {"phone_number", "purpose"})
}, indexes = {
        @Index(name = "idx_otp_phone", columnList = "phone_number"),
        @Index(name = "idx_otp_phone_purpose", columnList = "phone_number,purpose")
})
public class OtpCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @Column(name = "attempt_window_started_at", nullable = false)
    private Instant attemptWindowStartedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 16)
    private OtpPurpose purpose;

    public OtpCode() {
    }

    /**
     * Creates a new OTP row.
     *
     * @param phoneNumber normalized phone
     * @param code        otp digits
     * @param expiresAt   expiry instant
     */
    public OtpCode(String phoneNumber, String code, Instant expiresAt, OtpPurpose purpose) {
        this.phoneNumber = phoneNumber;
        this.code = code;
        this.expiresAt = expiresAt;
        this.purpose = purpose;
        this.createdAt = Instant.now();
        this.attemptWindowStartedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public Instant getAttemptWindowStartedAt() {
        return attemptWindowStartedAt;
    }

    public void setAttemptWindowStartedAt(Instant attemptWindowStartedAt) {
        this.attemptWindowStartedAt = attemptWindowStartedAt;
    }

    public OtpPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(OtpPurpose purpose) {
        this.purpose = purpose;
    }
}
