package org.cpts422.orbitbook.services;

import java.util.List;

/** BR9: a perfect score on the Apollo timeline quiz earns a one-time 5% discount. */
public interface QuizService {

    /** The events to put in order, in the (scrambled) order they are shown. */
    List<String> getEventsToOrder();

    /** Scores the answers (1 = happened first) and returns how many events are in the right place. */
    int submitAnswers(Long userId, List<Integer> positions);

    /** True when the account has a perfect score whose discount is not spent yet. */
    boolean hasUnusedDiscount(Long userId);

    /** Spends the account's one-time discount. Does nothing when there is none to spend. */
    void markDiscountUsed(Long userId);

    int getEventCount();
}
