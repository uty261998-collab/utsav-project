package com.utsavpath.repository;

import com.utsavpath.model.Topper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopperRepository extends JpaRepository<Topper, Long> {
    List<Topper> findAllByOrderByCreatedAtDesc();
    List<Topper> findByApprovedTrueOrderByCreatedAtDesc();
    List<Topper> findByApprovedFalseOrderByCreatedAtDesc();
}
