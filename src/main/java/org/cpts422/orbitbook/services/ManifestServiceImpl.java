package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Business rules:
 *  BR-8  a launch cannot carry more mass than its limit
 *  BR-13 bumping: the booking made last (lowest priority) is bumped; the
 *        customer gets a full refund plus 10% compensation
 *  BR-21 only a manifest manager can do any of this
 *  BR-22 a booking can be confirmed only while awaiting review, on a launch
 *        that is not scrubbed and is not over capacity
 *  BR-23 a denied booking gets a full refund of everything paid
 */
@Service
public class ManifestServiceImpl implements ManifestService {

    static final double COMPENSATION_RATE = 0.10;

    private final BookingRepository bookingRepository;
    private final LaunchRepository launchRepository;
    private final CapacityCalculator capacityCalculator;
    private final RoleGuard roleGuard;

    public ManifestServiceImpl(BookingRepository bookingRepository,
                               LaunchRepository launchRepository,
                               CapacityCalculator capacityCalculator,
                               RoleGuard roleGuard) {
        this.bookingRepository = bookingRepository;
        this.launchRepository = launchRepository;
        this.capacityCalculator = capacityCalculator;
        this.roleGuard = roleGuard;
    }

    @Override
    public List<LaunchSummary> listLaunches(Long actorId) {
        roleGuard.requireManager(actorId);
        return capacityCalculator.summarizeAll();
    }

    @Override
    public List<Booking> findPendingBookings(Long actorId) {
        roleGuard.requireManager(actorId);
        return bookingRepository.findByManifestStatus(StatusNames.REVIEW_AWAITING).stream()
                .filter(booking -> !StatusNames.BOOKING_CANCELLED.equals(booking.getStatus()))
                .toList();
    }

    @Override
    public void confirmBooking(Long actorId, Long bookingId) {
        roleGuard.requireManager(actorId);
        Booking booking = findAwaitingBooking(bookingId);
        requireLaunchNotScrubbed(booking.getLaunch());
        requireLaunchWithinCapacity(booking.getLaunch());
        booking.setManifestStatus(StatusNames.REVIEW_CONFIRMED);
        bookingRepository.save(booking);
    }

    @Override
    public void denyBooking(Long actorId, Long bookingId) {
        roleGuard.requireManager(actorId);
        Booking booking = findAwaitingBooking(bookingId);
        releaseWithRefund(booking, StatusNames.REVIEW_DENIED, booking.getAmountPaid());
    }

    @Override
    public ManifestView getManifest(Long actorId, Long launchId) {
        roleGuard.requireManager(actorId);
        Launch launch = findLaunch(launchId);
        return new ManifestView(launch,
                capacityCalculator.massUsedKg(launchId),
                capacityCalculator.remainingKg(launch),
                capacityCalculator.activeBookings(launchId));
    }

    @Override
    public Booking bumpLowestPriority(Long actorId, Long launchId) {
        roleGuard.requireManager(actorId);
        findLaunch(launchId);
        Booking victim = lowestPriority(capacityCalculator.activeBookings(launchId));
        double refund = victim.getAmountPaid() * (1 + COMPENSATION_RATE);
        releaseWithRefund(victim, StatusNames.REVIEW_BUMPED, refund);
        return victim;
    }

    private Booking lowestPriority(List<Booking> activeBookings) {
        Comparator<Booking> latestFirst = Comparator
                .comparing(Booking::getBookingDate,
                        Comparator.nullsFirst(Comparator.<LocalDate>naturalOrder()))
                .thenComparing(Booking::getId);
        return activeBookings.stream()
                .max(latestFirst)
                .orElseThrow(() -> new RuleViolationException(
                        "There are no active bookings to bump on this launch."));
    }

    private void releaseWithRefund(Booking booking, String reviewStatus, double refund) {
        booking.setManifestStatus(reviewStatus);
        booking.setStatus(StatusNames.BOOKING_CANCELLED);
        booking.setRefundAmount(refund);
        bookingRepository.save(booking);
    }

    private Booking findAwaitingBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuleViolationException("Booking not found."));
        if (!StatusNames.REVIEW_AWAITING.equals(booking.getManifestStatus())) {
            throw new RuleViolationException("This booking has already been reviewed.");
        }
        return booking;
    }

    private Launch findLaunch(Long launchId) {
        return launchRepository.findById(launchId)
                .orElseThrow(() -> new RuleViolationException("Launch not found."));
    }

    private void requireLaunchNotScrubbed(Launch launch) {
        if (StatusNames.LAUNCH_SCRUBBED.equals(launch.getStatus())) {
            throw new RuleViolationException("This launch was scrubbed.");
        }
    }

    private void requireLaunchWithinCapacity(Launch launch) {
        if (capacityCalculator.massUsedKg(launch.getId()) > launch.getMaxMassKg()) {
            throw new RuleViolationException("This launch is over capacity. Bump a booking first.");
        }
    }
}
