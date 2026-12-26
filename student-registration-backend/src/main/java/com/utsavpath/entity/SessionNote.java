package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "session_notes")
@Data
public class SessionNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "booking_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonBackReference
    private Booking booking;

    @Column(columnDefinition = "TEXT")
    private String discussionPoints;

    @Column(columnDefinition = "TEXT")
    private String nextSteps;

    private boolean nextStepsResolved = false;

    private String outcomeTag;

    private LocalDate followUpDate;

    // Mentor feedback and percentage ratings
    private Integer confidenceRating; // 0 to 100%
    private Integer goalClarity;       // 0 to 100%
    private Integer trackProgress;     // 0 to 100%

    @Column(columnDefinition = "TEXT")
    private String mentorFeedback;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
