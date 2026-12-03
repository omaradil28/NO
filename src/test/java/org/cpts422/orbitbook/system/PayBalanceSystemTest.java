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
 * System tests for UC-007 Pay Booking Balance (BR-08, BR-09, BR-15).
 * BR-09 (paying after the due date cancels the booking) needs a date in the past, which a
 * browser test cannot set, so that rule is covered by BookingServiceImplTest (UC-007-TC-003).
 */
@Tag("system")
@DisplayName("UC-007 Pay booking balance")
class PayBalanceSystemTest extends SystemTestBase {

    @Nested
    @DisplayName("Balance is paid")
    class BalanceIsPaid {

        @Test
        @DisplayName("UC-007-ST-001 paying a pending booking marks it PAID and pays the full price")
        void payPendingBooking() {
            String customer = uniqueCustomer("Pay Balance");
            Locator row = bookAndFindRow(customer, FALCON);
            assertThat(cell(row, COL_STATUS)).hasText("PENDING");

            button(row, "Pay balance").click();

            assertThat(page.getByText("Balance paid.")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("PAID");
            assertThat(cell(row, COL_PAID)).hasText(cell(row, COL_TOTAL).textContent().trim());
        }

        @Test
        @DisplayName("UC-007-ST-002 balance due today can still be paid on the due date (BR-08)")
        void payOnDueDate() {
            String customer = uniqueCustomer("Pay Due Today");
            Locator row = bookAndFindRow(customer, DELAYED);   // launch is inside 90 days, so due today

            button(row, "Pay balance").click();

            assertThat(page.getByText("Balance paid.")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("PAID");
        }
    }

    @Nested
    @DisplayName("Payment is refused")
    class PaymentIsRefused {

        @Test
        @DisplayName("UC-007-ST-003 an already paid booking has no balance to pay (A1)")
        void alreadyPaidBooking() {
            String customer = uniqueCustomer("Pay Twice");
            Locator row = bookAndFindRow(customer, FALCON);
            button(row, "Pay balance").click();
            assertThat(page.getByText("Balance paid.")).isVisible();

            button(row, "Pay balance").click();

            assertThat(page.getByText("Only pending bookings have a balance to pay")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("PAID");
        }

        @Test
        @DisplayName("UC-007-ST-004 balance cannot be paid while compliance review is pending (A2, BR-15)")
        void compliancePending() {
            String customer = uniqueCustomer("Pay Compliance");
            openBookings();
            fillBookingForm(customer, FALCON, "1", 1, "LEO");
            page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Payload is export-controlled")).check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();
            Locator row = bookingRow(customer);
            assertThat(cell(row, COL_COMPLIANCE)).hasText("PENDING");

            button(row, "Pay balance").click();

            assertThat(page.getByText("Compliance review must be approved before the balance can be paid")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("PENDING");
        }
    }
}
