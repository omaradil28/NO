package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.UserRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** BR-21 role enforcement used by UC-04, UC-11, UC-12, UC-13, UC-14 and UC-03. */
@ExtendWith(MockitoExtension.class)
class RoleGuardTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoleGuard guard;

    private User user(UserRole role) {
        User user = new User("Alex", "alex@example.com", role);
        user.setId(7L);
        return user;
    }

    @Test
    @DisplayName("UC-02-TC-RG-01: requireLoggedIn with null id throws 'Please log in first.'")
    void requireLoggedInNullId() {
        AuthException e = assertThrows(AuthException.class, () -> guard.requireLoggedIn(null));

        assertEquals("Please log in first.", e.getMessage());
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("UC-02-TC-RG-02: requireLoggedIn with unknown id throws AuthException")
    void requireLoggedInUnknownId() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        AuthException e = assertThrows(AuthException.class, () -> guard.requireLoggedIn(7L));

        assertEquals("Please log in first.", e.getMessage());
    }

    @Test
    @DisplayName("UC-02-TC-RG-03: requireLoggedIn with a known id returns the user")
    void requireLoggedInKnownId() {
        User u = user(UserRole.CUSTOMER);
        when(userRepository.findById(7L)).thenReturn(Optional.of(u));

        assertSame(u, guard.requireLoggedIn(7L));
    }

    @Test
    @DisplayName("UC-11-TC-RG-01: requireRole returns the user when the role matches")
    void requireRoleMatches() {
        User u = user(UserRole.COMPLIANCE_OFFICER);
        when(userRepository.findById(7L)).thenReturn(Optional.of(u));

        assertSame(u, guard.requireRole(7L, UserRole.COMPLIANCE_OFFICER));
    }

    @Test
    @DisplayName("UC-11-TC-RG-02: requireRole throws 'Access denied' when the role differs")
    void requireRoleMismatch() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(UserRole.CUSTOMER)));

        AuthException e = assertThrows(AuthException.class,
                () -> guard.requireRole(7L, UserRole.COMPLIANCE_OFFICER));

        assertEquals("Access denied: this action is only for COMPLIANCE_OFFICER.", e.getMessage());
    }

    @Test
    @DisplayName("UC-12-TC-RG-01: requireManager accepts a LAUNCH_MANIFEST_MANAGER")
    void requireManagerAccepts() {
        User u = user(UserRole.LAUNCH_MANIFEST_MANAGER);
        when(userRepository.findById(7L)).thenReturn(Optional.of(u));

        assertSame(u, guard.requireManager(7L));
    }

    @Test
    @DisplayName("UC-12-TC-RG-02: requireManager rejects a CUSTOMER")
    void requireManagerRejectsCustomer() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(user(UserRole.CUSTOMER)));

        AuthException e = assertThrows(AuthException.class, () -> guard.requireManager(7L));

        assertEquals("Access denied: this action is only for LAUNCH_MANIFEST_MANAGER.", e.getMessage());
    }

    @Test
    @DisplayName("UC-12-TC-RG-03: requireManager rejects a missing login")
    void requireManagerRejectsAnonymous() {
        AuthException e = assertThrows(AuthException.class, () -> guard.requireManager(null));

        assertEquals("Please log in first.", e.getMessage());
    }
}
