package com.utsavpath.repository;

import com.utsavpath.entity.SessionNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface SessionNoteRepository extends JpaRepository<SessionNote, Long> {
    Optional<SessionNote> findByBookingId(Long bookingId);
    // Find all notes for a specific student across all bookings
    List<SessionNote> findByBookingStudentEmailOrderByCreatedAtDesc(String studentEmail);
}
