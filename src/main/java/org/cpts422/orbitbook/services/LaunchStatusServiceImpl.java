package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Service;

/**
 * Business rules:
 *  BR-6  (Nathaniel's cancellation code) a delay over 14 days allows a free
 *        rebook or full refund. It reads Launch.delayDays, which is set here.
 *  BR-21 only a manifest manager can change a launch's status
 *  BR-24 a delay must be 1 to 365 days and adds to the launch's delayDays;
 *        a scrubbed launch can no longer be delayed or scrubbed again
 *  BR-25 scrubbing refunds everything paid on every active booking
 */
@Service
public class LaunchStatusServiceImpl implements LaunchStatusService {

    static final int MAX_DELAY_DAYS = 365;

    private final LaunchRepository launchRepository;
    private final BookingRepository bookingRepository;
    private final CapacityCalculator capacityCalculator;
    private final RoleGuard roleGuard;

    public LaunchStatusServiceImpl(LaunchRepository launchRepository,
                                   BookingRepository bookingRepository,
                                   CapacityCalculator capacityCalculator,
                                   RoleGuard roleGuard) {
        this.launchRepository = launchRepository;
        this.bookingRepository = bookingRepository;
        this.capacityCalculator = capacityCalculator;
        this.roleGuard = roleGuard;
    }

    @Override
    public Launch delayLaunch(Long actorId, Long launchId, int days) {
        roleGuard.requireManager(actorId);
        Launch launch = findLaunch(launchId);
        requireNotScrubbed(launch);
        requireValidDelay(days);
        launch.setDelayDays(launch.getDelayDays() + days);
        launch.setStatus(StatusNames.LAUNCH_DELAYED);
        return launchRepository.save(launch);
    }

    @Override
    public Launch scrubLaunch(Long actorId, Long launchId) {
        roleGuard.requireManager(actorId);
        Launch launch = findLaunch(launchId);
        requireNotScrubbed(launch);
        refundActiveBookings(launch);
        launch.setStatus(StatusNames.LAUNCH_SCRUBBED);
        return launchRepository.save(launch);
    }

    private void refundActiveBookings(Launch launch) {
        for (Booking booking : capacityCalculator.activeBookings(launch.getId())) {
            booking.setStatus(StatusNames.BOOKING_CANCELLED);
            booking.setRefundAmount(booking.getAmountPaid());
            bookingRepository.save(booking);
        }
    }

    private Launch findLaunch(Long launchId) {
        return launchRepository.findById(launchId)
                .orElseThrow(() -> new RuleViolationException("Launch not found."));
    }

    private void requireNotScrubbed(Launch launch) {
        if (StatusNames.LAUNCH_SCRUBBED.equals(launch.getStatus())) {
            throw new RuleViolationException("This launch was already scrubbed.");
        }
    }

    private void requireValidDelay(int days) {
        if (days < 1 || days > MAX_DELAY_DAYS) {
            throw new RuleViolationException("A delay must be between 1 and 365 days.");
        }
    }
}
