package com.veriteigiraneza.backend.assignment;

import java.time.Instant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// JSON the app sends to create (POST) or replace (PUT) an assignment.
// No userId field on purpose: the owner always comes from the token.
// Limits match the database columns and the check constraint.
public record AssignmentRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        // Optional: can be missing, null, or blank.
        @Size(max = 100)
        String course,

        // ISO-8601 in UTC, e.g. "2027-03-15T23:59:00Z".
        @NotNull
        Instant dueAt,

        // Integer (not int) so a missing value is null and @NotNull reports it
        // clearly, instead of silently becoming 0.
        @NotNull
        @Min(1)
        Integer estimatedMinutes,

        // Ignored on create (new assignments start incomplete).
        // On PUT, missing means false.
        Boolean completed
) {
}