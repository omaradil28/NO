package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-008 Cancel Booking (BR-10, BR-11, BR-14).
 * Every booking is 1 kg, 1U, LEO, so its price before discounts is 10,000 and the 20% deposit
 * is 2,000. Refund = amount paid - the larger of (fee rate x amount paid) and the deposit.
 * Fee rate is 10% at 180+ days, 30% at 90-179 days (BR-10).
 */
@Tag("system")
@DisplayName("UC-008 Cancel booking")
class CancelBookingSystemTest extends SystemTestBase {

    private static final double PRICE = 10_000;

    private static double total() {
        return afterDiscounts(PRICE, false, false);
    }

    private static double round(double amount) {
        return Math.round(amount * 100) / 100.0;
    }

    @Nested
    @DisplayName("Booking is cancelled")
    class BookingIsCancelled {

        @Test
        @DisplayName("UC-008-ST-001 cancelling with only the deposit paid refunds nothing (BR-11)")
        void depositOnlyRefundsNothing() {
            String customer = uniqueCustomer("Cancel Deposit");
            Locator row = bookAndFindRow(customer, FALCON);

            button(row, "Cancel").click();

            assertThat(page.getByText("Booking cancelled.")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_REFUND)).hasText("0.00");
        }

        @Test
        @DisplayName("UC-008-ST-002 paid in full, 180+ days out: the 20% deposit is kept, 80% comes back (BR-10, BR-11)")
        void paidInFullFarOut() {
            String customer = uniqueCustomer("Cancel Far Out");
            Locator row = bookAndFindRow(customer, FALCON);   // launches in 200 days: 10% fee, below the deposit
            button(row, "Pay balance").click();
            assertThat(cell(row, COL_STATUS)).hasText("PAID");

            button(row, "Cancel").click();

            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_REFUND)).hasText(money(round(total() * 0.80)));
        }

        @Test
        @DisplayName("UC-008-ST-003 paid in full, 90-179 days out: 30% fee, 70% comes back (BR-10)")
        void paidInFullMidRange() {
            String customer = uniqueCustomer("Cancel Mid Range");
            Locator row = bookAndFindRow(customer, ELECTRON);   // launches in 100 days: 30% fee
            button(row, "Pay balance").click();
            assertThat(cell(row, COL_STATUS)).hasText("PAID");

            button(row, "Cancel").click();

            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_REFUND)).hasText(money(round(total() * 0.70)));
        }

        @Test
        @DisplayName("UC-008-ST-004 launch delayed more than 14 days: everything paid is refunded (BR-14)")
        void longDelayRefundsEverythingPaid() {
            String customer = uniqueCustomer("Cancel Delayed");
            Locator row = bookAndFindRow(customer, DELAYED);   // Transporter 15 is delayed 21 days

            button(row, "Cancel").click();

            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_REFUND)).hasText(money(round(total() * 0.20)));   // the deposit
        }

        @Test
        @DisplayName("UC-008-ST-005 cancelling a booking in compliance review cancels the review too")
        void cancelEndsPendingComplianceReview() {
            String customer = uniqueCustomer("Cancel Compliance");
            openBookings();
            fillBookingForm(customer, FALCON, "1", 1, "LEO");
            page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Payload is export-controlled")).check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();
            Locator row = bookingRow(customer);
            assertThat(cell(row, COL_COMPLIANCE)).hasText("PENDING");

            button(row, "Cancel").click();

            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_COMPLIANCE)).hasText("CANCELLED");
            assertThat(cell(row, COL_DEADLINE)).isEmpty();
        }
    }

    @Nested
    @DisplayName("Cancellation is refused")
    class CancellationIsRefused {

        @Test
        @DisplayName("UC-008-ST-006 a cancelled booking cannot be cancelled again (A1)")
        void cannotCancelTwice() {
            String customer = uniqueCustomer("Cancel Twice");
            Locator row = bookAndFindRow(customer, FALCON);
            button(row, "Cancel").click();
            assertThat(page.getByText("Booking cancelled.")).isVisible();

            button(row, "Cancel").click();

            assertThat(page.getByText("This booking can no longer be cancelled")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
        }
    }
}
