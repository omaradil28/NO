package org.cpts422.orbitbook.services;

/**
 * Thrown when a business rule is violated. The message is safe to show to the user.
 */
public class RuleViolationException extends RuntimeException {

    public RuleViolationException(String message) {
        super(message);
    }
}
