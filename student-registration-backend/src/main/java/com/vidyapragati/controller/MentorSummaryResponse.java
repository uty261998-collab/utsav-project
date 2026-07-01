package com.vidyapragati.controller;

import com.vidyapragati.entity.Mentor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MentorSummaryResponse {
    private Long id;
    private String fullName;
    private String expertise;
    private String bio;
    private String location;
    private String email;
    private String phone;
    private String availability;
    private String videoUrl;
    private String photoName;
    private LocalDateTime createdAt;
    private double avgRating;
    private int totalReviews;

    public MentorSummaryResponse(Mentor mentor) {
        this.id = mentor.getId();
        this.fullName = mentor.getFullName();
        this.expertise = mentor.getExpertise();
        this.bio = mentor.getBio();
        this.location = mentor.getLocation();
        this.email = mentor.getEmail();
        this.phone = mentor.getPhone();
        this.availability = mentor.getAvailability();
        this.videoUrl = mentor.getVideoUrl();
        this.photoName = mentor.getPhotoName();
        this.createdAt = mentor.getCreatedAt();
        this.avgRating = mentor.getAvgRating();
        this.totalReviews = mentor.getTotalReviews();
    }
}
