package org.cpts422.orbitbook.services;

/**
 * Thrown when a login, registration, or profile rule is violated.
 * The message is safe to show to the user.
 */
public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }
}
