package com.veriteigiraneza.backend.assignment;

import java.time.Instant;

// What the API returns. No user field: the owner is always the caller,
// and reading assignment.getUser() would trigger an extra database query
// (the relationship is LAZY).
public record AssignmentResponse(
        Long id,
        String title,
        String course,
        Instant dueAt,
        int estimatedMinutes,
        boolean completed,
        Instant createdAt,
        Instant updatedAt
) {

    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getCourse(),
                assignment.getDueAt(),
                assignment.getEstimatedMinutes(),
                assignment.isCompleted(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt()
        );
    }
}