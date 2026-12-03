package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-010 Take Apollo Timeline Quiz and the one-time 5% quiz discount (BR-05).
 * Every test registers its own new customer account, because the discount belongs to the account.
 */
@Tag("system")
@DisplayName("UC-010 Take Apollo timeline quiz")
class QuizSystemTest extends SystemTestBase {

    /** The real order of the events (test data from the specification): event -> position. */
    private static final Map<String, String> CORRECT_POSITION = new LinkedHashMap<>();

    static {
        CORRECT_POSITION.put("Cabin fire during a launch rehearsal", "1");
        CORRECT_POSITION.put("First crewed flight around the Moon", "2");
        CORRECT_POSITION.put("First Moon landing", "3");
        CORRECT_POSITION.put("Oxygen tank failure on the way to the Moon", "4");
        CORRECT_POSITION.put("Last crewed Moon landing", "5");
    }

    private void openQuizFromNavigation() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Quiz").setExact(true)).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Apollo launch timeline quiz")))
                .isVisible();
    }

    private void answerCorrectlyAndSubmit() {
        CORRECT_POSITION.forEach((event, position) ->
                page.getByLabel("Position of: " + event, new Page.GetByLabelOptions().setExact(true))
                        .selectOption(position));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit answers")).click();
    }

    private void takePerfectQuiz() {
        openQuizFromNavigation();
        answerCorrectlyAndSubmit();
        assertThat(page.getByText("Perfect score!")).isVisible();
    }

    @Nested
    @DisplayName("Quiz is scored")
    class QuizIsScored {

        @Test
        @DisplayName("UC-010-ST-001 all five events in the right order is a perfect score (BR-05)")
        void perfectScore() {
            registerAndLogin();

            takePerfectQuiz();

            assertThat(page.getByText("You placed 5 of 5 events correctly.")).isVisible();
            assertThat(page.getByText("You earned 5% off your next booking.")).isVisible();
        }

        @Test
        @DisplayName("UC-010-ST-002 a wrong order shows the score and earns no discount (BR-05)")
        void wrongOrderEarnsNoDiscount() {
            String account = registerAndLogin();
            openQuizFromNavigation();

            // every answer is left on position 1, so only the first event is in the right place
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit answers")).click();

            assertThat(page.getByText("You placed 1 of 5 events correctly.")).isVisible();
            assertThat(page.getByText("You need all of them right to earn the discount.")).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Try again"))).isVisible();

            requestQuote(account, FALCON, "100", 1, "LEO");
            assertThat(page.getByText("Quote for " + account + ": $" + money(afterDiscounts(1_000_000, false, false))))
                    .isVisible();
        }
    }

    @Nested
    @DisplayName("Quiz needs a logged-in user")
    class QuizNeedsLogin {

        @Test
        @DisplayName("UC-010-ST-003 visitor who is not logged in is sent to the login page (A1)")
        void visitorIsRedirectedToLogin() {
            page.navigate(url("/quiz"));

            // On a first visit the browser has no cookie yet, so Tomcat may add ";jsessionid=..."
            // to the redirect address. The path itself still has to be /login.
            // Playwright runs this as a JavaScript regex, so Java's Pattern.quote cannot be used here.
            assertThat(page).hasURL(Pattern.compile("^" + url("/login") + "(;jsessionid=\\w+)?$"));
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Log in"))).isVisible();
        }
    }

    @Nested
    @DisplayName("Discount is used once")
    class DiscountIsUsedOnce {

        @Test
        @DisplayName("UC-010-ST-004 a perfect score takes 5% off the next quote and the quiz page says so (BR-05)")
        void perfectScoreDiscountsQuote() {
            String account = registerAndLogin();
            takePerfectQuiz();

            page.navigate(url("/quiz"));
            assertThat(page.getByText("You already have an unused 5% discount.")).isVisible();

            requestQuote(account, FALCON, "100", 1, "LEO");
            assertThat(page.getByText("Quote for " + account + ": $" + money(afterDiscounts(1_000_000, false, true))))
                    .isVisible();
        }

        @Test
        @DisplayName("UC-010-ST-005 booking spends the discount: next quote is full price and the quiz cannot be retaken (BR-05)")
        void bookingSpendsTheDiscount() {
            String account = registerAndLogin();
            takePerfectQuiz();

            book(account, FALCON, "10", 1, "LEO");
            assertThat(page.getByText("Booking created. 20% deposit charged.")).isVisible();
            assertThat(cell(bookingRow(account), COL_TOTAL))
                    .hasText(money(afterDiscounts(100_000, false, true)));

            requestQuote(account, FALCON, "10", 1, "LEO");
            assertThat(page.getByText("Quote for " + account + ": $" + money(afterDiscounts(100_000, false, false))))
                    .isVisible();

            page.navigate(url("/quiz"));
            assertThat(page.getByText("You already have an unused 5% discount.")).hasCount(0);
            answerCorrectlyAndSubmit();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Cannot complete that action")))
                    .isVisible();
            assertThat(page.getByText("You already used your quiz discount. It can be used once per account.")).isVisible();
        }
    }

    @Nested
    @DisplayName("Submission is refused")
    class SubmissionIsRefused {

        @Test
        @DisplayName("UC-010-ST-006 submission with an unanswered event is refused and earns nothing (A2)")
        void missingAnswerIsRefused() {
            registerAndLogin();
            openQuizFromNavigation();
            // The page always sends all five answers, so one list is removed to leave an event unanswered.
            page.getByLabel("Position of: First Moon landing", new Page.GetByLabelOptions().setExact(true))
                    .evaluate("select => select.remove()");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit answers")).click();

            assertThat(page.getByText("Please give a position for every event.")).isVisible();
            page.navigate(url("/quiz"));
            assertThat(page.getByText("You already have an unused 5% discount.")).hasCount(0);
        }
    }

    @Nested
    @DisplayName("Discounts are combined")
    class DiscountsAreCombined {

        @Test
        @DisplayName("UC-010-ST-007 loyalty and quiz discounts are applied one after another (BR-04, BR-05, BR-07)")
        void loyaltyAndQuizDiscountsStack() {
            registerAndLogin();
            takePerfectQuiz();

            // "Maxar" has three completed launches (loyalty) and the logged-in account holds the quiz discount.
            requestQuote("Maxar", FALCON, "100", 1, "LEO");

            // 1,000,000 less 15%, then less 5% of what is left, is 807,500 (before any Friday discount)
            assertThat(page.getByText("Quote for Maxar: $" + money(afterDiscounts(1_000_000, true, true))))
                    .isVisible();
        }
    }
}
