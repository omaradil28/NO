package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.services.AuthException;
import org.cpts422.orbitbook.services.AuthService;
import org.cpts422.orbitbook.services.ProfileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Traffic cop only: read request, call a service, pick a view.
 * All rules live in AuthService / ProfileService.
 */
@Controller
public class AuthController {

    private static final String SESSION_USER_ID = "userId";
    private static final String REDIRECT_LOGIN = "redirect:/login";
    private static final String REDIRECT_PROFILE = "redirect:/profile";

    private final AuthService authService;
    private final ProfileService profileService;

    public AuthController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        try {
            User user = authService.login(email, password);
            session.setAttribute(SESSION_USER_ID, user.getId());
            return REDIRECT_PROFILE;
        } catch (AuthException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String email,
                           @RequestParam String password, Model model) {
        try {
            authService.register(name, email, password);
            return REDIRECT_LOGIN;
        } catch (AuthException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return REDIRECT_LOGIN;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return REDIRECT_LOGIN;
        }
        model.addAttribute("user", profileService.getProfile(userId));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String name, @RequestParam String email,
                                HttpSession session, Model model) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return REDIRECT_LOGIN;
        }
        return applyProfileChange(userId, model, "Profile updated.",
                () -> profileService.updateProfile(userId, name, email));
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session, Model model) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return REDIRECT_LOGIN;
        }
        return applyProfileChange(userId, model, "Password changed.",
                () -> profileService.changePassword(userId, currentPassword, newPassword));
    }

    private String applyProfileChange(Long userId, Model model, String successMessage, Runnable change) {
        try {
            change.run();
            model.addAttribute("message", successMessage);
        } catch (AuthException e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("user", profileService.getProfile(userId));
        return "profile";
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute(SESSION_USER_ID);
    }
}
