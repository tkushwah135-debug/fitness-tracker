package com.fittrack.service;

import com.fittrack.entity.ActivityLog;
import com.fittrack.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service managing audit logging of system and user actions.
 */
@Service
@Transactional
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    /**
     * Records a new activity log entry.
     */
    public ActivityLog log(String action, String details, String performedBy) {
        ActivityLog log = new ActivityLog(action, details, performedBy, LocalDateTime.now());
        return activityLogRepository.save(log);
    }

    /**
     * Gets the most recent 20 activities for dashboard monitoring.
     */
    @Transactional(readOnly = true)
    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findTop20ByOrderByTimestampDesc();
    }
}
