package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("system")
@DisplayName("UC-03 Edit Profile and Change Password")
class ProfileSystemTest extends SystemTestBase {

    private String email;

    /** Registers a fresh account and leaves the browser logged in on /profile. */
    private void freshLoggedInUser() {
        email = uniqueEmail();
        register(uniqueCustomer("Profile User"), email, "Passw0rd1");
        login(email, "Passw0rd1");
        assertThat(page).hasURL(url("/profile"));
    }

    private void changePassword(String current, String next) {
        page.getByLabel("Current password", new Page.GetByLabelOptions().setExact(true)).fill(current);
        page.getByLabel("New password", new Page.GetByLabelOptions().setExact(true)).fill(next);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Change password")).click();
    }

    private void logOut() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Log out")).first().click();
    }

    @Nested
    @DisplayName("Main flow")
    class MainFlow {

        @Test
        @DisplayName("T1: name and email are updated and shown again (BR-18, BR-20)")
        void updateNameAndEmail() {
            freshLoggedInUser();
            String newName = uniqueCustomer("Updated");
            String newEmail = uniqueEmail();

            page.getByLabel("Name", new Page.GetByLabelOptions().setExact(true)).fill(newName);
            page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(newEmail);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(page.getByLabel("Name", new Page.GetByLabelOptions().setExact(true))).hasValue(newName);
            assertThat(page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true))).hasValue(newEmail);
        }

        @Test
        @DisplayName("T2: after a password change only the new password logs in (BR-20)")
        void changePasswordThenLoginWithNewOnly() {
            freshLoggedInUser();
            changePassword("Passw0rd1", "Passw0rd2");
            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            logOut();

            login(email, "Passw0rd1");
            assertThat(page).hasURL(url("/login"));   // old password no longer works

            login(email, "Passw0rd2");
            assertThat(page).hasURL(url("/profile")); // new password works
        }
    }

    @Nested
    @DisplayName("Alternative flows")
    class AlternativeFlows {

        @Test
        @DisplayName("T3 (A1): email owned by another account is refused, profile unchanged (BR-17)")
        void emailOfAnotherAccountIsRefused() {
            String takenEmail = uniqueEmail();
            register(uniqueCustomer("Other"), takenEmail, "Passw0rd1");
            freshLoggedInUser();

            page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(takenEmail);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            page.reload();
            assertThat(page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true))).hasValue(email);
        }

        @Test
        @DisplayName("T4 (A2): wrong current password refuses the change (BR-20)")
        void wrongCurrentPasswordIsRefused() {
            freshLoggedInUser();
            changePassword("WrongPass1", "Passw0rd2");

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            logOut();
            login(email, "Passw0rd1");                // password is unchanged
            assertThat(page).hasURL(url("/profile"));
        }

        @Test
        @DisplayName("T5 (A3): weak new password is refused (BR-18, BR-20)")
        void weakNewPasswordIsRefused() {
            freshLoggedInUser();
            changePassword("Passw0rd1", "abc");

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            logOut();
            login(email, "Passw0rd1");
            assertThat(page).hasURL(url("/profile"));
        }
    }
}