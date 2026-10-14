package org.cpts422.orbitbook.controllers;

import org.cpts422.orbitbook.services.ComplianceReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ComplianceController {

    private final ComplianceReviewService complianceReviewService;

    public ComplianceController(ComplianceReviewService complianceReviewService) {
        this.complianceReviewService = complianceReviewService;
    }

    @GetMapping({"/compliance", "/compliance/bookings"})
    public String getPendingReviews(Model model) {
        model.addAttribute("bookings", complianceReviewService.findPendingReviews());
        return "compliance";
    }

    @PostMapping("/compliance/bookings/{id}/approve")
    public String approve(@PathVariable @NonNull Long id, RedirectAttributes redirect) {
        try {
            complianceReviewService.approve(id);
            redirect.addFlashAttribute("message", "Compliance review approved.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compliance/bookings";
    }

    @PostMapping("/compliance/bookings/{id}/reject")
    public String reject(@PathVariable @NonNull Long id, RedirectAttributes redirect) {
        try {
            complianceReviewService.reject(id);
            redirect.addFlashAttribute("message", "Booking rejected and released; amount paid refunded.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compliance/bookings";
    }
}
