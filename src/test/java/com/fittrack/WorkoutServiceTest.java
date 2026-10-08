package com.fittrack;

import com.fittrack.entity.User;
import com.fittrack.entity.Workout;
import com.fittrack.repository.WorkoutRepository;
import com.fittrack.service.ActivityLogService;
import com.fittrack.service.WorkoutService;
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
 * Unit tests verifying WorkoutService CRUD and authorization security checks.
 */
@ExtendWith(MockitoExtension.class)
public class WorkoutServiceTest {

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private ActivityLogService activityLogService;

    @InjectMocks
    private WorkoutService workoutService;

    private User user1;
    private User user2;
    private Workout workout;

    @BeforeEach
    void setUp() {
        user1 = new User("John Doe", "john@example.com", "pass", "ROLE_USER");
        user1.setId(1L);

        user2 = new User("Jane Smith", "jane@example.com", "pass", "ROLE_USER");
        user2.setId(2L);

        workout = new Workout(user1, "Cardio Running", 45, "HIGH", LocalDate.now());
        workout.setId(100L);
    }

    @Test
    void testSaveWorkout_SetsUserAndPersists() {
        when(workoutRepository.save(any(Workout.class))).thenAnswer(i -> i.getArgument(0));

        Workout saved = workoutService.saveWorkout(workout, user1);

        assertNotNull(saved);
        assertEquals(user1, saved.getUser());
        verify(workoutRepository, times(1)).save(workout);
        verify(activityLogService, times(1)).log(eq("WORKOUT_LOGGED"), anyString(), eq("john@example.com"));
    }

    @Test
    void testUpdateWorkout_UnauthorizedUserThrowsSecurityException() {
        when(workoutRepository.findById(100L)).thenReturn(Optional.of(workout));

        Workout updateData = new Workout(null, "Cycling", 60, "MEDIUM", LocalDate.now());

        assertThrows(SecurityException.class, () -> {
            workoutService.updateWorkout(100L, updateData, user2); // user2 doesn't own workout!
        });

        verify(workoutRepository, never()).save(any(Workout.class));
    }

    @Test
    void testDeleteWorkout_AuthorizedOwnerDeletes() {
        when(workoutRepository.findById(100L)).thenReturn(Optional.of(workout));

        workoutService.deleteWorkout(100L, user1);

        verify(workoutRepository, times(1)).delete(workout);
        verify(activityLogService, times(1)).log(eq("WORKOUT_DELETED"), anyString(), eq("john@example.com"));
    }
}
