package org.cpts422.orbitbook.services;

public class ComplianceReviewExpiredException extends IllegalStateException {

    public ComplianceReviewExpiredException() {
        super("The compliance review deadline has passed; the booking was released");
    }
}
