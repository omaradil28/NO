package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the cancel (UC-08) and rebook (UC-09) methods of BookingServiceImpl.
 * Kept in their own class so each teammate edits a separate file.
 * The repositories and the collaborating services are mocked.
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceCancelRebookTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 12);
    private static final LocalDate LAUNCH_DATE = TODAY.plusDays(100);
    private static final Long BOOKING_ID = 11L;
    private static final Long NEW_LAUNCH_ID = 4L;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private LaunchRepository launchRepository;

    @Mock
    private PricingService pricingService;

    @Mock
    private CancellationService cancellationService;

    @Mock
    private QuizService quizService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Launch launch(LocalDate date, double maxMass, String status, int delayDays) {
        Launch launch = new Launch("Falcon Test", date, maxMass);
        launch.setStatus(status);
        launch.setDelayDays(delayDays);
        return launch;
    }

    private Booking booking(String status, Launch launch) {
        Booking booking = new Booking();
        booking.setStatus(status);
        booking.setLaunch(launch);
        booking.setTotalPrice(500_000);
        booking.setAmountPaid(100_000);
        booking.setMassKg(100);
        return booking;
    }

    // ---------- UC-08 Cancel booking ----------

    @Test
    @DisplayName("UC-08-TC-11 Cancelling stores the refund from the cancellation service and sets CANCELLED")
    void cancelStoresRefund() {
        Launch launch = launch(LAUNCH_DATE, 1000, "SCHEDULED", 0);
        Booking booking = booking("PENDING", launch);
        booking.setComplianceStatus(ComplianceStatus.NOT_REQUIRED);
        booking.setComplianceReviewDeadline(LocalDateTime.now().plusDays(3));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(cancellationService.calculateRefund(500_000, 100_000, 100, 0)).thenReturn(80_000.0);
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.cancelBooking(BOOKING_ID, TODAY);

        assertEquals("CANCELLED", result.getStatus());
        assertEquals(80_000.0, result.getRefundAmount(), 0.001);
        assertEquals(ComplianceStatus.NOT_REQUIRED, result.getComplianceStatus());
        assertNull(result.getComplianceReviewDeadline());
    }

    @Test
    @DisplayName("UC-08-TC-12 Cancelling a booking with compliance pending also cancels the compliance review")
    void cancelCancelsPendingCompliance() {
        Launch launch = launch(LAUNCH_DATE, 1000, "SCHEDULED", 0);
        Booking booking = booking("PAID", launch);
        booking.setComplianceStatus(ComplianceStatus.PENDING);
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(cancellationService.calculateRefund(500_000, 100_000, 100, 0)).thenReturn(0.0);
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.cancelBooking(BOOKING_ID, TODAY);

        assertEquals(ComplianceStatus.CANCELLED, result.getComplianceStatus());
    }

    @Test
    @DisplayName("UC-08-TC-13 Cancelling an already cancelled booking is rejected")
    void cancelRejectsCancelledBooking() {
        Booking booking = booking("CANCELLED", launch(LAUNCH_DATE, 1000, "SCHEDULED", 0));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking(BOOKING_ID, TODAY));
        assertEquals("This booking can no longer be cancelled", e.getMessage());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("UC-08-TC-14 Cancelling a completed booking is rejected")
    void cancelRejectsCompletedBooking() {
        Booking booking = booking("COMPLETED", launch(LAUNCH_DATE, 1000, "SCHEDULED", 0));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking(BOOKING_ID, TODAY));
        assertEquals("This booking can no longer be cancelled", e.getMessage());
    }

    @Test
    @DisplayName("UC-08-TC-15 Cancelling an unknown booking is rejected")
    void cancelRejectsUnknownBooking() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(BOOKING_ID, TODAY));
        assertEquals("Booking not found", e.getMessage());
    }

    // ---------- UC-09 Rebook after launch delay ----------

    @Test
    @DisplayName("UC-09-TC-01 A launch delayed more than 14 days can be rebooked for free")
    void rebookMovesBookingToNewLaunch() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 15));
        Launch newLaunch = launch(LAUNCH_DATE.plusDays(60), 1000, "SCHEDULED", 0);
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(launchRepository.findById(NEW_LAUNCH_ID)).thenReturn(Optional.of(newLaunch));
        when(bookingRepository.findByLaunch(newLaunch)).thenReturn(List.of());
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY);

        assertSame(newLaunch, result.getLaunch());
    }

    @Test
    @DisplayName("UC-09-TC-02 A delay of exactly 14 days does not qualify for free rebooking")
    void rebookRejectsDelayOfFourteenDays() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 14));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY));
        assertTrue(e.getMessage().contains("delayed more than 14 days"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("UC-09-TC-03 Rebooking to a launch that does not exist is rejected")
    void rebookRejectsUnknownNewLaunch() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 20));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(launchRepository.findById(NEW_LAUNCH_ID)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY));
        assertEquals("Launch not found", e.getMessage());
    }

    @Test
    @DisplayName("UC-09-TC-04 Rebooking to a scrubbed launch is rejected")
    void rebookRejectsScrubbedNewLaunch() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 20));
        Launch newLaunch = launch(LAUNCH_DATE.plusDays(60), 1000, "SCRUBBED", 0);
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(launchRepository.findById(NEW_LAUNCH_ID)).thenReturn(Optional.of(newLaunch));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY));
        assertEquals("This launch has been scrubbed", e.getMessage());
    }

    @Test
    @DisplayName("UC-09-TC-05 Rebooking to a launch that is not in the future is rejected")
    void rebookRejectsPastNewLaunch() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 20));
        Launch newLaunch = launch(TODAY, 1000, "SCHEDULED", 0);
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(launchRepository.findById(NEW_LAUNCH_ID)).thenReturn(Optional.of(newLaunch));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY));
        assertEquals("This launch is no longer taking bookings", e.getMessage());
    }

    @Test
    @DisplayName("UC-09-TC-06 Rebooking to a launch without enough capacity is rejected")
    void rebookRejectsFullNewLaunch() {
        Booking booking = booking("PAID", launch(LAUNCH_DATE, 1000, "SCHEDULED", 20));
        Launch newLaunch = launch(LAUNCH_DATE.plusDays(60), 150, "SCHEDULED", 0);
        Booking other = new Booking();
        other.setMassKg(100);
        other.setStatus("PAID");
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(launchRepository.findById(NEW_LAUNCH_ID)).thenReturn(Optional.of(newLaunch));
        when(bookingRepository.findByLaunch(newLaunch)).thenReturn(List.of(other));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.rebook(BOOKING_ID, NEW_LAUNCH_ID, TODAY));
        assertTrue(e.getMessage().contains("only 50.0 kg of capacity left"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
