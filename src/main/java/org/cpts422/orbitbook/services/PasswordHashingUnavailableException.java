package org.cpts422.orbitbook.services;

public class PasswordHashingUnavailableException extends IllegalStateException {

    public PasswordHashingUnavailableException(Throwable cause) {
        super("SHA-256 not available", cause);
    }
}
