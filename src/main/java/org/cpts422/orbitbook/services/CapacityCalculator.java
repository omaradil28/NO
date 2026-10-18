package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * BR-8 support: how much of a launch's rocket mass limit is used.
 * Cancelled bookings (including denied and bumped ones) do not count.
 */
@Component
public class CapacityCalculator {

    private final BookingRepository bookingRepository;
    private final LaunchRepository launchRepository;

    public CapacityCalculator(BookingRepository bookingRepository,
                              LaunchRepository launchRepository) {
        this.bookingRepository = bookingRepository;
        this.launchRepository = launchRepository;
    }

    public List<Booking> activeBookings(Long launchId) {
        return bookingRepository.findByLaunchId(launchId).stream()
                .filter(booking -> !StatusNames.BOOKING_CANCELLED.equals(booking.getStatus()))
                .toList();
    }

    public double massUsedKg(Long launchId) {
        return activeBookings(launchId).stream()
                .mapToDouble(Booking::getMassKg)
                .sum();
    }

    public double remainingKg(Launch launch) {
        return Math.max(0, launch.getMaxMassKg() - massUsedKg(launch.getId()));
    }

    public LaunchSummary summarize(Launch launch) {
        return new LaunchSummary(launch, massUsedKg(launch.getId()), remainingKg(launch));
    }

    public List<LaunchSummary> summarizeAll() {
        List<LaunchSummary> summaries = new ArrayList<>();
        for (Launch launch : launchRepository.findAll()) {
            summaries.add(summarize(launch));
        }
        return summaries;
    }
}
