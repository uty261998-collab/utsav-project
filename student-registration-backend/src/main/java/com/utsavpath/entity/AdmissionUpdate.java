package com.utsavpath.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "admission_updates")
@Data
public class AdmissionUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** e.g. "Lucknow University â€” UG Admissions 2026â€“27" */
    @NotBlank
    private String institutionName;

    /**
     * Category: "University Admission", "Scholarship", "Government Exam",
     *           "Entrance Test", "Fellowship"
     */
    @NotBlank
    private String category;

    /**
     * Admin-controlled status override.
     * Values: "Open", "Closing Soon", "Upcoming", "Closed", "auto"
     * When "auto" (default), status is computed from regStartDate/regEndDate.
     */
    private String statusOverride = "auto";

    /** Registration window start */
    private LocalDate regStartDate;

    /** Registration window end */
    private LocalDate regEndDate;

    /** Official institution / apply page URL */
    @NotBlank
    private String officialLink;

    /** State where the institution is situated */
    private String state;

    /** Target class level (e.g. Class 10, Class 12, UG, PG) */
    private String classLevel;

    /** Short eligibility summary shown on the listing card */
    @Column(columnDefinition = "TEXT")
    private String eligibilitySummary;

    /** Step-by-step guide stored as plain text (newline-separated steps) */
    @Column(columnDefinition = "TEXT")
    private String readingGuide;

    /** YouTube URL or direct video URL for the guide video */
    private String videoGuideUrl;

    /** Free-text field: admin username / name who last edited */
    private String lastUpdatedBy;

    private LocalDateTime lastUpdatedAt = LocalDateTime.now();

    private LocalDateTime createdAt = LocalDateTime.now();
}
