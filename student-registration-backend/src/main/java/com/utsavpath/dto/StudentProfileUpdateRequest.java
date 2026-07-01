package com.utsavpath.dto;

import lombok.Data;

@Data
public class StudentProfileUpdateRequest {
    private String name;
    private String studentPhone;
    private String classLevel;
    private String gender;
    private String schoolCollege;
    private String boardUniversity;
    private String city;
    private String parentName;
    private String parentPhone;
}
