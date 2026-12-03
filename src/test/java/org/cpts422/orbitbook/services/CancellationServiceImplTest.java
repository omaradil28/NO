package org.cpts422.orbitbook.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for CancellationServiceImpl (UC-008 Cancel Booking, BR-10, BR-11, BR-14).
 * It has no dependencies, so there is nothing to mock.
 */
class CancellationServiceImplTest {

    private static final double DELTA = 0.001;

    private final CancellationServiceImpl cancellationService = new CancellationServiceImpl();

    // ---------- getCancellationFeeRate (BR-10) ----------

    @ParameterizedTest(name = "UC-008-TC-001 {0} days before launch -> fee rate {1}")
    @CsvSource({
            "0,   0.90",
            "29,  0.90",
            "30,  0.60",
            "89,  0.60",
            "90,  0.30",
            "179, 0.30",
            "180, 0.10",
            "400, 0.10"
    })
    void feeRateBoundaries(long daysBeforeLaunch, double expectedRate) {
        assertEquals(expectedRate, cancellationService.getCancellationFeeRate(daysBeforeLaunch), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-002 Cancelling after the launch date is rejected")
    void feeRateRejectsNegativeDays() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> cancellationService.getCancellationFeeRate(-1));
        assertEquals("Cannot cancel a booking after the launch date", e.getMessage());
    }

    // ---------- calculateRefund (BR-11, BR-14) ----------

    @Test
    @DisplayName("UC-008-TC-003 Delay over 14 days refunds everything paid")
    void longDelayRefundsAllPaid() {
        assertEquals(40_000.0, cancellationService.calculateRefund(100_000, 40_000, 5, 15), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-004 Delay of exactly 14 days is not a full refund")
    void delayOfFourteenDaysDoesNotQualify() {
        // paid 100,000, 10 days out: fee 90,000 kept, refund 10,000
        assertEquals(10_000.0, cancellationService.calculateRefund(100_000, 100_000, 10, 14), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-005 The 20% deposit is kept when it is larger than the fee")
    void depositKeptWhenLargerThanFee() {
        // 200 days out: fee 10% = 10,000; deposit 20,000 is kept; refund 80,000
        assertEquals(80_000.0, cancellationService.calculateRefund(100_000, 100_000, 200, 0), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-006 The fee is kept when it is larger than the deposit")
    void feeKeptWhenLargerThanDeposit() {
        // 60 days out: fee 60% = 60,000; refund 40,000
        assertEquals(40_000.0, cancellationService.calculateRefund(100_000, 100_000, 60, 0), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-007 Refund is floored at zero when only a small amount was paid")
    void refundFlooredAtZero() {
        // paid 10,000 (less than the 20,000 deposit): would be -10,000, so 0
        assertEquals(0.0, cancellationService.calculateRefund(100_000, 10_000, 100, 0), DELTA);
    }

    @Test
    @DisplayName("UC-008-TC-008 Refund is rounded to cents")
    void refundRoundedToCents() {
        // paid 1000.555, total 1000, 200 days: fee 100.0555, deposit 200 kept, refund 800.555 -> 800.56 or 800.55
        double refund = cancellationService.calculateRefund(1000, 1000.555, 200, 0);
        assertEquals(Math.round(refund * 100) / 100.0, refund, 0.0);
        assertEquals(800.555, refund, 0.006);
    }

    @Test
    @DisplayName("UC-008-TC-009 Invalid days before launch is rejected when no long delay applies")
    void refundRejectsNegativeDays() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> cancellationService.calculateRefund(100_000, 100_000, -3, 0));
        assertEquals("Cannot cancel a booking after the launch date", e.getMessage());
    }

    @Test
    @DisplayName("UC-008-TC-010 A long delay refunds in full even after the launch date")
    void longDelayIgnoresNegativeDays() {
        assertEquals(20_000.0, cancellationService.calculateRefund(100_000, 20_000, -3, 30), DELTA);
    }
}
