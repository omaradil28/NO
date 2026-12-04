package org.cpts422.orbitbook.services;

public class ComplianceReviewNotPendingException extends IllegalStateException {

    public ComplianceReviewNotPendingException() {
        super("This booking does not have a pending compliance review");
    }
}
