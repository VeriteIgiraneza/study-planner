package com.veriteigiraneza.backend.assignment;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.veriteigiraneza.backend.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many assignments belong to one user.
    // LAZY: the User is only loaded from the database if the code actually uses it,
    // which avoids an extra query every time we load an assignment.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String title;

    // Optional, so nullable is left at its default (true).
    @Column(length = 100)
    private String course;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Column(nullable = false)
    private boolean completed;

    // Hibernate sets this once on insert, so the create response includes it.
    // updatable = false: it can never change after that.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Hibernate refreshes this automatically every time the assignment is saved.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Required by Hibernate.
    protected Assignment() {
    }

    public Assignment(User user, String title, String course, Instant dueAt, int estimatedMinutes) {
        this.user = user;
        this.title = title;
        this.course = course;
        this.dueAt = dueAt;
        this.estimatedMinutes = estimatedMinutes;
        this.completed = false;
    }

    // Unlike User, assignments can be edited, so there's one update method
    // instead of many setters. It keeps all the change rules in one place.
    public void update(String title, String course, Instant dueAt,
                       int estimatedMinutes, boolean completed) {
        this.title = title;
        this.course = course;
        this.dueAt = dueAt;
        this.estimatedMinutes = estimatedMinutes;
        this.completed = completed;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public String getCourse() {
        return course;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}