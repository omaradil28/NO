package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** System tests for UC-016 View and Filter Bookings. */
@Tag("system")
@DisplayName("UC-016 View and filter bookings")
class ViewBookingsSystemTest extends SystemTestBase {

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
