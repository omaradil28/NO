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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CapacityCalculator (BR-12)") // Added
class CapacityCalculatorTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private LaunchRepository launchRepository;

    @InjectMocks
    private CapacityCalculator capacityCalculator;

    private Launch launch;

    @BeforeEach
    void setUp() {
        launch = new Launch();
        launch.setId(10L);
        launch.setMaxMassKg(1000.0);
    }

    @Test
    @DisplayName("UC-004-TC-005 Active bookings and mass used ignore cancelled") // Added
    void testActiveBookingsAndMassUsedIgnoresCancelled() {
        Booking active1 = new Booking();
        active1.setStatus("ACTIVE");
        active1.setMassKg(300.0);

        Booking cancelled = new Booking();
        cancelled.setStatus(StatusNames.BOOKING_CANCELLED);
        cancelled.setMassKg(500.0);

        Booking active2 = new Booking();
        active2.setStatus("CONFIRMED");
        active2.setMassKg(250.0);

        when(bookingRepository.findByLaunchId(10L)).thenReturn(List.of(active1, cancelled, active2));

        List<Booking> active = capacityCalculator.activeBookings(10L);
        double used = capacityCalculator.massUsedKg(10L);

        assertEquals(2, active.size());
        assertEquals(550.0, used, 0.001);
        verify(bookingRepository, times(2)).findByLaunchId(10L); // Added
    }

    @Test
    @DisplayName("UC-004-TC-006 Remaining capacity within and over limit") // Added
    void testRemainingKgWithinAndOverCapacity() {
        Booking b = new Booking();
        b.setStatus("ACTIVE");
        b.setMassKg(400.0);

        when(bookingRepository.findByLaunchId(10L)).thenReturn(List.of(b));
        assertEquals(600.0, capacityCalculator.remainingKg(launch), 0.001);

        // Over capacity should clamp to 0
        b.setMassKg(1200.0);
        assertEquals(0.0, capacityCalculator.remainingKg(launch), 0.001);
    }

    @Test
    @DisplayName("UC-004-TC-007 Summarize all launches with capacity") // Added
    void testSummarizeAll() {
        Booking b = new Booking();
        b.setStatus("ACTIVE");
        b.setMassKg(200.0);

        when(launchRepository.findAll()).thenReturn(List.of(launch));
        when(bookingRepository.findByLaunchId(10L)).thenReturn(List.of(b));

        List<LaunchSummary> summaries = capacityCalculator.summarizeAll();

        assertEquals(1, summaries.size());
        assertSame(launch, summaries.get(0).getLaunch());
        assertEquals(200.0, summaries.get(0).getMassUsedKg(), 0.001);
        assertEquals(800.0, summaries.get(0).getRemainingKg(), 0.001);
    }
}