package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Business rules:
 *  BR-14 email valid and unique
 *  BR-15 password strength
 *  BR-16 name length
 *  BR-19 changing the password requires the current password;
 *        changing the email cannot take another user's email
 */
@Service
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final CredentialValidator validator;

    public ProfileServiceImpl(UserRepository userRepository,
                              PasswordHasher passwordHasher,
                              CredentialValidator validator) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.validator = validator;
    }

    @Override
    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found."));
    }

    @Override
    public User updateProfile(Long userId, String name, String email) {
        User user = getProfile(userId);
        String normalizedEmail = validator.normalizeEmail(email);
        validator.validateName(name);
        validator.validateEmail(normalizedEmail);
        rejectEmailOwnedByAnotherUser(user, normalizedEmail);
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        return userRepository.save(user);
    }

    @Override
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getProfile(userId);
        requireCorrectPassword(user, currentPassword);
        validator.validatePassword(newPassword);
        user.setPasswordHash(passwordHasher.hash(newPassword));
        userRepository.save(user);
    }

    private void rejectEmailOwnedByAnotherUser(User user, String normalizedEmail) {
        userRepository.findByEmail(normalizedEmail)
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> {
                    throw new AuthException("That email is already used by another account.");
                });
    }

    private void requireCorrectPassword(User user, String currentPassword) {
        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new AuthException("Current password is incorrect.");
        }
    }
}
