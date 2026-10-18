package org.cpts422.orbitbook.services;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Field-level rules shared by registration and profile editing
 * (BR-14, BR-15, BR-16).
 */
@Component
public class CredentialValidator {

    static final int MIN_NAME_LENGTH = 2;
    static final int MAX_NAME_LENGTH = 50;
    static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    // BR-16: name is required, 2-50 characters
    public void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new AuthException("Name is required.");
        }
        int length = name.trim().length();
        if (length < MIN_NAME_LENGTH || length > MAX_NAME_LENGTH) {
            throw new AuthException("Name must be between 2 and 50 characters.");
        }
    }

    // BR-14: email must be well formed
    public void validateEmail(String normalizedEmail) {
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new AuthException("Please enter a valid email address.");
        }
    }

    // BR-15: password >= 8 characters with at least one letter and one digit
    public void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthException("Password must be at least 8 characters.");
        }
        if (!containsLetter(password) || !containsDigit(password)) {
            throw new AuthException("Password must contain at least one letter and one digit.");
        }
    }

    private boolean containsLetter(String text) {
        return text.chars().anyMatch(Character::isLetter);
    }

    private boolean containsDigit(String text) {
        return text.chars().anyMatch(Character::isDigit);
    }
}
