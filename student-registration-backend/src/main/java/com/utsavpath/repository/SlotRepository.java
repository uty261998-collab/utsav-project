package com.utsavpath.repository;

import com.utsavpath.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface SlotRepository extends JpaRepository<Slot, String> {
    List<Slot> findAllByMentorIdOrderByDateAscTimeAsc(Long mentorId);
    List<Slot> findAllByMentorIdAndDateOrderByTimeAsc(Long mentorId, String date);
    void deleteAllByMentorId(Long mentorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdWithLock(@Param("id") String id);
}
