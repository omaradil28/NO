package org.cpts422.orbitbook.system;

import com.microsoft.playwright.options.FormData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests for UC-005 Request Booking Quote (BR-01 to BR-07), driven through the Bookings page.
 * Prices are written out before discounts (100 kg is 100 x 10,000); afterDiscounts() adds only
 * the discounts that apply today, because BR-06 gives 2% off on Fridays.
 */
@Tag("system")
@DisplayName("UC-005 Request booking quote")
class QuoteSystemTest extends SystemTestBase {

    private void assertQuoteShown(String customer, double expectedTotal) {
        assertThat(page.getByText("Quote for " + customer + ": $" + money(expectedTotal))).isVisible();
    }

    @Nested
    @DisplayName("Quote is shown")
    class QuoteIsShown {

        @Test
        @DisplayName("UC-005-ST-001 100 kg, 1U, LEO costs 1,000,000 (BR-01, BR-02, BR-03)")
        void plainLeoQuote() {
            String customer = uniqueCustomer("Plain Quote");

            requestQuote(customer, FALCON, "100", 1, "LEO");

            assertQuoteShown(customer, afterDiscounts(1_000_000, false, false));
        }

        @Test
        @DisplayName("UC-005-ST-002 size surcharge and GTO multiplier are added (BR-02, BR-03)")
        void sizeSurchargeAndGtoMultiplier() {
            String customer = uniqueCustomer("Gto Quote");

            requestQuote(customer, FALCON, "100", 2, "GTO");

            // (1,000,000 + 15% of 1,000,000 for the second unit) x 1.5 for GTO
            assertQuoteShown(customer, afterDiscounts(1_725_000, false, false));
        }

        @Test
        @DisplayName("UC-005-ST-003 mass is rounded up to whole kilograms (BR-01)")
        void massIsRoundedUp() {
            String customer = uniqueCustomer("Rounded Quote");

            requestQuote(customer, FALCON, "100.2", 1, "LEO");

            // 100.2 kg is billed as 101 kg
            assertQuoteShown(customer, afterDiscounts(1_010_000, false, false));
        }

        @Test
        @DisplayName("UC-005-ST-004 customer with 3 completed launches gets the 15% loyalty discount (BR-04)")
        void loyaltyDiscountForMaxar() {
            // InitialSetup gives "Maxar" three completed bookings.
            requestQuote("Maxar", FALCON, "100", 1, "LEO");

            assertQuoteShown("Maxar", afterDiscounts(1_000_000, true, false));
        }

        @Test
        @DisplayName("UC-005-ST-005 a quote does not create a booking")
        void quoteCreatesNoBooking() {
            String customer = uniqueCustomer("No Booking");

            requestQuote(customer, FALCON, "10", 1, "LEO");

            assertQuoteShown(customer, afterDiscounts(100_000, false, false));
            assertThat(bookingRow(customer)).hasCount(0);
        }
    }

    @Nested
    @DisplayName("Quote is rejected (the server rejects these even though the browser form would stop some first)")
    class QuoteIsRejected {

        private void postQuote(String customer, String mass, String size, String orbit) {
            postForm("/bookings/quote", FormData.create()
                    .set("customerName", customer)
                    .set("massKg", mass)
                    .set("sizeUnits", size)
                    .set("orbit", orbit));
            openBookings();
        }

        @Test
        @DisplayName("UC-005-ST-006 zero mass is rejected (A1, BR-01)")
        void zeroMassRejected() {
            postQuote(uniqueCustomer("Zero Mass"), "0", "1", "LEO");

            assertThat(page.getByText("Payload mass must be greater than 0 kg")).isVisible();
        }

        @Test
        @DisplayName("UC-005-ST-007 size below 1U is rejected (A1, BR-02)")
        void sizeBelowOneUnitRejected() {
            postQuote(uniqueCustomer("Zero Size"), "10", "0", "LEO");

            assertThat(page.getByText("Payload size must be at least 1U")).isVisible();
        }

        @Test
        @DisplayName("UC-005-ST-008 unknown orbit is rejected and named (A2, BR-03)")
        void unknownOrbitRejected() {
            postQuote(uniqueCustomer("Bad Orbit"), "10", "1", "MARS");

            assertThat(page.getByText("Unknown orbit: MARS")).isVisible();
        }
    }
}
