package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-007 Pay Booking Balance (BR-08, BR-09, BR-15).
 * The browser cannot move a date, so the late-payment test (BR-09) changes the booking's
 * due date in the database first and then pays through the page.
 */
@Tag("system")
@DisplayName("UC-007 Pay booking balance")
class PayBalanceSystemTest extends SystemTestBase {

    @Autowired
    BookingRepository bookingRepository;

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

        @Test
        @DisplayName("UC-007-ST-005 paying after the due date cancels the booking and keeps the deposit (A3, BR-09)")
        void paymentAfterDueDate() {
            String customer = uniqueCustomer("Pay Late");
            Locator row = bookAndFindRow(customer, FALCON);
            String deposit = cell(row, COL_PAID).textContent().trim();
            LocalDate yesterday = LocalDate.now().minusDays(1);
            Booking booking = bookingRepository.findByCustomerName(customer).get(0);
            booking.setBalanceDueDate(yesterday);
            bookingRepository.save(booking);

            button(row, "Pay balance").click();

            assertThat(page.getByText("Balance was due " + yesterday
                    + ". The booking was cancelled and the deposit is kept.")).isVisible();
            assertThat(cell(row, COL_STATUS)).hasText("CANCELLED");
            assertThat(cell(row, COL_PAID)).hasText(deposit);
            assertThat(cell(row, COL_REFUND)).hasText("0.00");
        }
    }
}
