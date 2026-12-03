package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-009 Rebook After Launch Delay (BR-12, BR-13, BR-14).
 * Transporter 15 is the seeded launch that is delayed 21 days (more than the 14-day limit),
 * so bookings on it may be moved for free. Falcon Rideshare 12 is on schedule.
 */
@Tag("system")
@DisplayName("UC-009 Rebook after launch delay")
class RebookSystemTest extends SystemTestBase {

    private void rebookTo(Locator row, String newLaunch) {
        row.getByRole(AriaRole.COMBOBOX).selectOption(new SelectOption().setLabel(newLaunch));
        button(row, "Rebook").click();
    }

    @Nested
    @DisplayName("Booking is moved")
    class BookingIsMoved {

        @Test
        @DisplayName("UC-009-ST-001 booking on a long-delayed launch moves to another launch at no charge (BR-14)")
        void rebookFreeAfterLongDelay() {
            String customer = uniqueCustomer("Rebook Free");
            Locator row = bookAndFindRow(customer, DELAYED);
            String totalBefore = cell(row, COL_TOTAL).textContent().trim();
            String paidBefore = cell(row, COL_PAID).textContent().trim();

            rebookTo(row, ELECTRON);

            assertThat(page.getByText("Booking moved to the new launch at no charge.")).isVisible();
            assertThat(cell(row, COL_LAUNCH)).hasText(ELECTRON);
            assertThat(cell(row, COL_TOTAL)).hasText(totalBefore);
            assertThat(cell(row, COL_PAID)).hasText(paidBefore);
        }
    }

    @Nested
    @DisplayName("Rebooking is refused")
    class RebookingIsRefused {

        @Test
        @DisplayName("UC-009-ST-002 launch delayed 14 days or less gives no free rebooking (A1, BR-14)")
        void refusedWhenLaunchIsNotDelayed() {
            String customer = uniqueCustomer("Rebook On Time");
            Locator row = bookAndFindRow(customer, FALCON);   // on schedule, delay 0

            rebookTo(row, ELECTRON);

            assertThat(page.getByText("Free rebooking is only allowed when the launch is delayed more than 14 days"))
                    .isVisible();
            assertThat(cell(row, COL_LAUNCH)).hasText(FALCON);
        }

        @Test
        @DisplayName("UC-009-ST-003 scrubbed replacement launch is refused (A2, BR-13)")
        void refusedWhenReplacementIsScrubbed() {
            String customer = uniqueCustomer("Rebook Scrubbed");
            Locator row = bookAndFindRow(customer, DELAYED);

            rebookTo(row, SCRUBBED);

            assertThat(page.getByText("This launch has been scrubbed")).isVisible();
            assertThat(cell(row, COL_LAUNCH)).hasText(DELAYED);
        }

        @Test
        @DisplayName("UC-009-ST-004 replacement launch without enough capacity is refused (A3, BR-12)")
        void refusedWhenReplacementHasNoCapacity() {
            String customer = uniqueCustomer("Rebook Heavy");
            book(customer, DELAYED, "200", 1, "LEO");   // Transporter 15 carries 800 kg
            Locator row = bookingRow(customer);
            assertThat(row).isVisible();

            rebookTo(row, ELECTRON);                    // Electron Mission 7 carries only 150 kg

            assertThat(page.getByText(Pattern.compile(
                    "Booking declined: only .* kg of capacity left on Electron Mission 7"))).isVisible();
            assertThat(cell(row, COL_LAUNCH)).hasText(DELAYED);
        }
    }
}
