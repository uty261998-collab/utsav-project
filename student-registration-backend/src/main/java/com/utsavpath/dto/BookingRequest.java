package com.utsavpath.dto;

import lombok.Data;

@Data
public class BookingRequest {
    private Long mentorId;
    private String mentorName;
    private String mentorEmail;
    private String mentorPhone;
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentClass;
    private String studentGoal;
    private String scheduledDate;
    private String scheduledTime;
    private Integer duration;
}
