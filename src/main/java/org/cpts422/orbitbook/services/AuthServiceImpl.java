package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Business rules:
 *  BR-14 email valid and unique (case-insensitive)
 *  BR-15 password strength
 *  BR-16 name length
 *  BR-17 account locks after 5 consecutive failed logins
 *  BR-18 self-registration only creates CUSTOMER accounts
 *  BR-20 a locked account cannot log in, even with the right password
 *
 * NOTE: do not add @Transactional here. The failed-attempt counter must be
 * saved even though login() then throws an exception.
 */
@Service
public class AuthServiceImpl implements AuthService {

    static final int MAX_FAILED_ATTEMPTS = 5;
    private static final String BAD_CREDENTIALS = "Invalid email or password.";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final CredentialValidator validator;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordHasher passwordHasher,
                           CredentialValidator validator) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.validator = validator;
    }

    @Override
    public User register(String name, String email, String password) {
        String normalizedEmail = validator.normalizeEmail(email);
        validator.validateName(name);
        validator.validateEmail(normalizedEmail);
        validator.validatePassword(password);
        rejectDuplicateEmail(normalizedEmail);
        return userRepository.save(buildCustomer(name.trim(), normalizedEmail, password));
    }

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmail(validator.normalizeEmail(email))
                .orElseThrow(() -> new AuthException(BAD_CREDENTIALS));
        rejectIfLocked(user);
        if (!passwordHasher.matches(password, user.getPasswordHash())) {
            recordFailedAttempt(user);
            throw new AuthException(BAD_CREDENTIALS);
        }
        resetFailedAttempts(user);
        return user;
    }

    private void rejectDuplicateEmail(String normalizedEmail) {
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new AuthException("An account with that email already exists.");
        }
    }

    private User buildCustomer(String name, String normalizedEmail, String password) {
        User user = new User(name, normalizedEmail, UserRole.CUSTOMER);
        user.setPasswordHash(passwordHasher.hash(password));
        return user;
    }

    private void rejectIfLocked(User user) {
        if (user.isAccountLocked()) {
            throw new AuthException("This account is locked after too many failed attempts.");
        }
    }

    private void recordFailedAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountLocked(true);
        }
        userRepository.save(user);
    }

    private void resetFailedAttempts(User user) {
        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
        }
    }
}
