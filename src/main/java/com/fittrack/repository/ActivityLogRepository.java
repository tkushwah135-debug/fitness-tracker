package com.fittrack.repository;

import com.fittrack.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findTop20ByOrderByTimestampDesc();

    List<ActivityLog> findAllByOrderByTimestampDesc();
}
