package com.aarah.backend.auth.repository;

import com.aarah.backend.auth.entity.OtpCode;
import com.aarah.backend.auth.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

/**
 * Persistence for {@link OtpCode}.
 */
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    /**
     * Deletes any previous OTP rows for the phone so only the latest applies.
     *
     * @param phoneNumber phone key
     */
    @Modifying
    @Query("delete from OtpCode o where o.phoneNumber = :phone and o.purpose = :purpose")
    void deleteByPhoneNumberAndPurpose(@Param("phone") String phoneNumber, @Param("purpose") OtpPurpose purpose);

    /**
     * Finds the newest OTP for a phone.
     *
     * @param phoneNumber phone key
     * @return latest row if any
     */
    OtpCode findTopByPhoneNumberAndPurposeOrderByCreatedAtDesc(String phoneNumber, OtpPurpose purpose);

    OtpCode findByPhoneNumberAndPurpose(String phoneNumber, OtpPurpose purpose);

    @Modifying
    @Query("delete from OtpCode o where o.expiresAt < :now")
    int deleteByExpiresAtBefore(@Param("now") Instant now);
}
