package com.fittrack.repository;

import com.fittrack.entity.ProgressEntry;
import com.fittrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for ProgressEntry entity operations.
 */
@Repository
public interface ProgressEntryRepository extends JpaRepository<ProgressEntry, Long> {

    List<ProgressEntry> findByUserOrderByRecordedDateAsc(User user);

    List<ProgressEntry> findByUserOrderByRecordedDateDesc(User user);

    long countByUser(User user);

    void deleteByUser(User user);
}
