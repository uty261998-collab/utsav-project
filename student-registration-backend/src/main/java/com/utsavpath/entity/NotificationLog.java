package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_logs")
@Data
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookingId;

    private String recipientType; // "STUDENT" or "MENTOR"
    private String recipientIdentifier; // Email address or Phone number

    private String notificationType; // "EMAIL" or "WHATSAPP"
    private String eventType; // "BOOKING_CREATED", "BOOKING_APPROVED", "BOOKING_REJECTED", "BOOKING_CANCELLED"

    private String status; // "SENT", "FAILED"
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private LocalDateTime createdAt = LocalDateTime.now();
}
