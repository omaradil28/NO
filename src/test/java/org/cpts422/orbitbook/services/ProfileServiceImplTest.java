package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** UC-03 Edit Profile and Change Password. */
@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private CredentialValidator validator;

    @InjectMocks
    private ProfileServiceImpl service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Alex", "alex@example.com", UserRole.CUSTOMER);
        user.setId(1L);
        user.setPasswordHash("salt:oldhash");
    }

    // ---------- getProfile ----------

    @Test
    @DisplayName("UC-03-TC-01: getProfile returns the user")
    void getProfileFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertSame(user, service.getProfile(1L));
    }

    @Test
    @DisplayName("UC-03-TC-02: getProfile for an unknown id throws 'User not found.'")
    void getProfileMissing() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals("User not found.",
                assertThrows(AuthException.class, () -> service.getProfile(2L)).getMessage());
    }

    // ---------- updateProfile ----------

    @Test
    @DisplayName("UC-03-TC-03: updateProfile with a new unused email saves trimmed name and normalized email")
    void updateProfileNewEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(validator.normalizeEmail(" NEW@example.com")).thenReturn("new@example.com");
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = service.updateProfile(1L, " Alexa ", " NEW@example.com");

        assertEquals("Alexa", result.getName());
        assertEquals("new@example.com", result.getEmail());
    }

    @Test
    @DisplayName("UC-03-TC-04: updateProfile keeping the user's own email is allowed (BR-19)")
    void updateProfileOwnEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(validator.normalizeEmail("alex@example.com")).thenReturn("alex@example.com");
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        assertEquals("Alex B", service.updateProfile(1L, "Alex B", "alex@example.com").getName());
    }

    @Test
    @DisplayName("UC-03-TC-05: updateProfile with another user's email throws and saves nothing (BR-19)")
    void updateProfileEmailTaken() {
        User other = new User("Bo", "bo@example.com", UserRole.CUSTOMER);
        other.setId(2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(validator.normalizeEmail("bo@example.com")).thenReturn("bo@example.com");
        when(userRepository.findByEmail("bo@example.com")).thenReturn(Optional.of(other));

        AuthException e = assertThrows(AuthException.class,
                () -> service.updateProfile(1L, "Alex", "bo@example.com"));

        assertEquals("That email is already used by another account.", e.getMessage());
        assertEquals("alex@example.com", user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-03-TC-06: updateProfile for an unknown user throws")
    void updateProfileUnknownUser() {
        when(userRepository.findById(9L)).thenReturn(Optional.empty());

        AuthException e = assertThrows(AuthException.class, () -> service.updateProfile(9L, "Alex", "a@b.com"));

        assertEquals("User not found.", e.getMessage());
    }

    @Test
    @DisplayName("UC-03-TC-07: updateProfile propagates an invalid name and saves nothing")
    void updateProfileInvalidName() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(validator.normalizeEmail("a@b.com")).thenReturn("a@b.com");
        doThrow(new AuthException("Name is required.")).when(validator).validateName("");

        AuthException e = assertThrows(AuthException.class, () -> service.updateProfile(1L, "", "a@b.com"));

        assertEquals("Name is required.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-03-TC-08: updateProfile propagates an invalid email and saves nothing")
    void updateProfileInvalidEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(validator.normalizeEmail("bad")).thenReturn("bad");
        doThrow(new AuthException("Please enter a valid email address.")).when(validator).validateEmail("bad");

        AuthException e = assertThrows(AuthException.class, () -> service.updateProfile(1L, "Alex", "bad"));

        assertEquals("Please enter a valid email address.", e.getMessage());
        verify(userRepository, never()).save(any());
    }

    // ---------- changePassword ----------

    @Test
    @DisplayName("UC-03-TC-09: changePassword with the correct current password stores the new hash")
    void changePasswordSuccess() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordHasher.matches("old12345", "salt:oldhash")).thenReturn(true);
        when(passwordHasher.hash("new12345")).thenReturn("salt:newhash");

        service.changePassword(1L, "old12345", "new12345");

        assertEquals("salt:newhash", user.getPasswordHash());
        verify(validator).validatePassword("new12345");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("UC-03-TC-10: changePassword with a wrong current password throws and saves nothing (BR-19)")
    void changePasswordWrongCurrent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordHasher.matches("bad", "salt:oldhash")).thenReturn(false);

        AuthException e = assertThrows(AuthException.class,
                () -> service.changePassword(1L, "bad", "new12345"));

        assertEquals("Current password is incorrect.", e.getMessage());
        assertEquals("salt:oldhash", user.getPasswordHash());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-03-TC-11: changePassword with a weak new password throws and keeps the old hash (BR-15)")
    void changePasswordWeakNew() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordHasher.matches("old12345", "salt:oldhash")).thenReturn(true);
        doThrow(new AuthException("Password must be at least 8 characters.")).when(validator).validatePassword("x");

        AuthException e = assertThrows(AuthException.class, () -> service.changePassword(1L, "old12345", "x"));

        assertEquals("Password must be at least 8 characters.", e.getMessage());
        assertEquals("salt:oldhash", user.getPasswordHash());
        verify(userRepository, never()).save(any());
    }
}
