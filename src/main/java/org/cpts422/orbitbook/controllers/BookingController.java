package org.cpts422.orbitbook.controllers;

import org.cpts422.orbitbook.services.BookingService;
import org.cpts422.orbitbook.services.LaunchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class BookingController {

    private BookingService bookingService;

    private LaunchService launchService;

    public BookingController(BookingService bookingService, LaunchService launchService) {
        this.bookingService = bookingService;
        this.launchService = launchService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String getBookings(@RequestParam(required = false) String customer, Model model) {
        if (customer == null || customer.isBlank()) {
            model.addAttribute("bookings", bookingService.findAll());
        } else {
            model.addAttribute("bookings", bookingService.findByCustomer(customer));
        }
        model.addAttribute("launches", launchService.findAll());
        return "bookings";
    }

    @PostMapping("/bookings/quote")
    public String getQuote(@RequestParam String customerName, @RequestParam double massKg,
                           @RequestParam int sizeUnits, @RequestParam String orbit,
                           @RequestParam(defaultValue = "false") boolean quizDiscount,
                           RedirectAttributes redirect) {
        try {
            double quote = bookingService.getQuote(customerName, massKg, sizeUnits, orbit, quizDiscount, LocalDate.now());
            redirect.addFlashAttribute("message", "Quote for " + customerName + ": $" + String.format("%,.2f", quote));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/create")
    public String createBooking(@RequestParam String customerName, @RequestParam Long launchId,
                                @RequestParam double massKg, @RequestParam int sizeUnits,
                                @RequestParam String orbit,
                                @RequestParam(defaultValue = "false") boolean quizDiscount,
                                @RequestParam(defaultValue = "false") boolean insured,
                                @RequestParam(defaultValue = "false") boolean exportControlled,
                                @RequestParam(defaultValue = "false") boolean hazardousMaterial,
                                RedirectAttributes redirect) {
        try {
            bookingService.createBooking(customerName, launchId, massKg, sizeUnits, orbit, quizDiscount,
                    insured, exportControlled, hazardousMaterial, LocalDate.now());
            redirect.addFlashAttribute("message", "Booking created. 20% deposit charged.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/{id}/pay")
    public String payBalance(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookingService.payBalance(id, LocalDate.now());
            redirect.addFlashAttribute("message", "Balance paid.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookingService.cancelBooking(id, LocalDate.now());
            redirect.addFlashAttribute("message", "Booking cancelled.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/{id}/rebook")
    public String rebook(@PathVariable Long id, @RequestParam Long newLaunchId, RedirectAttributes redirect) {
        try {
            bookingService.rebook(id, newLaunchId, LocalDate.now());
            redirect.addFlashAttribute("message", "Booking moved to the new launch at no charge.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }
}
