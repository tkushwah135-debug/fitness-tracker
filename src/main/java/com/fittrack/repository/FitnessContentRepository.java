package com.fittrack.repository;

import com.fittrack.entity.FitnessContent;
import com.fittrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for FitnessContent entity operations.
 */
@Repository
public interface FitnessContentRepository extends JpaRepository<FitnessContent, Long> {

    List<FitnessContent> findByStatusOrderByIdDesc(String status);

    List<FitnessContent> findBySubmittedByOrderByIdDesc(User submittedBy);

    List<FitnessContent> findAllByOrderByIdDesc();

    long countByStatus(String status);

    void deleteBySubmittedBy(User submittedBy);
}
