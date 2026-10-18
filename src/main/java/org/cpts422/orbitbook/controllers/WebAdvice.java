package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.services.AuthException;
import org.cpts422.orbitbook.services.ProfileService;
import org.cpts422.orbitbook.services.RuleViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Shared web plumbing, no business rules:
 *  - puts "currentUser" in every page's model (the navigation bar uses it)
 *  - shows any rule violation thrown by a service on a simple message page
 */
@ControllerAdvice
public class WebAdvice {

    private final ProfileService profileService;

    public WebAdvice(ProfileService profileService) {
        this.profileService = profileService;
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        Long userId = SessionUser.idOrNull(session);
        return userId == null ? null : findUserOrNull(userId);
    }

    @ExceptionHandler(RuleViolationException.class)
    public String showRuleViolation(RuleViolationException e, Model model) {
        model.addAttribute("error", e.getMessage());
        return "message";
    }

    private User findUserOrNull(Long userId) {
        try {
            return profileService.getProfile(userId);
        } catch (AuthException e) {
            return null;
        }
    }
}
