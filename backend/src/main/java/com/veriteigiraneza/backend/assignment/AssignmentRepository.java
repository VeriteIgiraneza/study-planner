package com.veriteigiraneza.backend.assignment;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // "UserId" means user.id: Spring Data follows the relationship.
    // SELECT ... WHERE user_id = ? ORDER BY due_at ASC
    List<Assignment> findAllByUserIdOrderByDueAtAsc(Long userId);

    // Finds an assignment only if it belongs to this user.
    // Every single-assignment lookup goes through this, so a student
    // can never load someone else's assignment by guessing an id.
    Optional<Assignment> findByIdAndUserId(Long id, Long userId);
}