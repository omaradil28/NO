package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.User;

public interface AuthService {

    /** Creates a CUSTOMER account (BR-18). Throws AuthException if a rule is violated. */
    User register(String name, String email, String password);

    /** Returns the user if credentials are valid. Throws AuthException otherwise. */
    User login(String email, String password);
}
