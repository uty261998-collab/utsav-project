package com.utsavpath.repository;

import com.utsavpath.entity.OtpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpRecordRepository extends JpaRepository<OtpRecord, Long> {

    // Find the most recent active OTP for a mobile number
    Optional<OtpRecord> findFirstByMobileNumberAndStatusOrderByCreatedAtDesc(String mobileNumber, String status);

    // Count OTPs generated for a mobile number within a time window (for rate limiting)
    @Query("SELECT COUNT(o) FROM OtpRecord o WHERE o.mobileNumber = :mobileNumber AND o.createdAt >= :timeWindow")
    long countRecentRequests(@Param("mobileNumber") String mobileNumber, @Param("timeWindow") LocalDateTime timeWindow);

    // Delete expired OTP records (cleanup)
    void deleteByExpiresAtBefore(LocalDateTime time);
}
