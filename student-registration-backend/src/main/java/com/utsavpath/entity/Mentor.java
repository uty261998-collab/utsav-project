package com.utsavpath.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "mentors")
@Data
public class Mentor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @NotBlank
    private String expertise;

    @NotBlank
    private String phone;

    @NotBlank
    private String location;

    @Lob
    @NotBlank
    private String bio;

    private String videoUrl;
    private String photoName;
    private String videoFileName;

    private boolean emailVerified = false;
    private String status = "pending";
    private double avgRating = 0.0;
    private int totalReviews = 0;

    private String verificationToken;
    private LocalDateTime tokenExpiry;
    private LocalDateTime createdAt = LocalDateTime.now();
}
