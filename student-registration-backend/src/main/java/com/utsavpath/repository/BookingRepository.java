package com.utsavpath.repository;

import com.utsavpath.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findAllByMentorIdOrderByCreatedAtDesc(Long mentorId);
    List<Booking> findAllByStudentEmailOrderByCreatedAtDesc(String studentEmail);
    List<Booking> findAllByOrderByCreatedAtDesc();
}
