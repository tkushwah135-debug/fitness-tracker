package com.fittrack;

import com.fittrack.entity.Challenge;
import com.fittrack.entity.ChallengeParticipation;
import com.fittrack.entity.User;
import com.fittrack.repository.ChallengeParticipationRepository;
import com.fittrack.repository.ChallengeRepository;
import com.fittrack.service.ActivityLogService;
import com.fittrack.service.ChallengeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying ChallengeService logic and duplicate enrollment prevention.
 */
@ExtendWith(MockitoExtension.class)
public class ChallengeServiceTest {

    @Mock
    private ChallengeRepository challengeRepository;

    @Mock
    private ChallengeParticipationRepository participationRepository;

    @Mock
    private ActivityLogService activityLogService;

    @InjectMocks
    private ChallengeService challengeService;

    private User user;
    private Challenge challenge;

    @BeforeEach
    void setUp() {
        user = new User("John Doe", "john@fittrack.com", "pass", "ROLE_USER");
        user.setId(1L);

        challenge = new Challenge("10K Steps Challenge", "Walk 10k steps daily", LocalDate.now(), LocalDate.now().plusDays(14));
        challenge.setId(5L);
    }

    @Test
    void testJoinChallenge_Success() {
        when(challengeRepository.findById(5L)).thenReturn(Optional.of(challenge));
        when(participationRepository.existsByUserAndChallenge(user, challenge)).thenReturn(false);
        when(participationRepository.save(any(ChallengeParticipation.class))).thenAnswer(i -> i.getArgument(0));

        ChallengeParticipation participation = challengeService.joinChallenge(5L, user);

        assertNotNull(participation);
        assertEquals(user, participation.getUser());
        assertEquals(challenge, participation.getChallenge());
        assertEquals("IN_PROGRESS", participation.getStatus());
        verify(participationRepository, times(1)).save(any(ChallengeParticipation.class));
        verify(activityLogService, times(1)).log(eq("CHALLENGE_JOINED"), anyString(), eq("john@fittrack.com"));
    }

    @Test
    void testJoinChallenge_DuplicateEnrollmentThrowsIllegalStateException() {
        when(challengeRepository.findById(5L)).thenReturn(Optional.of(challenge));
        when(participationRepository.existsByUserAndChallenge(user, challenge)).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            challengeService.joinChallenge(5L, user);
        });

        assertTrue(ex.getMessage().contains("already enrolled"));
        verify(participationRepository, never()).save(any(ChallengeParticipation.class));
    }
}
