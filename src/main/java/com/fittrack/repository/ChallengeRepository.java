package com.fittrack.repository;

import com.fittrack.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data JPA Repository for Challenge entity operations.
 */
@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    List<Challenge> findAllByOrderByStartDateDesc();

    long countByEndDateGreaterThanEqual(LocalDate date);
}
