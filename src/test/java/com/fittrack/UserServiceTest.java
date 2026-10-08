package com.fittrack;

import com.fittrack.entity.User;
import com.fittrack.repository.UserRepository;
import com.fittrack.service.ActivityLogService;
import com.fittrack.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying core UserService business logic.
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ActivityLogService activityLogService;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("Alice Runner", "alice@example.com", "plainPassword", "ROLE_USER");
        sampleUser.setId(10L);
    }

    @Test
    void testRegisterUser_Success() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword")).thenReturn("hashedPassword123");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = userService.registerUser(sampleUser);

        assertNotNull(registered);
        assertEquals("ROLE_USER", registered.getRole());
        assertEquals("hashedPassword123", registered.getPassword());
        verify(userRepository, times(1)).save(sampleUser);
        verify(activityLogService, times(1)).log(eq("USER_REGISTERED"), anyString(), eq("alice@example.com"));
    }

    @Test
    void testRegisterUser_DuplicateEmailThrowsException() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(sampleUser);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testDeleteUser_AdminCannotDeleteSelf() {
        User admin = new User("Admin", "admin@fittrack.com", "pass", "ROLE_ADMIN");
        admin.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            userService.deleteUser(1L, "admin@fittrack.com");
        });

        assertTrue(exception.getMessage().contains("cannot delete your own active admin account"));
        verify(userRepository, never()).delete(any(User.class));
    }
}
