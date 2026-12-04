package org.cpts422.orbitbook.services;

/**
 * Thrown when a compliance decision is attempted on a booking that is not awaiting review.
 */
public class ComplianceReviewNotPendingException extends IllegalStateException {

    public ComplianceReviewNotPendingException() {
        super("This booking does not have a pending compliance review");
    }
}
