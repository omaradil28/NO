package org.cpts422.orbitbook.services;

/**
 * Status strings shared by the launch and manifest services.
 * Launch.status and Booking.status are plain Strings in the entities.
 */
public final class StatusNames {

    // Launch.status
    public static final String LAUNCH_DELAYED = "DELAYED";
    public static final String LAUNCH_SCRUBBED = "SCRUBBED";

    // Booking.status (set by the booking and cancellation services)
    public static final String BOOKING_CANCELLED = "CANCELLED";

    // Booking.manifestStatus (the manifest manager's review decision)
    public static final String REVIEW_AWAITING = "AWAITING_REVIEW";
    public static final String REVIEW_CONFIRMED = "CONFIRMED";
    public static final String REVIEW_DENIED = "DENIED";
    public static final String REVIEW_BUMPED = "BUMPED";

    private StatusNames() {
    }
}
