package com.utsavpath.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

@Entity
@Table(name = "stories")
public class Story {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false)
    private String studentDetails;

    @Column(nullable = false)
    private String achievementTag;

    @Column(nullable = false, length = 1000)
    private String story;

    @Column
    private String color;

    @Column(nullable = false)
    private boolean approved = false;

    @Column
    private String photoName;

    @Column
    private String videoName;

    // Constructors
    public Story() {}

    public Story(String studentName, String studentDetails, String achievementTag, String story, String color, boolean approved, String photoName, String videoName) {
        this.studentName = studentName;
        this.studentDetails = studentDetails;
        this.achievementTag = achievementTag;
        this.story = story;
        this.color = color;
        this.approved = approved;
        this.photoName = photoName;
        this.videoName = videoName;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentDetails() {
        return studentDetails;
    }

    public void setStudentDetails(String studentDetails) {
        this.studentDetails = studentDetails;
    }

    public String getAchievementTag() {
        return achievementTag;
    }

    public void setAchievementTag(String achievementTag) {
        this.achievementTag = achievementTag;
    }

    public String getStory() {
        return story;
    }

    public void setStory(String story) {
        this.story = story;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getPhotoName() {
        return photoName;
    }

    public void setPhotoName(String photoName) {
        this.photoName = photoName;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }
}
