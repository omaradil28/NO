package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("system")
@DisplayName("UC-11 to UC-14 Launch Manifest Manager")
class ManagerSystemTest extends SystemTestBase {

    private static final String MANAGER_EMAIL = "manager@test.com";
    private static final String MANAGER_PASSWORD = "Passw0rd1";

    private void loginAsManager() {
        login(MANAGER_EMAIL, MANAGER_PASSWORD);
        page.navigate(url("/manifest"));
        assertThat(page).hasURL(url("/manifest"));
    }

    private Locator launchRow(String launchName) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(launchName));
    }

    private void openManifestOf(String launchName) {
        launchRow(launchName).getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Manage")).click();
    }

    @Nested
    @DisplayName("UC-11 Review Manifest Booking")
    class ReviewBooking {

        @Test
        @DisplayName("T1: confirming removes the booking from the awaiting-review list (BR-22)")
        void confirmRemovesFromAwaitingReview() {
            String customer = uniqueCustomer("Confirm Mgr");
            bookAndFindRow(customer, FALCON);
            loginAsManager();

            Locator pendingRow = bookingRow(customer);
            assertThat(pendingRow).isVisible();
            button(pendingRow, "Confirm").click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(bookingRow(customer)).hasCount(0); // no second decision possible
        }

        @Test
        @DisplayName("T2: denying removes the booking from the awaiting-review list (BR-22)")
        void denyRemovesFromAwaitingReview() {
            String customer = uniqueCustomer("Deny Mgr");
            bookAndFindRow(customer, FALCON);
            loginAsManager();

            button(bookingRow(customer), "Deny").click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }
    }

    @Nested
    @DisplayName("UC-12 Inspect Manifest and Bump Booking")
    class InspectAndBump {

        @Test
        @DisplayName("T1: manifest lists the active booking of the launch (BR-12, BR-21)")
        void manifestShowsActiveBooking() {
            String customer = uniqueCustomer("Manifest View");
            bookAndFindRow(customer, ELECTRON);
            loginAsManager();
            openManifestOf(ELECTRON);

            assertThat(page.getByRole(AriaRole.HEADING,
                    new Page.GetByRoleOptions().setName("Manifest: " + ELECTRON))).isVisible();
            assertThat(bookingRow(customer)).isVisible();
        }

        @Test
        @DisplayName("T2: bump cancels the most recent booking and removes it from the manifest (BR-23)")
        void bumpRemovesMostRecentBooking() {
            String customer = uniqueCustomer("Bump Mgr");
            bookAndFindRow(customer, FALCON); // newest booking, so it is the one bumped
            loginAsManager();
            openManifestOf(FALCON);
            assertThat(bookingRow(customer)).isVisible();

            page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Bump lowest-priority booking")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(bookingRow(customer)).hasCount(0);
        }
    }

    @Nested
    @DisplayName("UC-13 Delay Launch")
    class DelayLaunch {

        @Test
        @DisplayName("T1: a valid delay is added and the launch is marked delayed (BR-24)")
        void validDelayIsApplied() {
            loginAsManager();
            openManifestOf(ELECTRON);

            page.getByLabel("Delay by").fill("5");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delay launch")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(page.getByText("DELAYED").first()).isVisible();
        }

        @Test
        @DisplayName("T2 (A2): a delay above 365 days is rejected (BR-24)")
        void delayAboveLimitIsRejected() {
            loginAsManager();
            openManifestOf(FALCON);

            // The browser's max=365 would stop the submit, so remove it to test the server-side rule
            page.getByLabel("Delay by").evaluate("e => e.removeAttribute('max')");
            page.getByLabel("Delay by").fill("366");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delay launch")).click();

            // Expected output of T2: the server refuses the delay and says why
            assertThat(page.getByText("A delay must be between 1 and 365 days.")).isVisible();
        }
    }

    @Nested
    @DisplayName("UC-14 Scrub Launch")
    class ScrubLaunch {

        @Test
        @DisplayName("T1: confirming the dialog scrubs the launch (BR-24)")
        void scrubMarksLaunchScrubbed() {
            loginAsManager();
            openManifestOf(DELAYED); // see note: shared with UC-09 tests

            page.onceDialog(dialog -> dialog.accept());
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Scrub launch")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(page.getByText("SCRUBBED").first()).isVisible();
        }
    }
}
