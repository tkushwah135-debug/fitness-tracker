package com.fittrack.service;

import com.fittrack.entity.FitnessContent;
import com.fittrack.entity.User;
import com.fittrack.repository.FitnessContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class handling community fitness content (articles, advice, recipes),
 * user submission, and admin approval/rejection moderation.
 */
@Service
@Transactional
public class FitnessContentService {

    private final FitnessContentRepository fitnessContentRepository;
    private final ActivityLogService activityLogService;

    public FitnessContentService(FitnessContentRepository fitnessContentRepository,
                                 ActivityLogService activityLogService) {
        this.fitnessContentRepository = fitnessContentRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Submits new fitness content for review (status default: PENDING).
     */
    public FitnessContent submitContent(FitnessContent content, User user) {
        content.setSubmittedBy(user);
        content.setStatus("PENDING");
        FitnessContent saved = fitnessContentRepository.save(content);
        activityLogService.log("CONTENT_SUBMITTED",
                "User " + user.getName() + " submitted article: '" + content.getTitle() + "' for review",
                user.getEmail());
        return saved;
    }

    /**
     * Returns all content submissions for Admin view.
     */
    @Transactional(readOnly = true)
    public List<FitnessContent> getAllContent() {
        return fitnessContentRepository.findAllByOrderByIdDesc();
    }

    /**
     * Returns all APPROVED content (visible to regular users).
     */
    @Transactional(readOnly = true)
    public List<FitnessContent> getApprovedContent() {
        return fitnessContentRepository.findByStatusOrderByIdDesc("APPROVED");
    }

    /**
     * Returns content submitted by a specific user.
     */
    @Transactional(readOnly = true)
    public List<FitnessContent> getContentByUser(User user) {
        return fitnessContentRepository.findBySubmittedByOrderByIdDesc(user);
    }

    @Transactional(readOnly = true)
    public Optional<FitnessContent> getContentById(Long id) {
        return fitnessContentRepository.findById(id);
    }

    /**
     * Updates moderation status (APPROVED or REJECTED) by Admin.
     */
    public FitnessContent updateStatus(Long contentId, String newStatus, String adminEmail) {
        FitnessContent content = fitnessContentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found with id: " + contentId));

        content.setStatus(newStatus.toUpperCase());
        FitnessContent saved = fitnessContentRepository.save(content);
        activityLogService.log("CONTENT_" + newStatus.toUpperCase(),
                "Admin " + (adminEmail != null ? adminEmail : "") + " marked content '" + content.getTitle() + "' as " + newStatus.toUpperCase(),
                adminEmail != null ? adminEmail : "ADMIN");
        return saved;
    }

    /**
     * Count of pending content submissions for admin dashboard badge.
     */
    @Transactional(readOnly = true)
    public long countPendingContent() {
        return fitnessContentRepository.countByStatus("PENDING");
    }
}
