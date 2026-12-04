package org.cpts422.orbitbook.services;

/**
 * Thrown when the SHA-256 algorithm needed for password hashing is not available.
 */
public class PasswordHashingUnavailableException extends IllegalStateException {

    public PasswordHashingUnavailableException(Throwable cause) {
        super("SHA-256 not available", cause);
    }
}
