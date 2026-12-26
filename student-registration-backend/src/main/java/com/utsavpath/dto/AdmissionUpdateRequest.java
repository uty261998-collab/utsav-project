package com.utsavpath.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AdmissionUpdateRequest {

    @NotBlank(message = "Institution name is required")
    private String institutionName;

    @NotBlank(message = "Category is required")
    private String category;

    /** "Open", "Closing Soon", "Upcoming", "Closed", or "auto" */
    private String statusOverride = "auto";

    private LocalDate regStartDate;
    private LocalDate regEndDate;

    @NotBlank(message = "Official link is required")
    private String officialLink;

    private String state;
    private String classLevel;

    private String eligibilitySummary;
    private String readingGuide;
    private String videoGuideUrl;

    /** Admin name / label who is making this change */
    private String lastUpdatedBy;
}
