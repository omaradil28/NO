package org.cpts422.orbitbook.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Field rules BR-14, BR-15, BR-16 used by UC-01 and UC-03. No dependencies, so nothing to mock. */
class CredentialValidatorTest {

    private final CredentialValidator validator = new CredentialValidator();

    @Test
    @DisplayName("UC-01-TC-V01: normalizeEmail returns empty string for null")
    void normalizeNull() {
        assertEquals("", validator.normalizeEmail(null));
    }

    @Test
    @DisplayName("UC-01-TC-V02: normalizeEmail trims and lower-cases")
    void normalizeTrimsAndLowers() {
        assertEquals("a@b.com", validator.normalizeEmail("  A@B.Com "));
    }

    @Test
    @DisplayName("UC-01-TC-V03: validateName rejects null")
    void nameNull() {
        assertEquals("Name is required.",
                assertThrows(AuthException.class, () -> validator.validateName(null)).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V04: validateName rejects blank")
    void nameBlank() {
        assertEquals("Name is required.",
                assertThrows(AuthException.class, () -> validator.validateName("   ")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V05: validateName rejects 1 character")
    void nameTooShort() {
        assertEquals("Name must be between 2 and 50 characters.",
                assertThrows(AuthException.class, () -> validator.validateName("A")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V06: validateName rejects 51 characters")
    void nameTooLong() {
        assertEquals("Name must be between 2 and 50 characters.",
                assertThrows(AuthException.class, () -> validator.validateName("A".repeat(51))).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V07: validateName accepts the 2 and 50 character boundaries")
    void nameBoundaries() {
        assertDoesNotThrow(() -> validator.validateName("Al"));
        assertDoesNotThrow(() -> validator.validateName("A".repeat(50)));
    }

    @Test
    @DisplayName("UC-01-TC-V08: validateName measures the trimmed length")
    void nameTrimmedLength() {
        assertEquals("Name must be between 2 and 50 characters.",
                assertThrows(AuthException.class, () -> validator.validateName(" A ")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V09: validateEmail accepts a well-formed address")
    void emailValid() {
        assertDoesNotThrow(() -> validator.validateEmail("first.last+tag@mail.example.org"));
    }

    @Test
    @DisplayName("UC-01-TC-V10: validateEmail rejects malformed addresses")
    void emailInvalid() {
        for (String bad : new String[]{"", "plain", "a@b", "a@b.c", "@b.com", "a b@c.com"}) {
            assertEquals("Please enter a valid email address.",
                    assertThrows(AuthException.class, () -> validator.validateEmail(bad), bad).getMessage(), bad);
        }
    }

    @Test
    @DisplayName("UC-01-TC-V11: validatePassword rejects null")
    void passwordNull() {
        assertEquals("Password must be at least 8 characters.",
                assertThrows(AuthException.class, () -> validator.validatePassword(null)).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V12: validatePassword rejects fewer than 8 characters")
    void passwordTooShort() {
        assertEquals("Password must be at least 8 characters.",
                assertThrows(AuthException.class, () -> validator.validatePassword("abc1234")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V13: validatePassword rejects a password with no digit")
    void passwordNoDigit() {
        assertEquals("Password must contain at least one letter and one digit.",
                assertThrows(AuthException.class, () -> validator.validatePassword("abcdefgh")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V14: validatePassword rejects a password with no letter")
    void passwordNoLetter() {
        assertEquals("Password must contain at least one letter and one digit.",
                assertThrows(AuthException.class, () -> validator.validatePassword("12345678")).getMessage());
    }

    @Test
    @DisplayName("UC-01-TC-V15: validatePassword accepts exactly 8 characters with letter and digit")
    void passwordValid() {
        assertDoesNotThrow(() -> validator.validatePassword("abcdefg1"));
    }
}
