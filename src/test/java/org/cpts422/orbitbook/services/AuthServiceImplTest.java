package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** UC-01 Register Customer Account and UC-02 Log In. */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private CredentialValidator validator;

    @InjectMocks
    private AuthServiceImpl service;

    private User existing;

    @BeforeEach
    void setUp() {
        existing = new User("Alex", "alex@example.com", UserRole.CUSTOMER);
        existing.setId(1L);
        existing.setPasswordHash("salt:hash");
    }

    // ---------- UC-01 register ----------

    @Test
    @DisplayName("UC-01-TC-01: register creates a CUSTOMER with trimmed name, normalized email, hashed password")
    void registerSuccess() {
        when(validator.normalizeEmail(" New@Example.com ")).thenReturn("new@example.com");
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordHasher.hash("pass1234")).thenReturn("salt:hash");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = service.register("  Nova  ", " New@Example.com ", "pass1234");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertSame(result, saved.getValue());
        assertEquals("Nova", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(UserRole.CUSTOMER, result.getRole());
        assertEquals("salt:hash", result.getPasswordHash());
        verify(validator).validateName("  Nova  ");
        verify(validator).validateEmail("new@example.com");
        verify(validator).validatePassword("pass1234");
    }

    @Test
    @DisplayName("UC-01-TC-02: register with an already-registered email throws and saves nothing")
    void registerDuplicateEmail() {
        when(validator.normalizeEmail("alex@example.com")).thenReturn("alex@example.com");
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(existing));

        AuthException e = assertThrows(AuthException.class,
                () -> service.register("Alex", "alex@example.com", "pass1234"));

        assertEquals("An account with that email already exists.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-01-TC-03: register propagates an invalid-name error and saves nothing")
    void registerInvalidName() {
        when(validator.normalizeEmail("a@b.com")).thenReturn("a@b.com");
        doThrow(new AuthException("Name is required.")).when(validator).validateName("");

        AuthException e = assertThrows(AuthException.class, () -> service.register("", "a@b.com", "pass1234"));

        assertEquals("Name is required.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-01-TC-04: register propagates an invalid-email error and saves nothing")
    void registerInvalidEmail() {
        when(validator.normalizeEmail("bad")).thenReturn("bad");
        doThrow(new AuthException("Please enter a valid email address.")).when(validator).validateEmail("bad");

        AuthException e = assertThrows(AuthException.class, () -> service.register("Alex", "bad", "pass1234"));

        assertEquals("Please enter a valid email address.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-01-TC-05: register propagates a weak-password error and saves nothing")
    void registerWeakPassword() {
        when(validator.normalizeEmail("a@b.com")).thenReturn("a@b.com");
        doThrow(new AuthException("Password must be at least 8 characters.")).when(validator).validatePassword("x");

        AuthException e = assertThrows(AuthException.class, () -> service.register("Alex", "a@b.com", "x"));

        assertEquals("Password must be at least 8 characters.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    // ---------- UC-02 login ----------

    @Test
    @DisplayName("UC-02-TC-01: login with correct credentials returns the user")
    void loginSuccess() {
        when(validator.normalizeEmail("ALEX@example.com")).thenReturn("alex@example.com");
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(existing));
        when(passwordHasher.matches("pass1234", "salt:hash")).thenReturn(true);

        assertSame(existing, service.login("ALEX@example.com", "pass1234"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-02-TC-02: login with an unknown email throws the generic bad-credentials message")
    void loginUnknownEmail() {
        when(validator.normalizeEmail("ghost@example.com")).thenReturn("ghost@example.com");
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        AuthException e = assertThrows(AuthException.class, () -> service.login("ghost@example.com", "pass1234"));

        assertEquals("Invalid email or password.", e.getMessage());
    }

    @Test
    @DisplayName("UC-02-TC-03: login with a wrong password increments the counter without locking (BR-17)")
    void loginWrongPasswordIncrements() {
        existing.setFailedLoginAttempts(1);
        stubLoginLookup();
        when(passwordHasher.matches("wrong", "salt:hash")).thenReturn(false);

        AuthException e = assertThrows(AuthException.class, () -> service.login("alex@example.com", "wrong"));

        assertEquals("Invalid email or password.", e.getMessage());
        assertEquals(2, existing.getFailedLoginAttempts());
        assertFalse(existing.isAccountLocked());
        verify(userRepository).save(existing);
    }

    @Test
    @DisplayName("UC-02-TC-04: the 4th consecutive failure does not lock the account")
    void loginFourthFailureDoesNotLock() {
        existing.setFailedLoginAttempts(AuthServiceImpl.MAX_FAILED_ATTEMPTS - 2);
        stubLoginLookup();
        when(passwordHasher.matches("wrong", "salt:hash")).thenReturn(false);

        AuthException e = assertThrows(AuthException.class, () -> service.login("alex@example.com", "wrong"));

        assertEquals("Invalid email or password.", e.getMessage());
        assertEquals(4,  existing.getFailedLoginAttempts());
        assertFalse(existing.isAccountLocked());
    }

    @Test
    @DisplayName("UC-02-TC-05: the 5th consecutive failure locks the account (BR-17)")
    void loginFifthFailureLocks() {
        existing.setFailedLoginAttempts(AuthServiceImpl.MAX_FAILED_ATTEMPTS - 1);
        stubLoginLookup();
        when(passwordHasher.matches("wrong", "salt:hash")).thenReturn(false);

        AuthException e = assertThrows(AuthException.class, () -> service.login("alex@example.com", "wrong"));

        assertEquals("Invalid email or password.", e.getMessage());
        assertEquals(5,  existing.getFailedLoginAttempts());
        assertTrue(existing.isAccountLocked());
        verify(userRepository).save(existing);
    }

    @Test
    @DisplayName("UC-02-TC-06: a locked account cannot log in even with the right password (BR-20)")
    void loginLockedAccount() {
        existing.setAccountLocked(true);
        stubLoginLookup();

        AuthException e = assertThrows(AuthException.class, () -> service.login("alex@example.com", "pass1234"));

        assertEquals("This account is locked after too many failed attempts.", e.getMessage());
        verify(passwordHasher, never()).matches(any(), any());
    }

    @Test
    @DisplayName("UC-02-TC-07: a successful login resets a non-zero failed-attempt counter")
    void loginResetsCounter() {
        existing.setFailedLoginAttempts(3);
        stubLoginLookup();
        when(passwordHasher.matches("pass1234", "salt:hash")).thenReturn(true);

        service.login("alex@example.com", "pass1234");

        assertEquals(0, existing.getFailedLoginAttempts());
        verify(userRepository).save(existing);
    }

    private void stubLoginLookup() {
        when(validator.normalizeEmail("alex@example.com")).thenReturn("alex@example.com");
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(existing));
    }
}
