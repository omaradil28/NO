package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManifestServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private LaunchRepository launchRepository;

    @Mock
    private CapacityCalculator capacityCalculator;

    @Mock
    private RoleGuard roleGuard;

    @InjectMocks
    private ManifestServiceImpl manifestService;

    private Launch launch;
    private Booking booking;

    @BeforeEach
    void setUp() {
        launch = new Launch();
        launch.setId(10L);
        launch.setMaxMassKg(1000.0);
        launch.setStatus("SCHEDULED");

        booking = new Booking();
        booking.setId(100L);
        booking.setLaunch(launch);
        booking.setManifestStatus(StatusNames.REVIEW_AWAITING);
        booking.setStatus("ACTIVE");
        booking.setAmountPaid(2000.0);
    }

    @Test
    void testListLaunches() {
        LaunchSummary summary = new LaunchSummary(launch, 200.0, 800.0);
        when(capacityCalculator.summarizeAll()).thenReturn(List.of(summary));

        List<LaunchSummary> result = manifestService.listLaunches(1L);

        assertEquals(1, result.size());
        verify(roleGuard).requireManager(1L);
    }

    @Test
    void testFindPendingBookingsFiltersCancelled() {
        Booking cancelled = new Booking();
        cancelled.setStatus(StatusNames.BOOKING_CANCELLED);

        when(bookingRepository.findByManifestStatus(StatusNames.REVIEW_AWAITING))
                .thenReturn(List.of(booking, cancelled));

        List<Booking> result = manifestService.findPendingBookings(1L);

        assertEquals(1, result.size());
        assertSame(booking, result.get(0));
    }

    @Test
    void testConfirmBookingSuccess() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(800.0);

        manifestService.confirmBooking(1L, 100L);

        assertEquals(StatusNames.REVIEW_CONFIRMED, booking.getManifestStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void testConfirmBookingNotFound() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuleViolationException.class, () ->
                manifestService.confirmBooking(1L, 999L)
        );
    }

    @Test
    void testConfirmBookingAlreadyReviewed() {
        booking.setManifestStatus(StatusNames.REVIEW_CONFIRMED);
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        assertThrows(RuleViolationException.class, () ->
                manifestService.confirmBooking(1L, 100L)
        );
    }

    @Test
    void testConfirmBookingLaunchScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        assertThrows(RuleViolationException.class, () ->
                manifestService.confirmBooking(1L, 100L)
        );
    }

    @Test
    void testConfirmBookingOverCapacity() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(1050.0);

        assertThrows(RuleViolationException.class, () ->
                manifestService.confirmBooking(1L, 100L)
        );
    }

    @Test
    void testDenyBookingSuccess() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        manifestService.denyBooking(1L, 100L);

        assertEquals(StatusNames.REVIEW_DENIED, booking.getManifestStatus());
        assertEquals(StatusNames.BOOKING_CANCELLED, booking.getStatus());
        assertEquals(2000.0, booking.getRefundAmount());
        verify(bookingRepository).save(booking);
    }

    @Test
    void testGetManifestSuccess() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(400.0);
        when(capacityCalculator.remainingKg(launch)).thenReturn(600.0);
        when(capacityCalculator.activeBookings(10L)).thenReturn(List.of(booking));

        ManifestView view = manifestService.getManifest(1L, 10L);

        assertNotNull(view);
        assertSame(launch, view.getLaunch());
        assertEquals(400.0, view.getMassUsedKg());
        assertEquals(600.0, view.getRemainingKg());
        assertEquals(1, view.getActiveBookings().size());
    }

    @Test
    void testGetManifestLaunchNotFound() {
        when(launchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuleViolationException.class, () ->
                manifestService.getManifest(1L, 99L)
        );
    }

    @Test
    void testBumpLowestPrioritySelectsLatestAndPaysCompensation() {
        Booking earlier = new Booking();
        earlier.setId(1L);
        earlier.setBookingDate(LocalDate.of(2026, 1, 1));
        earlier.setAmountPaid(1000.0);

        Booking latest = new Booking();
        latest.setId(2L);
        latest.setBookingDate(LocalDate.of(2026, 5, 1));
        latest.setAmountPaid(1000.0);

        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(capacityCalculator.activeBookings(10L)).thenReturn(List.of(earlier, latest));

        Booking bumped = manifestService.bumpLowestPriority(1L, 10L);

        assertSame(latest, bumped);
        assertEquals(StatusNames.REVIEW_BUMPED, latest.getManifestStatus());
        assertEquals(StatusNames.BOOKING_CANCELLED, latest.getStatus());
        assertEquals(1100.0, latest.getRefundAmount(), 0.001);
        verify(bookingRepository).save(latest);
    }

    @Test
    void testBumpLowestPriorityNoActiveBookingsThrowsException() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(capacityCalculator.activeBookings(10L)).thenReturn(List.of());

        assertThrows(RuleViolationException.class, () ->
                manifestService.bumpLowestPriority(1L, 10L)
        );
    }
}