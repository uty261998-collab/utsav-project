package com.utsavpath.service;

import com.utsavpath.entity.OtpRecord;
import com.utsavpath.repository.OtpRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private final OtpRecordRepository otpRepository;
    private final Msg91SmsService smsService;

    // Security constraints
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final int RESEND_COOLDOWN_SECONDS = 30;
    private static final int MAX_REQUESTS_PER_HOUR = 20;

    public OtpService(OtpRecordRepository otpRepository, Msg91SmsService smsService) {
        this.otpRepository = otpRepository;
        this.smsService = smsService;
    }

    @Transactional
    public OtpResponse requestOtp(String mobileNumber) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Rate limiting: max 5 per hour
        long requestsPastHour = otpRepository.countRecentRequests(mobileNumber, now.minusHours(1));
        if (requestsPastHour >= MAX_REQUESTS_PER_HOUR) {
            return new OtpResponse(false, "Maximum OTP requests reached. Please try again after an hour.");
        }

        // 2. Cooldown check: get last active OTP
        Optional<OtpRecord> lastOtpOpt = otpRepository.findFirstByMobileNumberAndStatusOrderByCreatedAtDesc(mobileNumber, "ACTIVE");
        if (lastOtpOpt.isPresent()) {
            OtpRecord lastOtp = lastOtpOpt.get();
            if (lastOtp.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(now)) {
                return new OtpResponse(false, "Please wait before requesting another OTP.");
            }
            // Invalidate the old OTP if we're generating a new one
            lastOtp.setStatus("EXPIRED");
            otpRepository.save(lastOtp);
        }

        // 3. Generate new 6-digit OTP
        String otpCode = String.format("%06d", new Random().nextInt(1000000));

        OtpRecord otpRecord = new OtpRecord();
        otpRecord.setMobileNumber(mobileNumber);
        otpRecord.setOtpCode(otpCode);
        otpRecord.setCreatedAt(now);
        otpRecord.setExpiresAt(now.plusMinutes(OTP_EXPIRY_MINUTES));
        otpRepository.save(otpRecord);

        // 4. Send via SMS API
        boolean sent = smsService.sendOtp(mobileNumber, otpCode);
        if (!sent) {
            return new OtpResponse(false, "Failed to send OTP via SMS provider. Please try again later.");
        }

        return new OtpResponse(true, "OTP sent successfully");
    }

    @Transactional
    public OtpResponse verifyOtp(String mobileNumber, String otpCode) {
        LocalDateTime now = LocalDateTime.now();

        Optional<OtpRecord> recordOpt = otpRepository.findFirstByMobileNumberAndStatusOrderByCreatedAtDesc(mobileNumber, "ACTIVE");

        if (recordOpt.isEmpty()) {
            return new OtpResponse(false, "No active OTP found. Please request a new one.");
        }

        OtpRecord record = recordOpt.get();

        // Check expiry
        if (record.getExpiresAt().isBefore(now)) {
            record.setStatus("EXPIRED");
            otpRepository.save(record);
            return new OtpResponse(false, "OTP has expired. Please request a new one.");
        }

        // Check attempts
        record.setAttemptCount(record.getAttemptCount() + 1);

        if (!record.getOtpCode().equals(otpCode)) {
            if (record.getAttemptCount() >= MAX_ATTEMPTS) {
                record.setStatus("MAX_ATTEMPTS");
                otpRepository.save(record);
                return new OtpResponse(false, "Too many incorrect attempts. Please request a new OTP.");
            }
            otpRepository.save(record);
            return new OtpResponse(false, "Incorrect OTP. " + (MAX_ATTEMPTS - record.getAttemptCount()) + " attempts remaining.");
        }

        // Success
        record.setStatus("VERIFIED");
        record.setVerified(true);
        otpRepository.save(record);
        
        return new OtpResponse(true, "OTP verified successfully");
    }

    // Inner record/DTO class for service responses
    public static class OtpResponse {
        public final boolean success;
        public final String message;

        public OtpResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
