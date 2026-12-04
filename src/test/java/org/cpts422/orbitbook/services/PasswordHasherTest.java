package org.cpts422.orbitbook.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Password hashing used by UC-01, UC-02 and UC-03. No injected dependencies; the JDK digest is mocked for the error path. */
class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    @DisplayName("UC-01-TC-H01: hash produces 'salt:hash' that does not contain the raw password")
    void hashFormat() {
        String stored = hasher.hash("secret123");

        assertEquals(2, stored.split(":").length);
        assertFalse(stored.contains("secret123"));
    }

    @Test
    @DisplayName("UC-01-TC-H02: hashing the same password twice gives different salts")
    void hashIsSalted() {
        assertNotEquals(hasher.hash("secret123"), hasher.hash("secret123"));
    }

    @Test
    @DisplayName("UC-02-TC-H01: matches returns true for the correct password")
    void matchesCorrect() {
        assertTrue(hasher.matches("secret123", hasher.hash("secret123")));
    }

    @Test
    @DisplayName("UC-02-TC-H02: matches returns false for a wrong password")
    void matchesWrong() {
        assertFalse(hasher.matches("other456", hasher.hash("secret123")));
    }

    @Test
    @DisplayName("UC-02-TC-H03: matches returns false for a null raw password")
    void matchesNullRaw() {
        assertFalse(hasher.matches(null, hasher.hash("secret123")));
    }

    @Test
    @DisplayName("UC-02-TC-H04: matches returns false for a null stored hash")
    void matchesNullStored() {
        assertFalse(hasher.matches("secret123", null));
    }

    @Test
    @DisplayName("UC-02-TC-H05: matches returns false when the stored hash has no ':' separator")
    void matchesNoSeparator() {
        assertFalse(hasher.matches("secret123", "notahash"));
    }

    @Test
    @DisplayName("UC-02-TC-H06: matches returns false (not an exception) for a corrupted Base64 stored hash")
    void matchesCorruptedBase64() {
        assertFalse(hasher.matches("secret123", "!!!:???"));
    }

    @Test
    @DisplayName("UC-01-TC-H03: hash throws IllegalStateException when SHA-256 is unavailable")
    void hashWithoutSha256() {
        hasher.hash("warm-up"); // lets SecureRandom finish its own lazy SHA-256 setup before the mock
        try (MockedStatic<MessageDigest> digest =
                     Mockito.mockStatic(MessageDigest.class, Mockito.CALLS_REAL_METHODS)) {
            digest.when(() -> MessageDigest.getInstance("SHA-256"))
                    .thenThrow(new NoSuchAlgorithmException("missing"));

            PasswordHashingUnavailableException e = assertThrows(PasswordHashingUnavailableException.class,
                    () -> hasher.hash("secret123"));

            assertEquals("SHA-256 not available", e.getMessage());
            assertInstanceOf(IllegalStateException.class, e);
            assertInstanceOf(NoSuchAlgorithmException.class, e.getCause());
        }
    }
}
