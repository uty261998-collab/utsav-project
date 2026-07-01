package com.utsavpath.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "slots")
@Data
public class Slot {

    @Id
    private String id;          // e.g. "33-2026-07-15-10:00"

    private Long mentorId;
    
    @Column(name = "day_name")
    private String day;         // "Monday"
    
    @Column(name = "slot_date")
    private String date;        // "2026-07-15"
    
    @Column(name = "slot_time")
    private String time;        // "10:00"
    private Integer duration;   // minutes
    private boolean isBooked = false;
}
