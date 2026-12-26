package com.utsavpath.repository;

import com.utsavpath.entity.AdmissionUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdmissionUpdateRepository extends JpaRepository<AdmissionUpdate, Long> {

    /**
     * Returns all updates ordered by most-recent-start-date first.
     * Null start dates sort to the bottom.
     */
    List<AdmissionUpdate> findAllByOrderByRegStartDateDesc();

    /**
     * Flexible filter query: category and/or search keyword (institution name).
     * Status filtering is done in Java after fetching, because status is computed.
     */
    @Query("SELECT a FROM AdmissionUpdate a " +
           "WHERE (:category IS NULL OR :category = '' OR a.category = :category) " +
           "AND (:state IS NULL OR :state = '' OR a.state = :state) " +
           "AND (:classLevel IS NULL OR :classLevel = '' OR a.classLevel = :classLevel) " +
           "AND (:search IS NULL OR :search = '' OR LOWER(a.institutionName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY a.regStartDate DESC NULLS LAST")
    List<AdmissionUpdate> findFiltered(
            @Param("category") String category,
            @Param("state") String state,
            @Param("classLevel") String classLevel,
            @Param("search") String search);
}
