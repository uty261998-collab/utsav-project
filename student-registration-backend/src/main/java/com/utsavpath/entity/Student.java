package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
@Data
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String studentPhone;

    // Optional profile fields — updated later
    private String dob;
    private String gender;
    private String classLevel;
    private String schoolCollege;
    private String boardUniversity;
    private String email;
    private String city;
    private String parentName;
    private String parentPhone;
    private String language;
    private String referCode;

    @Column(name = "photo_name")
    private String photoName;

    private String service;
    private String mode;
    private String goals;
    private String documentPath;
    private String documentName;

    @Lob
    private byte[] documentData;

    private String password;

    private boolean mobileVerified = false;
}


