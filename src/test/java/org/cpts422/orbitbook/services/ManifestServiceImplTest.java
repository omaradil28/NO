package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName; // Added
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
@DisplayName("ManifestServiceImpl (UC-11, UC-12)") // Added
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
    @DisplayName("UC-12-TC-001 List launches for manager") // Added
    void testListLaunches() {
        LaunchSummary summary = new LaunchSummary(launch, 200.0, 800.0);
        when(capacityCalculator.summarizeAll()).thenReturn(List.of(summary));

        List<LaunchSummary> result = manifestService.listLaunches(1L);

        assertEquals(1, result.size());
        verify(roleGuard).requireManager(1L);
    }

    @Test
    @DisplayName("UC-11-TC-001 Find pending bookings excluding cancelled") // Added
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
    @DisplayName("UC-11-TC-002 Confirm booking success") // Added
    void testConfirmBookingSuccess() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(800.0);

        manifestService.confirmBooking(1L, 100L);

        assertEquals(StatusNames.REVIEW_CONFIRMED, booking.getManifestStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("UC-11-TC-003 Confirm booking not found") // Added
    void testConfirmBookingNotFound() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.confirmBooking(1L, 999L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-11-TC-004 Confirm booking already reviewed") // Added
    void testConfirmBookingAlreadyReviewed() {
        booking.setManifestStatus(StatusNames.REVIEW_CONFIRMED);
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.confirmBooking(1L, 100L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-11-TC-005 Confirm booking launch scrubbed") // Added
    void testConfirmBookingLaunchScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.confirmBooking(1L, 100L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-11-TC-006 Confirm booking over capacity") // Added
    void testConfirmBookingOverCapacity() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(1050.0);

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.confirmBooking(1L, 100L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-11-TC-007 Deny booking refunds amount paid") // Added
    void testDenyBookingSuccess() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));

        manifestService.denyBooking(1L, 100L);

        assertEquals(StatusNames.REVIEW_DENIED, booking.getManifestStatus());
        assertEquals(StatusNames.BOOKING_CANCELLED, booking.getStatus());
        assertEquals(2000.0, booking.getRefundAmount());
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("UC-12-TC-002 Get manifest details") // Added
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
    @DisplayName("UC-12-TC-003 Get manifest launch not found") // Added
    void testGetManifestLaunchNotFound() {
        when(launchRepository.findById(99L)).thenReturn(Optional.empty());

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.getManifest(1L, 99L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-12-TC-004 Bump lowest priority selects latest and pays 10% compensation") // Added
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
    @DisplayName("UC-12-TC-005 Bump with no active bookings throws exception") // Added
    void testBumpLowestPriorityNoActiveBookingsThrowsException() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(capacityCalculator.activeBookings(10L)).thenReturn(List.of());

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                manifestService.bumpLowestPriority(1L, 10L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test // Added
    @DisplayName("UC-11-TC-008 Confirm booking non-manager rejected") // Added
    void testConfirmBookingNonManagerRejected() { // Added
        doThrow(new RuleViolationException("Manager required")).when(roleGuard).requireManager(2L); // Added

        assertThrows(RuleViolationException.class, () -> manifestService.confirmBooking(2L, 100L)); // Added
    }
}