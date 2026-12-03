package org.cpts422.orbitbook.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for PricingServiceImpl (UC-005 Request Booking Quote, BR-01 to BR-07).
 * PricingServiceImpl has no dependencies, so there is nothing to mock.
 */
class PricingServiceImplTest {

    private static final double DELTA = 0.001;
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private static final LocalDate FRIDAY = LocalDate.of(2026, 11, 13);

    private final PricingServiceImpl pricingService = new PricingServiceImpl();

    // ---------- calculateBasePrice (BR-01) ----------

    @Test
    @DisplayName("UC-005-TC-001 Base price rounds mass up to a whole kg")
    void basePriceRoundsMassUp() {
        assertEquals(1_010_000.0, pricingService.calculateBasePrice(100.2), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-002 Base price for an exact whole-kg mass")
    void basePriceForWholeMass() {
        assertEquals(100_000.0, pricingService.calculateBasePrice(10), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-003 Base price rejects zero mass")
    void basePriceRejectsZeroMass() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateBasePrice(0));
        assertEquals("Payload mass must be greater than 0 kg", e.getMessage());
    }

    @Test
    @DisplayName("UC-005-TC-004 Base price rejects negative mass")
    void basePriceRejectsNegativeMass() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateBasePrice(-5));
        assertEquals("Payload mass must be greater than 0 kg", e.getMessage());
    }

    // ---------- calculateSizeSurcharge (BR-02) ----------

    @Test
    @DisplayName("UC-005-TC-005 Size 1U has no surcharge")
    void surchargeIsZeroForOneUnit() {
        assertEquals(0.0, pricingService.calculateSizeSurcharge(1_000_000, 1), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-006 Each unit beyond the first adds 15% of base price")
    void surchargeAddsFifteenPercentPerExtraUnit() {
        assertEquals(300_000.0, pricingService.calculateSizeSurcharge(1_000_000, 3), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-007 Size below 1U is rejected")
    void surchargeRejectsSizeBelowOne() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateSizeSurcharge(1_000_000, 0));
        assertEquals("Payload size must be at least 1U", e.getMessage());
    }

    // ---------- getOrbitMultiplier (BR-03) ----------

    @Test
    @DisplayName("UC-005-TC-008 LEO multiplier is 1.0 (case-insensitive)")
    void leoMultiplier() {
        assertEquals(1.0, pricingService.getOrbitMultiplier("leo"), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-009 GTO multiplier is 1.5 (case-insensitive)")
    void gtoMultiplier() {
        assertEquals(1.5, pricingService.getOrbitMultiplier("GTO"), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-010 Unknown orbit is rejected")
    void unknownOrbitRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.getOrbitMultiplier("MARS"));
        assertEquals("Unknown orbit: MARS", e.getMessage());
    }

    @Test
    @DisplayName("UC-005-TC-011 Null orbit is rejected")
    void nullOrbitRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.getOrbitMultiplier(null));
        assertEquals("Target orbit is required", e.getMessage());
    }

    // ---------- applyDiscounts (BR-04, BR-05, BR-06, BR-07) ----------

    @Test
    @DisplayName("UC-005-TC-012 No discounts when nothing qualifies")
    void noDiscounts() {
        assertEquals(1000.0, pricingService.applyDiscounts(1000.0, 2, false, MONDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-013 Loyalty discount starts at 3 completed launches")
    void loyaltyDiscountAtThreeLaunches() {
        assertEquals(850.0, pricingService.applyDiscounts(1000.0, 3, false, MONDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-014 Quiz discount takes 5% off")
    void quizDiscount() {
        assertEquals(950.0, pricingService.applyDiscounts(1000.0, 0, true, MONDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-015 Friday booking takes 2% off")
    void fridayDiscount() {
        assertEquals(980.0, pricingService.applyDiscounts(1000.0, 0, false, FRIDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-016 A null booking date gets no Friday discount")
    void nullDateGetsNoFridayDiscount() {
        assertEquals(1000.0, pricingService.applyDiscounts(1000.0, 0, false, null), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-017 All three discounts are applied one after another")
    void allDiscountsApplySuccessively() {
        // 1000 * 0.85 * 0.95 * 0.98
        assertEquals(791.35, pricingService.applyDiscounts(1000.0, 5, true, FRIDAY), DELTA);
    }

    // ---------- calculateTotalPrice (BR-07 rounding) ----------

    @Test
    @DisplayName("UC-005-TC-018 Total price for a plain LEO booking")
    void totalPricePlainLeo() {
        assertEquals(1_000_000.0, pricingService.calculateTotalPrice(100, 1, "LEO", 0, false, MONDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-019 Total price with size surcharge, GTO and every discount")
    void totalPriceWithEverything() {
        // base 1,000,000 + 150,000 surcharge = 1,150,000; GTO 1,725,000; then 0.85 * 0.95 * 0.98
        assertEquals(1_365_078.75, pricingService.calculateTotalPrice(100, 2, "GTO", 3, true, FRIDAY), DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-020 Total price is rounded to cents")
    void totalPriceRoundedToCents() {
        // 0.85 * 1,010,000 = 858,500 (exact), then 0.95 gives 815,575; check the result has at most 2 decimals
        double total = pricingService.calculateTotalPrice(101, 1, "LEO", 3, true, MONDAY);
        assertEquals(Math.round(total * 100) / 100.0, total, 0.0);
        assertEquals(815_575.0, total, DELTA);
    }

    @Test
    @DisplayName("UC-005-TC-021 Total price propagates an invalid mass")
    void totalPriceRejectsInvalidMass() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateTotalPrice(0, 1, "LEO", 0, false, MONDAY));
        assertEquals("Payload mass must be greater than 0 kg", e.getMessage());
    }
}
