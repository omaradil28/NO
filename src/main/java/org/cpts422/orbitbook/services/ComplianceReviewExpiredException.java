package org.cpts422.orbitbook.services;

/**
 * Thrown when a compliance decision is attempted after the review deadline,
 * so the booking has been auto-released.
 */
public class ComplianceReviewExpiredException extends IllegalStateException {

    public ComplianceReviewExpiredException() {
        super("The compliance review deadline has passed; the booking was released");
    }
}
