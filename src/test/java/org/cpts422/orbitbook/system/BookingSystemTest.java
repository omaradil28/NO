package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-006 Create Payload Booking (BR-08, BR-12, BR-13, BR-15) and
 * UC-016 View and Filter Bookings.
 */
@Tag("system")
@DisplayName("UC-006 Create payload booking and UC-016 View and filter bookings")
class BookingSystemTest extends SystemTestBase {

    private static final String PAST = "Falcon Rideshare 9";   // launched 120 days ago

    private void checkBox(String label) {
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName(label)).check();
    }

    @Nested
    @DisplayName("UC-006 Booking is created")
    class BookingIsCreated {

        @Test
        @DisplayName("UC-006-ST-001 valid booking is pending with a 20% deposit and a balance due date (BR-08)")
        void validBooking() {
            String customer = uniqueCustomer("Valid Booking");

            book(customer, FALCON, "10", 1, "LEO");

            assertThat(page.getByText("Booking created. 20% deposit charged.")).isVisible();
            Locator row = bookingRow(customer);
            double total = afterDiscounts(100_000, false, false);
            assertThat(cell(row, COL_LAUNCH)).hasText(FALCON);
            assertThat(cell(row, COL_TOTAL)).hasText(money(total));
            assertThat(cell(row, COL_PAID)).hasText(money(Math.round(total * 0.20 * 100) / 100.0));
            // the balance is due 90 days before launch, and Falcon Rideshare 12 launches in 200 days
            assertThat(cell(row, COL_BALANCE_DUE)).hasText(LocalDate.now().plusDays(110).toString());
            assertThat(cell(row, COL_STATUS)).hasText("PENDING");
            assertThat(cell(row, COL_COMPLIANCE)).hasText("NOT_REQUIRED");
        }

        @Test
        @DisplayName("UC-006-ST-002 export-controlled payload starts a compliance review with a deadline (BR-15)")
        void exportControlledStartsComplianceReview() {
            String customer = uniqueCustomer("Export Controlled");
            openBookings();
            fillBookingForm(customer, FALCON, "1", 1, "LEO");
            checkBox("Payload is export-controlled");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();

            Locator row = bookingRow(customer);
            assertThat(cell(row, COL_COMPLIANCE)).hasText("PENDING");
            assertThat(cell(row, COL_DEADLINE)).not().isEmpty();
        }

        @Test
        @DisplayName("UC-006-ST-003 hazardous payload starts a compliance review with a deadline (BR-15)")
        void hazardousPayloadStartsComplianceReview() {
            String customer = uniqueCustomer("Hazardous");
            openBookings();
            fillBookingForm(customer, FALCON, "1", 1, "LEO");
            checkBox("Payload contains hazardous material");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();

            Locator row = bookingRow(customer);
            assertThat(cell(row, COL_COMPLIANCE)).hasText("PENDING");
            assertThat(cell(row, COL_DEADLINE)).not().isEmpty();
        }

        @Test
        @DisplayName("UC-006-ST-004 launch inside 90 days has its balance due today (BR-08)")
        void balanceDueTodayWhenLaunchIsClose() {
            String customer = uniqueCustomer("Close Launch");

            book(customer, DELAYED, "1", 1, "LEO");   // launches in 45 days

            assertThat(cell(bookingRow(customer), COL_BALANCE_DUE)).hasText(LocalDate.now().toString());
        }
    }

    @Nested
    @DisplayName("UC-006 Booking is refused")
    class BookingIsRefused {

        @Test
        @DisplayName("UC-006-ST-005 scrubbed launch cannot be booked (A1, BR-13)")
        void scrubbedLaunchRefused() {
            String customer = uniqueCustomer("Scrubbed Launch");

            book(customer, SCRUBBED, "1", 1, "LEO");

            assertThat(page.getByText("This launch has been scrubbed")).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }

        @Test
        @DisplayName("UC-006-ST-006 launch that already left cannot be booked (A1, BR-13)")
        void pastLaunchRefused() {
            String customer = uniqueCustomer("Past Launch");

            book(customer, PAST, "1", 1, "LEO");

            assertThat(page.getByText("This launch is no longer taking bookings")).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }

        @Test
        @DisplayName("UC-006-ST-007 payload heavier than the launch can carry is declined (A2, BR-12)")
        void overCapacityDeclined() {
            String customer = uniqueCustomer("Too Heavy");

            book(customer, FALCON, "501", 1, "LEO");   // Falcon Rideshare 12 carries at most 500 kg

            assertThat(page.getByText(Pattern.compile(
                    "Booking declined: only .* kg of capacity left on Falcon Rideshare 12"))).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }

        @Test
        @DisplayName("UC-006-ST-008 booking with a size below 1U is refused and not saved (A3, BR-02)")
        void invalidSizeIsNotBooked() {
            String customer = uniqueCustomer("Bad Size");
            openBookings();
            // The browser would stop a size of 0, so its limit is removed to check the server's own rule.
            page.getByRole(AriaRole.SPINBUTTON, new Page.GetByRoleOptions().setName("Size (U):"))
                    .evaluate("input => input.removeAttribute('min')");
            fillBookingForm(customer, FALCON, "1", 0, "LEO");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();

            assertThat(page.getByText("Payload size must be at least 1U")).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }
    }

    @Nested
    @DisplayName("UC-016 Bookings are listed and filtered")
    class BookingsAreFiltered {

        private void filterBy(String customer) {
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Filter by customer:")).fill(customer);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Filter")).click();
        }

        @Test
        @DisplayName("UC-016-ST-001 filter shows only the named customer's bookings")
        void filterShowsOnlyThatCustomer() {
            String wanted = uniqueCustomer("Wanted");
            String other = uniqueCustomer("Other");
            bookAndFindRow(wanted, FALCON);
            bookAndFindRow(other, FALCON);

            openBookings();
            filterBy(wanted);

            assertThat(bookingRow(wanted)).hasCount(1);
            assertThat(bookingRow(other)).hasCount(0);
        }

        @Test
        @DisplayName("UC-016-ST-002 blank filter shows all bookings, including seeded ones (A1)")
        void blankFilterShowsEverything() {
            String customer = uniqueCustomer("Everyone");
            bookAndFindRow(customer, FALCON);

            openBookings();
            filterBy("");

            assertThat(bookingRow(customer)).hasCount(1);
            assertThat(bookingRow("Maxar").first()).isVisible();
        }

        @Test
        @DisplayName("UC-016-ST-003 filter with no match shows no bookings (A2)")
        void filterWithNoMatchShowsNothing() {
            openBookings();
            filterBy("Nobody With This Name");

            assertThat(bookingRow("Maxar")).hasCount(0);
            assertThat(bookingRow("PENDING")).hasCount(0);   // no booking row of any status is left
            assertThat(bookingRow("COMPLETED")).hasCount(0);
        }
    }
}
