package org.cpts422.orbitbook.services;

/**
 * Thrown when a login, registration, profile, or access rule is violated.
 * The message is safe to show to the user.
 */
public class AuthException extends RuleViolationException {

    public AuthException(String message) {
        super(message);
    }
}
