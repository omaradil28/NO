package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("system")
@DisplayName("UC-02 Log In and Log Out")
class LoginSystemTest extends SystemTestBase {

    private String registeredEmail;

    private void registerAccount() {
        registeredEmail = uniqueEmail();
        register(uniqueCustomer("Login User"), registeredEmail, "Passw0rd1");
    }

    @Nested
    @DisplayName("Main flow")
    class MainFlow {

        @Test
        @DisplayName("T1: valid credentials open the profile page (BR-19)")
        void validCredentialsOpenProfile() {
            registerAccount();
            login(registeredEmail, "Passw0rd1");

            assertThat(page).hasURL(url("/profile"));
        }

        @Test
        @DisplayName("T2: logging out ends the session (BR-19)")
        void logoutEndsSession() {
            registerAccount();
            login(registeredEmail, "Passw0rd1");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Log out")).first().click();

            // Expected output: the protected profile page is no longer reachable
            page.navigate(url("/profile"));
            assertThat(page).not().hasURL(url("/profile"));
        }
    }

    @Nested
    @DisplayName("Alternative flows")
    class AlternativeFlows {

        @Test
        @DisplayName("T3 (A1): wrong password stays on login with an error (BR-19)")
        void wrongPasswordShowsError() {
            registerAccount();
            login(registeredEmail, "WrongPass1");

            assertThat(page).hasURL(url("/login"));
            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
        }

        @Test
        @DisplayName("T4 (A1): unknown email shows the same error as a wrong password (BR-19)")
        void unknownEmailShowsSameErrorAsWrongPassword() {
            registerAccount();
            login(registeredEmail, "WrongPass1");
            String wrongPasswordMessage = page.getByRole(AriaRole.ALERT).textContent();

            login(uniqueEmail(), "Passw0rd1");

            // The message must not reveal whether the email or the password was wrong
            assertThat(page).hasURL(url("/login"));
            assertThat(page.getByRole(AriaRole.ALERT)).hasText(wrongPasswordMessage);
        }
    }
}