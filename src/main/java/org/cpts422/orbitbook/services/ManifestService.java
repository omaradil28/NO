package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;

import java.util.List;

/** Manifest manager operations (UC-11, UC-12, UC-13). All require the manager role (BR-21). */
public interface ManifestService {

    /** All launches with capacity, for the manager dashboard. */
    List<LaunchSummary> listLaunches(Long actorId);

    /** UC-11: bookings waiting for a confirm or deny decision. */
    List<Booking> findPendingBookings(Long actorId);

    /** UC-11: confirm a booking (BR-22). */
    void confirmBooking(Long actorId, Long bookingId);

    /** UC-11: deny a booking and refund everything paid (BR-23). */
    void denyBooking(Long actorId, Long bookingId);

    /** UC-12: mass used against capacity, plus the active bookings. */
    ManifestView getManifest(Long actorId, Long launchId);

    /** UC-13: bump the lowest-priority booking and compensate (BR-13). */
    Booking bumpLowestPriority(Long actorId, Long launchId);
}
