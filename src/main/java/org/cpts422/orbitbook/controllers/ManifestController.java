package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;
import org.cpts422.orbitbook.services.LaunchStatusService;
import org.cpts422.orbitbook.services.ManifestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Manifest manager pages (UC-11 to UC-14). Traffic cop only: the services
 * check the user's role and apply every rule. A rule violation is shown by
 * WebAdvice.
 */
@Controller
public class ManifestController {

    private static final String REDIRECT_DASHBOARD = "redirect:/manifest";

    private final ManifestService manifestService;
    private final LaunchStatusService launchStatusService;

    public ManifestController(ManifestService manifestService,
                              LaunchStatusService launchStatusService) {
        this.manifestService = manifestService;
        this.launchStatusService = launchStatusService;
    }

    @GetMapping("/manifest")
    public String dashboard(HttpSession session, Model model) {
        Long actorId = SessionUser.idOrNull(session);
        model.addAttribute("pendingBookings", manifestService.findPendingBookings(actorId));
        model.addAttribute("launches", manifestService.listLaunches(actorId));
        return "manifest";
    }

    @PostMapping("/manifest/bookings/{bookingId}/confirm")
    public String confirm(@PathVariable Long bookingId, HttpSession session,
                          RedirectAttributes redirect) {
        manifestService.confirmBooking(SessionUser.idOrNull(session), bookingId);
        redirect.addFlashAttribute("message", "Booking " + bookingId + " confirmed.");
        return REDIRECT_DASHBOARD;
    }

    @PostMapping("/manifest/bookings/{bookingId}/deny")
    public String deny(@PathVariable Long bookingId, HttpSession session,
                       RedirectAttributes redirect) {
        manifestService.denyBooking(SessionUser.idOrNull(session), bookingId);
        redirect.addFlashAttribute("message", "Booking " + bookingId + " denied and refunded.");
        return REDIRECT_DASHBOARD;
    }

    @GetMapping("/manifest/launches/{launchId}")
    public String manifest(@PathVariable Long launchId, HttpSession session, Model model) {
        model.addAttribute("manifest",
                manifestService.getManifest(SessionUser.idOrNull(session), launchId));
        return "manifest-launch";
    }

    @PostMapping("/manifest/launches/{launchId}/bump")
    public String bump(@PathVariable Long launchId, HttpSession session,
                       RedirectAttributes redirect) {
        Long bumpedId = manifestService
                .bumpLowestPriority(SessionUser.idOrNull(session), launchId).getId();
        redirect.addFlashAttribute("message", "Booking " + bumpedId + " bumped and compensated.");
        return redirectToLaunch(launchId);
    }

    @PostMapping("/manifest/launches/{launchId}/delay")
    public String delay(@PathVariable Long launchId, @RequestParam int days,
                        HttpSession session, RedirectAttributes redirect) {
        launchStatusService.delayLaunch(SessionUser.idOrNull(session), launchId, days);
        redirect.addFlashAttribute("message", "Launch delayed by " + days + " day(s).");
        return redirectToLaunch(launchId);
    }

    @PostMapping("/manifest/launches/{launchId}/scrub")
    public String scrub(@PathVariable Long launchId, HttpSession session,
                        RedirectAttributes redirect) {
        launchStatusService.scrubLaunch(SessionUser.idOrNull(session), launchId);
        redirect.addFlashAttribute("message", "Launch scrubbed. Active bookings were refunded.");
        return redirectToLaunch(launchId);
    }

    private String redirectToLaunch(Long launchId) {
        return "redirect:/manifest/launches/" + launchId;
    }
}
