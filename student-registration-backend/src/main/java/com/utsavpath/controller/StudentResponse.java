package com.utsavpath.controller;

import com.utsavpath.entity.Student;
import lombok.Data;

@Data
public class StudentResponse {
    private Long id;
    private String name;
    private String email;
    private String studentPhone;
    private String classLevel;
    private String gender;
    private String schoolCollege;
    private String boardUniversity;
    private String city;
    private String parentName;
    private String parentPhone;
    private String language;
    private String service;
    private String mode;
    private String goals;
    private String photoName;
    private String documentName;

    public StudentResponse(Student student) {
        this.id = student.getId();
        this.name = student.getName();
        this.email = student.getEmail();
        this.studentPhone = student.getStudentPhone();
        this.classLevel = student.getClassLevel();
        this.gender = student.getGender();
        this.schoolCollege = student.getSchoolCollege();
        this.boardUniversity = student.getBoardUniversity();
        this.city = student.getCity();
        this.parentName = student.getParentName();
        this.parentPhone = student.getParentPhone();
        this.language = student.getLanguage();
        this.service = student.getService();
        this.mode = student.getMode();
        this.goals = student.getGoals();
        this.photoName = student.getPhotoName();
        this.documentName = student.getDocumentName();
    }
}
