package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;

/** The one place that knows how the logged-in user's id is kept in the session. */
final class SessionUser {

    private static final String SESSION_KEY = "userId";

    private SessionUser() {
    }

    static void login(HttpSession session, Long userId) {
        session.setAttribute(SESSION_KEY, userId);
    }

    /** The logged-in user's id, or null when nobody is logged in. */
    static Long idOrNull(HttpSession session) {
        return (Long) session.getAttribute(SESSION_KEY);
    }
}
