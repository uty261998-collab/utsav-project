package com.utsavpath.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "toppers")
public class Topper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentName;
    private String category; // e.g. "State Topper", "District Topper", "College Topper"
    private String location; // e.g. "Lucknow", "Delhi Public School"
    private String percentage;
    private String photoName;
    private String classOrCourse;
    private String batchOrYear;
    @Column(columnDefinition = "TEXT")
    private String testimonial;
    
    private String state;
    private String district;
    private String college;
    private String videoName;
    
    private String department;
    private String achievementDetails;
    private String linkedInUrl;
    
    private LocalDateTime createdAt;
    
    private boolean approved = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPercentage() { return percentage; }
    public void setPercentage(String percentage) { this.percentage = percentage; }
    public String getPhotoName() { return photoName; }
    public void setPhotoName(String photoName) { this.photoName = photoName; }
    public String getClassOrCourse() { return classOrCourse; }
    public void setClassOrCourse(String classOrCourse) { this.classOrCourse = classOrCourse; }
    public String getBatchOrYear() { return batchOrYear; }
    public void setBatchOrYear(String batchOrYear) { this.batchOrYear = batchOrYear; }
    public String getTestimonial() { return testimonial; }
    public void setTestimonial(String testimonial) { this.testimonial = testimonial; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getVideoName() { return videoName; }
    public void setVideoName(String videoName) { this.videoName = videoName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getAchievementDetails() { return achievementDetails; }
    public void setAchievementDetails(String achievementDetails) { this.achievementDetails = achievementDetails; }
    
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
}
