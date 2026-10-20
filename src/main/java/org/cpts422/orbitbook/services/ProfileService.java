package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;

public interface ProfileService {

    User getProfile(Long userId);

    /** Updates name and email. Email must stay unique (BR-19). */
    User updateProfile(Long userId, String name, String email);

    /** Requires the current password (BR-19). New password follows BR-15. */
    void changePassword(Long userId, String currentPassword, String newPassword);
}
