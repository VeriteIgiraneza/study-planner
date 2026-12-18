package com.veriteigiraneza.backend.assignment;

// Thrown when an assignment doesn't exist OR belongs to another student.
// Both cases return the same 404, so nobody can probe for other users' data.
public class AssignmentNotFoundException extends RuntimeException {

    public AssignmentNotFoundException(Long id) {
        super("Assignment not found: " + id);
    }
}