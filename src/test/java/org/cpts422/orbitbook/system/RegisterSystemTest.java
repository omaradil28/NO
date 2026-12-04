package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("system")
@DisplayName("UC-01 Register Customer Account")
class RegisterSystemTest extends SystemTestBase {

    @Nested
    @DisplayName("Main flow")
    class MainFlow {

        @Test
        @DisplayName("T1: valid registration redirects to the login page (BR-17, BR-18)")
        void validRegistrationRedirectsToLogin() {
            register(uniqueCustomer("Payload Team"), uniqueEmail(), "Passw0rd1");

            // Expected output of T1: account created, visitor sent to log in
            assertThat(page).hasURL(url("/login"));
        }
    }

    @Nested
    @DisplayName("Alternative flows")
    class AlternativeFlows {

        @Test
        @DisplayName("T2 (A1): weak password is rejected and no account is created (BR-18)")
        void weakPasswordIsRejected() {
            String email = uniqueEmail();
            register(uniqueCustomer("Weak Pw"), email, "abc");

            // Validation error shown, not redirected to login
            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
            assertThat(page).not().hasURL(url("/login"));

            // No account exists: the same email cannot log in
            login(email, "abc");
            assertThat(page).not().hasURL(url("/profile"));
        }

        @Test
        @DisplayName("T3 (A2): duplicate email is rejected and the first account still works (BR-17)")
        void duplicateEmailIsRejected() {
            String email = uniqueEmail();
            register(uniqueCustomer("First"), email, "Passw0rd1");
            register(uniqueCustomer("Second"), email, "Passw0rd2");

            assertThat(page.getByRole(AriaRole.ALERT)).isVisible();

            // The second registration must not have replaced the first account's password
            login(email, "Passw0rd1");
            assertThat(page).hasURL(url("/profile"));
        }
    }
}