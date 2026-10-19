package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.QuizResult;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.repositories.QuizResultRepository;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class QuizServiceImpl implements QuizService {

    /** The events in the order they really happened. */
    private static final List<String> EVENTS_IN_ORDER = List.of(
            "Cabin fire during a launch rehearsal",
            "First crewed flight around the Moon",
            "First Moon landing",
            "Oxygen tank failure on the way to the Moon",
            "Last crewed Moon landing");

    /** The order the events are shown to the customer (not the correct order). */
    private static final List<String> EVENTS_SHOWN = List.of(
            EVENTS_IN_ORDER.get(2), EVENTS_IN_ORDER.get(4), EVENTS_IN_ORDER.get(0),
            EVENTS_IN_ORDER.get(3), EVENTS_IN_ORDER.get(1));

    private final QuizResultRepository quizResultRepository;
    private final UserRepository userRepository;

    public QuizServiceImpl(QuizResultRepository quizResultRepository, UserRepository userRepository) {
        this.quizResultRepository = quizResultRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<String> getEventsToOrder() {
        return EVENTS_SHOWN;
    }

    @Override
    public int getEventCount() {
        return EVENTS_IN_ORDER.size();
    }

    @Override
    public int submitAnswers(Long userId, List<Integer> positions) {
        User user = findUser(userId);
        checkDiscountNotSpent(userId);
        checkAllEventsAnswered(positions);
        int score = countCorrect(positions);
        if (!hasUnusedDiscount(userId)) {
            quizResultRepository.save(new QuizResult(user, score, score == getEventCount(), LocalDate.now()));
        }
        return score;
    }

    @Override
    public boolean hasUnusedDiscount(Long userId) {
        if (userId == null) {
            return false;
        }
        return quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(userId).isPresent();
    }

    @Override
    public void markDiscountUsed(Long userId) {
        if (userId == null) {
            return;
        }
        quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(userId).ifPresent(result -> {
            result.setDiscountUsed(true);
            quizResultRepository.save(result);
        });
    }

    private int countCorrect(List<Integer> positions) {
        int correct = 0;
        for (int i = 0; i < EVENTS_SHOWN.size(); i++) {
            int truePosition = EVENTS_IN_ORDER.indexOf(EVENTS_SHOWN.get(i)) + 1;
            if (positions.get(i) != null && positions.get(i) == truePosition) {
                correct++;
            }
        }
        return correct;
    }

    private void checkAllEventsAnswered(List<Integer> positions) {
        if (positions == null || positions.size() != getEventCount()) {
            throw new RuleViolationException("Please give a position for every event.");
        }
    }

    // BR9: each account can use the quiz discount only once
    private void checkDiscountNotSpent(Long userId) {
        if (quizResultRepository.existsByUserIdAndDiscountUsedTrue(userId)) {
            throw new RuleViolationException("You already used your quiz discount. It can be used once per account.");
        }
    }

    private User findUser(Long userId) {
        if (userId == null) {
            throw new RuleViolationException("Please log in to take the quiz.");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuleViolationException("Please log in to take the quiz."));
    }
}
