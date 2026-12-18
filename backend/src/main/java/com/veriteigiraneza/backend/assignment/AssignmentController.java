package com.veriteigiraneza.backend.assignment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

// All endpoints require a valid token (anyRequest().authenticated() in SecurityConfig).
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // POST /api/assignments → 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse create(@AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.create(userId(jwt), request);
    }

    // GET /api/assignments → 200, soonest due first
    @GetMapping
    public List<AssignmentResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return assignmentService.list(userId(jwt));
    }

    // GET /api/assignments/{id} → 200 or 404
    @GetMapping("/{id}")
    public AssignmentResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return assignmentService.get(userId(jwt), id);
    }

    // PUT /api/assignments/{id} → 200 or 404 (full replacement)
    @PutMapping("/{id}")
    public AssignmentResponse update(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable Long id,
                                     @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.update(userId(jwt), id, request);
    }

    // DELETE /api/assignments/{id} → 204 or 404
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        assignmentService.delete(userId(jwt), id);
    }

    // Identity always comes from the signed token, never from the request body.
    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}