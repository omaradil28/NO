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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LaunchStatusServiceImpl (UC-13, UC-14)") // Added
class LaunchStatusServiceImplTest {

    @Mock
    private LaunchRepository launchRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CapacityCalculator capacityCalculator;

    @Mock
    private RoleGuard roleGuard;

    @InjectMocks
    private LaunchStatusServiceImpl statusService;

    private Launch launch;

    @BeforeEach
    void setUp() {
        launch = new Launch();
        launch.setId(10L);
        launch.setDelayDays(5);
        launch.setStatus("SCHEDULED");
    }

    @Test
    @DisplayName("UC-13-TC-001 Delay launch success") // Added
    void testDelayLaunchSuccess() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(launchRepository.save(launch)).thenReturn(launch);

        Launch result = statusService.delayLaunch(1L, 10L, 14);

        assertEquals(19, result.getDelayDays());
        assertEquals(StatusNames.LAUNCH_DELAYED, result.getStatus());
        verify(roleGuard).requireManager(1L);
        verify(launchRepository).save(launch);
    }

    @Test
    @DisplayName("UC-13-TC-002 Delay launch not found") // Added
    void testDelayLaunchNotFound() {
        when(launchRepository.findById(99L)).thenReturn(Optional.empty());

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                statusService.delayLaunch(1L, 99L, 10)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-13-TC-003 Delay launch already scrubbed") // Added
    void testDelayLaunchAlreadyScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                statusService.delayLaunch(1L, 10L, 10)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-13-TC-004 Delay launch invalid days out of bounds") // Added
    void testDelayLaunchInvalidDaysOutOfBounds() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        RuleViolationException lowEx = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                statusService.delayLaunch(1L, 10L, 0)
        );
        assertNotNull(lowEx.getMessage()); // Added

        RuleViolationException highEx = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                statusService.delayLaunch(1L, 10L, 366)
        );
        assertNotNull(highEx.getMessage()); // Added
    }

    @Test
    @DisplayName("UC-14-TC-001 Scrub launch refunds active bookings") // Added
    void testScrubLaunchSuccessRefundsActiveBookings() {
        Booking b1 = new Booking();
        b1.setAmountPaid(500.0);
        Booking b2 = new Booking();
        b2.setAmountPaid(1200.0);

        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));
        when(capacityCalculator.activeBookings(10L)).thenReturn(List.of(b1, b2));
        when(launchRepository.save(launch)).thenReturn(launch);

        Launch result = statusService.scrubLaunch(1L, 10L);

        assertEquals(StatusNames.LAUNCH_SCRUBBED, result.getStatus());
        assertEquals(StatusNames.BOOKING_CANCELLED, b1.getStatus());
        assertEquals(500.0, b1.getRefundAmount());
        assertEquals(StatusNames.BOOKING_CANCELLED, b2.getStatus());
        assertEquals(1200.0, b2.getRefundAmount());
        verify(bookingRepository).save(b1);
        verify(bookingRepository).save(b2);
        verify(launchRepository).save(launch);
    }

    @Test
    @DisplayName("UC-14-TC-002 Scrub launch already scrubbed") // Added
    void testScrubLaunchAlreadyScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        RuleViolationException ex = assertThrows(RuleViolationException.class, () -> // Kept RuleViolationException, captured exception
                statusService.scrubLaunch(1L, 10L)
        );
        assertNotNull(ex.getMessage()); // Added
    }

    @Test // Added
    @DisplayName("UC-13-TC-005 Delay launch non-manager rejected") // Added
    void testDelayLaunchNonManagerRejected() { // Added
        doThrow(new RuleViolationException("Manager required")).when(roleGuard).requireManager(2L); // Added

        assertThrows(RuleViolationException.class, () -> statusService.delayLaunch(2L, 10L, 5)); // Added
    }
}