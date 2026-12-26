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
    
    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty("mentorPhotoName")
    private String mentorPhotoName;

    // Student info
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentClass;
    private String studentGoal;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty("studentCollege")
    private String studentCollege;

    private Integer studentRating;

    @Column(columnDefinition = "TEXT")
    private String studentComment;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty("studentPhotoName")
    private String studentPhotoName;

    // Session details
    private String scheduledDate;   // ISO date string e.g. "2024-07-15"
    private String scheduledTime;   // e.g. "10:00"
    private Integer duration;       // minutes

    // Status: PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED
    private String status = "PENDING";

    private String meetLink;
    
    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @com.fasterxml.jackson.annotation.JsonManagedReference
    private SessionNote sessionNote;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
