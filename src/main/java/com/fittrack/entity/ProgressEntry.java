package com.fittrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Entity representing a numeric progress tracking entry (e.g., body weight in kg, or fitness metric).
 * Used to render the Chart.js progress graph over time.
 */
@Entity
@Table(name = "progress_entries")
public class ProgressEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Progress value is required")
    @Positive(message = "Progress value must be positive")
    @Column(name = "\"value\"", nullable = false)
    private Double value; // e.g. weight in kg or daily score

    @NotNull(message = "Date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    public ProgressEntry() {
    }

    public ProgressEntry(User user, Double value, LocalDate recordedDate) {
        this.user = user;
        this.value = value;
        this.recordedDate = recordedDate;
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

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }
}
