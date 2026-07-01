package com.utsavpath.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "students")
@Data
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String dob;

    @NotBlank
    private String gender;

    @NotBlank
    private String classLevel;

    private String schoolCollege;
    private String boardUniversity;

    @NotBlank
    private String studentPhone;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank
    private String city;

    private String parentName;
    private String parentPhone;
    private String language;

    @NotBlank
    private String referCode;

    @Column(name = "photo_name")
    private String photoName;

    @NotBlank
    private String service;
    private String mode;
    private String goals;
    private String documentPath;
    private String documentName;

    @Lob
    private byte[] documentData;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}
