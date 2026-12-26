package com.utsavpath.repository;

import com.utsavpath.entity.SeminarRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeminarRegistrationRepository extends JpaRepository<SeminarRegistration, Long> {
    List<SeminarRegistration> findBySeminarId(Long seminarId);
}
