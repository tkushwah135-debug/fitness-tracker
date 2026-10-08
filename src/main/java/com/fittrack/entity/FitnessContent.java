package com.fittrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entity representing fitness articles, workout tips, or meal plans submitted by users
 * and reviewed/moderated by administrators.
 */
@Entity
@Table(name = "fitness_contents")
public class FitnessContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "submitted_by", nullable = false)
    private User submittedBy;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description / Content is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    /**
     * Moderation status: 'PENDING', 'APPROVED', 'REJECTED'
     */
    @Column(nullable = false)
    private String status;

    public FitnessContent() {
    }

    public FitnessContent(User submittedBy, String title, String description, String status) {
        this.submittedBy = submittedBy;
        this.title = title;
        this.description = description;
        this.status = status;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(User submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
