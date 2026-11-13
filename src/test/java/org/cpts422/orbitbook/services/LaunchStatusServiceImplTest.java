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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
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
    void testDelayLaunchNotFound() {
        when(launchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuleViolationException.class, () ->
                statusService.delayLaunch(1L, 99L, 10)
        );
    }

    @Test
    void testDelayLaunchAlreadyScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        assertThrows(RuleViolationException.class, () ->
                statusService.delayLaunch(1L, 10L, 10)
        );
    }

    @Test
    void testDelayLaunchInvalidDaysOutOfBounds() {
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        assertThrows(RuleViolationException.class, () ->
                statusService.delayLaunch(1L, 10L, 0)
        );
        assertThrows(RuleViolationException.class, () ->
                statusService.delayLaunch(1L, 10L, 366)
        );
    }

    @Test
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
    void testScrubLaunchAlreadyScrubbed() {
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        when(launchRepository.findById(10L)).thenReturn(Optional.of(launch));

        assertThrows(RuleViolationException.class, () ->
                statusService.scrubLaunch(1L, 10L)
        );
    }
}