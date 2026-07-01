package com.vidyapragati.controller;

import com.vidyapragati.entity.Student;
import lombok.Data;

@Data
public class StudentResponse {
    private Long id;
    private String name;
    private String email;
    private String studentPhone;
    private String classLevel;
    private String schoolCollege;
    private String boardUniversity;
    private String city;
    private String service;
    private String mode;
    private String goals;
    private String documentName;

    public StudentResponse(Student student) {
        this.id = student.getId();
        this.name = student.getName();
        this.email = student.getEmail();
        this.studentPhone = student.getStudentPhone();
        this.classLevel = student.getClassLevel();
        this.schoolCollege = student.getSchoolCollege();
        this.boardUniversity = student.getBoardUniversity();
        this.city = student.getCity();
        this.service = student.getService();
        this.mode = student.getMode();
        this.goals = student.getGoals();
        this.documentName = student.getDocumentName();
    }
}
