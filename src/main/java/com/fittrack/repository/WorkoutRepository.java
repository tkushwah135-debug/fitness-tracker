package com.fittrack.repository;

import com.fittrack.entity.User;
import com.fittrack.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Workout entity operations.
 */
@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByUserOrderByDateDesc(User user);

    long countByUser(User user);

    void deleteByUser(User user);
}
