package org.cpts422.orbitbook.services;

public class BookingNotFoundException extends IllegalArgumentException {

    public BookingNotFoundException() {
        super("Booking not found");
    }
}
