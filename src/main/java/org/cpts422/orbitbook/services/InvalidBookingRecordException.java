package org.cpts422.orbitbook.services;

/**
 * Thrown when a repository query returns a missing (null) booking record.
 */
public class InvalidBookingRecordException extends IllegalStateException {

    public InvalidBookingRecordException() {
        super("Compliance review query returned an empty booking record");
    }
}
