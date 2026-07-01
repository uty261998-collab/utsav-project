package com.vidyapragati.repository;

import com.vidyapragati.entity.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MentorRepository extends JpaRepository<Mentor, Long> {
    Optional<Mentor> findByEmail(String email);
    Optional<Mentor> findByVerificationToken(String verificationToken);
    List<Mentor> findAllByEmailVerifiedTrueAndStatusOrderByAvgRatingDesc(String status);
    List<Mentor> findAllByStatus(String status);
}
