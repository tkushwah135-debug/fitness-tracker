package com.fittrack.service;

import com.fittrack.entity.Challenge;
import com.fittrack.entity.ChallengeParticipation;
import com.fittrack.entity.User;
import com.fittrack.repository.ChallengeParticipationRepository;
import com.fittrack.repository.ChallengeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class handling community fitness challenges and user participation tracking.
 */
@Service
@Transactional
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final ChallengeParticipationRepository participationRepository;
    private final ActivityLogService activityLogService;

    public ChallengeService(ChallengeRepository challengeRepository,
                            ChallengeParticipationRepository participationRepository,
                            ActivityLogService activityLogService) {
        this.challengeRepository = challengeRepository;
        this.participationRepository = participationRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Lists all available challenges.
     */
    @Transactional(readOnly = true)
    public List<Challenge> getAllChallenges() {
        return challengeRepository.findAllByOrderByStartDateDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Challenge> getChallengeById(Long id) {
        return challengeRepository.findById(id);
    }

    /**
     * Saves or creates a challenge (used by Admin or seed data).
     */
    public Challenge saveChallenge(Challenge challenge) {
        return challengeRepository.save(challenge);
    }

    /**
     * Joins a user into a challenge if not already joined.
     */
    public ChallengeParticipation joinChallenge(Long challengeId, User user) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new IllegalArgumentException("Challenge not found with id: " + challengeId));

        if (participationRepository.existsByUserAndChallenge(user, challenge)) {
            throw new IllegalStateException("You are already enrolled in this challenge.");
        }

        ChallengeParticipation participation = new ChallengeParticipation(
                user,
                challenge,
                LocalDate.now(),
                "IN_PROGRESS"
        );
        ChallengeParticipation saved = participationRepository.save(participation);
        activityLogService.log("CHALLENGE_JOINED", 
                "User " + user.getName() + " joined challenge: " + challenge.getTitle(), 
                user.getEmail());
        return saved;
    }

    /**
     * Returns all challenges a specific user has joined.
     */
    @Transactional(readOnly = true)
    public List<ChallengeParticipation> getUserParticipations(User user) {
        return participationRepository.findByUserOrderByJoinedDateDesc(user);
    }

    /**
     * Updates status of participation (e.g. mark 'COMPLETED').
     */
    public ChallengeParticipation updateStatus(Long participationId, String newStatus, User user) {
        ChallengeParticipation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new IllegalArgumentException("Participation not found with id: " + participationId));

        if (!participation.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized to update this challenge status.");
        }

        participation.setStatus(newStatus);
        ChallengeParticipation saved = participationRepository.save(participation);
        activityLogService.log("CHALLENGE_STATUS_UPDATED",
                "User " + user.getName() + " updated " + participation.getChallenge().getTitle() + " status to " + newStatus,
                user.getEmail());
        return saved;
    }

    /**
     * Checks whether user is participating in a challenge.
     */
    @Transactional(readOnly = true)
    public boolean isUserParticipating(User user, Challenge challenge) {
        return participationRepository.existsByUserAndChallenge(user, challenge);
    }

    /**
     * Counts active challenges (where end date >= today) for Admin dashboard.
     */
    @Transactional(readOnly = true)
    public long countActiveChallenges() {
        return challengeRepository.countByEndDateGreaterThanEqual(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public long countTotalChallenges() {
        return challengeRepository.count();
    }

    @Transactional(readOnly = true)
    public long countTotalParticipations() {
        return participationRepository.count();
    }
}
