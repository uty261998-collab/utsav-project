package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_records")
@Data
public class OtpRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String mobileNumber;

    @Column(nullable = false)
    private String otpCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private int attemptCount = 0;

    @Column(nullable = false)
    private boolean verified = false;

    // ACTIVE, EXPIRED, MAX_ATTEMPTS, VERIFIED
    @Column(nullable = false)
    private String status = "ACTIVE";
}
