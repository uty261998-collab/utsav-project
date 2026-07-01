package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mentor info
    private Long mentorId;
    private String mentorName;
    private String mentorEmail;
    private String mentorPhone;

    // Student info
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentClass;
    private String studentGoal;

    // Session details
    private String scheduledDate;   // ISO date string e.g. "2024-07-15"
    private String scheduledTime;   // e.g. "10:00"
    private Integer duration;       // minutes

    // Status: pending, confirmed, cancelled
    private String status = "pending";

    private String meetLink;
    
    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
