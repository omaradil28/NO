package org.cpts422.orbitbook.services;

public class InvalidBookingRecordException extends IllegalStateException {

    public InvalidBookingRecordException() {
        super("Compliance review query returned an empty booking record");
    }
}
