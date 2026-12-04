package com.fittrack.repository;

import com.fittrack.entity.Challenge;
import com.fittrack.entity.ChallengeParticipation;
import com.fittrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for ChallengeParticipation entity operations.
 */
@Repository
public interface ChallengeParticipationRepository extends JpaRepository<ChallengeParticipation, Long> {

    List<ChallengeParticipation> findByUserOrderByJoinedDateDesc(User user);

    Optional<ChallengeParticipation> findByUserAndChallenge(User user, Challenge challenge);

    boolean existsByUserAndChallenge(User user, Challenge challenge);

    long countByUser(User user);

    void deleteByUser(User user);
}
