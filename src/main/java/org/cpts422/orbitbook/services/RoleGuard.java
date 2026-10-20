package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.springframework.stereotype.Component;

/**
 * BR-21: only a LAUNCH_MANIFEST_MANAGER may review bookings, bump payloads,
 * or change a launch's status. Every manager action calls this first.
 */
@Component
public class RoleGuard {

    private static final String LOGIN_REQUIRED = "Please log in first.";

    private final UserRepository userRepository;

    public RoleGuard(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireLoggedIn(Long userId) {
        if (userId == null) {
            throw new AuthException(LOGIN_REQUIRED);
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new AuthException(LOGIN_REQUIRED));
    }

    public User requireRole(Long userId, UserRole requiredRole) {
        User user = requireLoggedIn(userId);
        if (user.getRole() != requiredRole) {
            throw new AuthException("Access denied: this action is only for " + requiredRole + ".");
        }
        return user;
    }

    public User requireManager(Long userId) {
        return requireRole(userId, UserRole.LAUNCH_MANIFEST_MANAGER);
    }
}
