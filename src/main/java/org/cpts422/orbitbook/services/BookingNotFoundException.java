package org.cpts422.orbitbook.services;

/**
 * Thrown when no booking exists for the requested id.
 * Extends IllegalArgumentException so existing controller handling still applies.
 */
public class BookingNotFoundException extends IllegalArgumentException {

    public BookingNotFoundException() {
        super("Booking not found");
    }
}
