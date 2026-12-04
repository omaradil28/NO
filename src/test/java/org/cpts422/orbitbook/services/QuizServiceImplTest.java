package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.QuizResult;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.QuizResultRepository;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for QuizServiceImpl (UC-010 Take Apollo Timeline Quiz, BR-05).
 * Both repositories are mocked.
 */
@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

    private static final Long USER_ID = 7L;
    // The events are shown in a fixed order; these are the correct positions for that order.
    private static final List<Integer> ALL_CORRECT = List.of(3, 5, 1, 4, 2);

    @Mock
    private QuizResultRepository quizResultRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QuizServiceImpl quizService;

    private User user() {
        return new User("Test User", "test@email.com", UserRole.CUSTOMER);
    }

    // ---------- getEventsToOrder / getEventCount ----------

    @Test
    @DisplayName("UC-010-TC-001 The quiz shows five events")
    void quizShowsFiveEvents() {
        assertEquals(5, quizService.getEventsToOrder().size());
        assertEquals(5, quizService.getEventCount());
    }

    // ---------- submitAnswers ----------

    @Test
    @DisplayName("UC-010-TC-002 Perfect answers score 5 and save a perfect result")
    void perfectAnswersSavePerfectResult() {
        User user = user();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        int score = quizService.submitAnswers(USER_ID, ALL_CORRECT);

        assertEquals(5, score);
        ArgumentCaptor<QuizResult> captor = ArgumentCaptor.forClass(QuizResult.class);
        verify(quizResultRepository).save(captor.capture());
        assertTrue(captor.getValue().isPerfect());
        assertEquals(5, captor.getValue().getScore());
    }

    @Test
    @DisplayName("UC-010-TC-003 Wrong answers score only the correct ones and save a non-perfect result")
    void wrongAnswersSaveNonPerfectResult() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        int score = quizService.submitAnswers(USER_ID, List.of(1, 1, 1, 1, 1));

        assertEquals(1, score);
        ArgumentCaptor<QuizResult> captor = ArgumentCaptor.forClass(QuizResult.class);
        verify(quizResultRepository).save(captor.capture());
        assertFalse(captor.getValue().isPerfect());
    }

    @Test
    @DisplayName("UC-010-TC-004 A missing (null) answer counts as wrong")
    void nullAnswerCountsAsWrong() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        int score = quizService.submitAnswers(USER_ID, Arrays.asList(3, null, 1, 4, 2));

        assertEquals(4, score);
    }

    @Test
    @DisplayName("UC-010-TC-005 No new result is saved while an unused perfect discount already exists")
    void noSaveWhenUnusedDiscountExists() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.of(new QuizResult(user(), 5, true, null)));

        int score = quizService.submitAnswers(USER_ID, ALL_CORRECT);

        assertEquals(5, score);
        verify(quizResultRepository, never()).save(any(QuizResult.class));
    }

    @Test
    @DisplayName("UC-010-TC-006 Quiz is rejected when the user is not logged in (null id)")
    void rejectsNullUserId() {
        RuleViolationException e = assertThrows(RuleViolationException.class,
                () -> quizService.submitAnswers(null, ALL_CORRECT));
        assertEquals("Please log in to take the quiz.", e.getMessage());
        verifyNoInteractions(quizResultRepository);
    }

    @Test
    @DisplayName("UC-010-TC-007 Quiz is rejected when the user does not exist")
    void rejectsUnknownUser() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        RuleViolationException e = assertThrows(RuleViolationException.class,
                () -> quizService.submitAnswers(USER_ID, ALL_CORRECT));
        assertEquals("Please log in to take the quiz.", e.getMessage());
    }

    @Test
    @DisplayName("UC-010-TC-008 Quiz is rejected once the discount has been used (once per account)")
    void rejectsWhenDiscountAlreadySpent() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(true);

        RuleViolationException e = assertThrows(RuleViolationException.class,
                () -> quizService.submitAnswers(USER_ID, ALL_CORRECT));
        assertEquals("You already used your quiz discount. It can be used once per account.", e.getMessage());
        verify(quizResultRepository, never()).save(any(QuizResult.class));
    }

    @Test
    @DisplayName("UC-010-TC-009 Quiz is rejected when the answer list is null")
    void rejectsNullAnswers() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);

        RuleViolationException e = assertThrows(RuleViolationException.class,
                () -> quizService.submitAnswers(USER_ID, null));
        assertEquals("Please give a position for every event.", e.getMessage());
    }

    @Test
    @DisplayName("UC-010-TC-010 Quiz is rejected when not every event has a position")
    void rejectsWrongNumberOfAnswers() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);

        RuleViolationException e = assertThrows(RuleViolationException.class,
                () -> quizService.submitAnswers(USER_ID, List.of(1, 2, 3, 4)));
        assertEquals("Please give a position for every event.", e.getMessage());
    }

    // ---------- hasUnusedDiscount ----------

    @Test
    @DisplayName("UC-010-TC-011 Null user id has no discount (repository not touched)")
    void noDiscountForNullUser() {
        assertFalse(quizService.hasUnusedDiscount(null));
        verifyNoInteractions(quizResultRepository);
    }

    @Test
    @DisplayName("UC-010-TC-012 A user with an unused perfect result has a discount")
    void hasDiscountWhenUnusedPerfectResultExists() {
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.of(new QuizResult(user(), 5, true, null)));

        assertTrue(quizService.hasUnusedDiscount(USER_ID));
    }

    @Test
    @DisplayName("UC-010-TC-013 A user with no unused perfect result has no discount")
    void noDiscountWhenNoUnusedPerfectResult() {
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        assertFalse(quizService.hasUnusedDiscount(USER_ID));
    }

    // ---------- markDiscountUsed ----------

    @Test
    @DisplayName("UC-010-TC-014 Marking used with a null user id does nothing")
    void markUsedIgnoresNullUser() {
        quizService.markDiscountUsed(null);
        verifyNoInteractions(quizResultRepository);
    }

    @Test
    @DisplayName("UC-010-TC-015 Marking used flags the unused perfect result and saves it")
    void markUsedFlagsAndSavesResult() {
        QuizResult result = new QuizResult(user(), 5, true, null);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.of(result));

        quizService.markDiscountUsed(USER_ID);

        assertTrue(result.isDiscountUsed());
        verify(quizResultRepository).save(result);
    }

    @Test
    @DisplayName("UC-010-TC-016 Marking used with no unused perfect result saves nothing")
    void markUsedDoesNothingWithoutResult() {
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        quizService.markDiscountUsed(USER_ID);

        verify(quizResultRepository, never()).save(any(QuizResult.class));
    }
}
