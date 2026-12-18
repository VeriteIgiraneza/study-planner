package com.veriteigiraneza.backend.assignment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veriteigiraneza.backend.user.User;
import com.veriteigiraneza.backend.user.UserRepository;

// Business rules for assignments. Every method receives the userId taken
// from the verified token, and every lookup is scoped to that user.
@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AssignmentResponse create(Long userId, AssignmentRequest request) {
        // A lightweight placeholder for the user: enough to fill user_id,
        // without running a SELECT on the users table.
        User owner = userRepository.getReferenceById(userId);

        Assignment assignment = new Assignment(
                owner,
                request.title().trim(),
                cleanCourse(request.course()),
                request.dueAt(),
                request.estimatedMinutes()
        );

        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> list(Long userId) {
        return assignmentRepository.findAllByUserIdOrderByDueAtAsc(userId).stream()
                .map(AssignmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssignmentResponse get(Long userId, Long id) {
        return AssignmentResponse.from(findOwned(userId, id));
    }

    @Transactional
    public AssignmentResponse update(Long userId, Long id, AssignmentRequest request) {
        Assignment assignment = findOwned(userId, id);

        assignment.update(
                request.title().trim(),
                cleanCourse(request.course()),
                request.dueAt(),
                request.estimatedMinutes(),
                Boolean.TRUE.equals(request.completed())   // null counts as false
        );

        // No save() needed: Hibernate's dirty checking writes the changes when
        // the transaction ends. We flush early only so @UpdateTimestamp runs now
        // and the response shows the new updatedAt.
        assignmentRepository.flush();

        return AssignmentResponse.from(assignment);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        assignmentRepository.delete(findOwned(userId, id));
    }

    // The privacy rule in one place: look up by id AND owner.
    // Another student's assignment is simply "not found" → 404.
    private Assignment findOwned(Long userId, Long id) {
        return assignmentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AssignmentNotFoundException(id));
    }

    // Course is optional: store blank input as null instead of "".
    private static String cleanCourse(String course) {
        if (course == null || course.isBlank()) {
            return null;
        }
        return course.trim();
    }
}