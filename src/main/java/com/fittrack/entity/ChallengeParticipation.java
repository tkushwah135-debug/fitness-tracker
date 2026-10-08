package com.fittrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Entity representing a user's participation in a specific Challenge.
 */
@Entity
@Table(name = "challenge_participations")
public class ChallengeParticipation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge;

    @NotNull(message = "Joined date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "joined_date", nullable = false)
    private LocalDate joinedDate;

    /**
     * Status can be: 'JOINED', 'IN_PROGRESS', 'COMPLETED'
     */
    @NotBlank(message = "Status is required")
    @Column(nullable = false)
    private String status;

    public ChallengeParticipation() {
    }

    public ChallengeParticipation(User user, Challenge challenge, LocalDate joinedDate, String status) {
        this.user = user;
        this.challenge = challenge;
        this.joinedDate = joinedDate;
        this.status = status;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public void setChallenge(Challenge challenge) {
        this.challenge = challenge;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
