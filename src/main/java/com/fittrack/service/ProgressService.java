package com.fittrack.service;

import com.fittrack.entity.ProgressEntry;
import com.fittrack.entity.User;
import com.fittrack.repository.ProgressEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class handling Progress tracking entries and data preparation
 * for the Chart.js visualization.
 */
@Service
@Transactional
public class ProgressService {

    private final ProgressEntryRepository progressEntryRepository;
    private final ActivityLogService activityLogService;

    public ProgressService(ProgressEntryRepository progressEntryRepository,
                           ActivityLogService activityLogService) {
        this.progressEntryRepository = progressEntryRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Retrieves progress entries sorted chronologically (oldest to newest)
     * suitable for plotting on a line/bar chart.
     */
    @Transactional(readOnly = true)
    public List<ProgressEntry> getProgressForChart(User user) {
        return progressEntryRepository.findByUserOrderByRecordedDateAsc(user);
    }

    /**
     * Retrieves progress entries sorted newest to oldest for table display.
     */
    @Transactional(readOnly = true)
    public List<ProgressEntry> getProgressForTable(User user) {
        return progressEntryRepository.findByUserOrderByRecordedDateDesc(user);
    }

    /**
     * Saves a new progress entry for the given user.
     */
    public ProgressEntry saveProgressEntry(ProgressEntry entry, User user) {
        entry.setUser(user);
        ProgressEntry saved = progressEntryRepository.save(entry);
        activityLogService.log("PROGRESS_LOGGED",
                "User " + user.getName() + " logged metric: " + entry.getValue() + " on " + entry.getRecordedDate(),
                user.getEmail());
        return saved;
    }

    /**
     * Deletes a progress entry after checking user ownership.
     */
    public void deleteProgressEntry(Long id, User user) {
        ProgressEntry entry = progressEntryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Progress entry not found with id: " + id));

        if (!entry.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized to delete this progress entry.");
        }

        progressEntryRepository.delete(entry);
        activityLogService.log("PROGRESS_DELETED",
                "User " + user.getName() + " deleted progress entry #" + id,
                user.getEmail());
    }

    @Transactional(readOnly = true)
    public long countProgressEntries(User user) {
        return progressEntryRepository.countByUser(user);
    }
}
