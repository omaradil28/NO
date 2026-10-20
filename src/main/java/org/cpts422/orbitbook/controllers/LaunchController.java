package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;
import org.cpts422.orbitbook.services.LaunchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** UC-03: browse launches and their remaining capacity. */
@Controller
public class LaunchController {

    private final LaunchService launchService;

    public LaunchController(LaunchService launchService) {
        this.launchService = launchService;
    }

    @GetMapping("/launches")
    public String launches(HttpSession session, Model model) {
        model.addAttribute("launches", launchService.browseLaunches(SessionUser.idOrNull(session)));
        return "launches";
    }
}
