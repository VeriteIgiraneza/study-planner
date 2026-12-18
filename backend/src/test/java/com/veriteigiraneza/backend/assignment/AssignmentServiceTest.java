package com.veriteigiraneza.backend.assignment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veriteigiraneza.backend.user.User;
import com.veriteigiraneza.backend.user.UserRepository;

// Unit tests: fake repositories, no Spring, no database.
@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    private static final Long USER_ID = 1L;
    private static final Long OTHER_ASSIGNMENT_ID = 5L;
    private static final Instant DUE = Instant.parse("2027-01-15T23:59:00Z");

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private UserRepository userRepository;

    private AssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        assignmentService = new AssignmentService(assignmentRepository, userRepository);
    }

    @Test
    void create_setsOwnerAndCleansInput() {
        User owner = new User("Jane", "Doe", "jane@example.com", "hash");
        when(userRepository.getReferenceById(USER_ID)).thenReturn(owner);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Messy input: spaces around the title, a blank course.
        AssignmentRequest request =
                new AssignmentRequest("  History essay  ", "   ", DUE, 300, null);

        AssignmentResponse response = assignmentService.create(USER_ID, request);

        assertThat(response.title()).isEqualTo("History essay");
        assertThat(response.course()).isNull();
        assertThat(response.completed()).isFalse();

        // Catch the Assignment passed to save() and check who owns it.
        ArgumentCaptor<Assignment> saved = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentRepository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(owner);
    }

    @Test
    void list_returnsOnlyCallersAssignments() {
        User owner = new User("Jane", "Doe", "jane@example.com", "hash");
        when(assignmentRepository.findAllByUserIdOrderByDueAtAsc(USER_ID)).thenReturn(List.of(
                new Assignment(owner, "Lab report", null, DUE, 120),
                new Assignment(owner, "History essay", "HIST 101", DUE, 300)
        ));

        List<AssignmentResponse> result = assignmentService.list(USER_ID);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).title()).isEqualTo("Lab report");
    }

    @Test
    void get_throwsNotFoundForAnotherStudentsAssignment() {
        // The assignment exists, but not for this user, so the scoped lookup finds nothing.
        when(assignmentRepository.findByIdAndUserId(OTHER_ASSIGNMENT_ID, USER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.get(USER_ID, OTHER_ASSIGNMENT_ID))
                .isInstanceOf(AssignmentNotFoundException.class);
    }

    @Test
    void update_changesFieldsWithoutCallingSave() {
        User owner = new User("Jane", "Doe", "jane@example.com", "hash");
        Assignment existing = new Assignment(owner, "History essay", "HIST 101", DUE, 300);
        when(assignmentRepository.findByIdAndUserId(2L, USER_ID))
                .thenReturn(Optional.of(existing));

        AssignmentRequest request =
                new AssignmentRequest("History essay (final)", "HIST 101", DUE, 360, true);

        AssignmentResponse response = assignmentService.update(USER_ID, 2L, request);

        assertThat(response.title()).isEqualTo("History essay (final)");
        assertThat(response.estimatedMinutes()).isEqualTo(360);
        assertThat(response.completed()).isTrue();

        // Dirty checking saves changes; we only flush so the timestamp updates.
        verify(assignmentRepository).flush();
        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void delete_refusesAnotherStudentsAssignment() {
        when(assignmentRepository.findByIdAndUserId(OTHER_ASSIGNMENT_ID, USER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.delete(USER_ID, OTHER_ASSIGNMENT_ID))
                .isInstanceOf(AssignmentNotFoundException.class);

        // Nothing was deleted.
        verify(assignmentRepository, never()).delete(any());
    }
}