package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class BookingServiceImpl implements BookingService {

    public static final int COMPLIANCE_REVIEW_DAYS = 7;
    public static final double DEPOSIT_RATE = 0.20;
    public static final int BALANCE_DUE_DAYS_BEFORE_LAUNCH = 90;
    public static final int FREE_REBOOK_DELAY_DAYS = 14;

    private BookingRepository bookingRepository;

    private LaunchRepository launchRepository;

    private PricingService pricingService;

    private CancellationService cancellationService;

    private QuizService quizService;

    public BookingServiceImpl(BookingRepository bookingRepository, LaunchRepository launchRepository,
                              PricingService pricingService, CancellationService cancellationService,
                              QuizService quizService) {
        this.bookingRepository = bookingRepository;
        this.launchRepository = launchRepository;
        this.pricingService = pricingService;
        this.cancellationService = cancellationService;
        this.quizService = quizService;
    }

    @Override
    public Iterable<Booking> findAll() {
        return bookingRepository.findAll();
    }

    @Override
    public Iterable<Booking> findByCustomer(String customerName) {
        return bookingRepository.findByCustomerName(customerName);
    }

    @Override
    public double getQuote(String customerName, Long userId, double massKg, int sizeUnits,
                           String orbit, LocalDate today) {
        // BR9: the quiz discount applies automatically when the account has an unused perfect score
        boolean quizDiscount = quizService.hasUnusedDiscount(userId);
        int completedLaunches = bookingRepository.countByCustomerNameAndStatus(customerName, "COMPLETED");
        return pricingService.calculateTotalPrice(massKg, sizeUnits, orbit, completedLaunches, quizDiscount, today);
    }

    @Override
    public Booking createBooking(String customerName, Long userId, Long launchId, double massKg, int sizeUnits,
                                 String orbit, boolean insured,
                                 boolean exportControlled, boolean hazardousMaterial, LocalDate today) {
        Launch launch = findLaunch(launchId);
        checkLaunchIsOpen(launch, today);
        checkCapacity(launch, massKg);

        boolean quizDiscount = quizService.hasUnusedDiscount(userId);
        double totalPrice = getQuote(customerName, userId, massKg, sizeUnits, orbit, today);

        Booking booking = new Booking();
        booking.setCustomerName(customerName);
        booking.setLaunch(launch);
        booking.setMassKg(massKg);
        booking.setSizeUnits(sizeUnits);
        booking.setInsured(insured);
        booking.setExportControlled(exportControlled);
        booking.setHazardousMaterial(hazardousMaterial);
        if (exportControlled || hazardousMaterial) {
            booking.setComplianceStatus(ComplianceStatus.PENDING);
            booking.setComplianceReviewDeadline(LocalDateTime.now().plusDays(COMPLIANCE_REVIEW_DAYS));
        }
        booking.setOrbit(orbit.toUpperCase());
        booking.setBookingDate(today);
        booking.setTotalPrice(totalPrice);
        setDepositAndDueDate(booking, today);
        booking.setStatus("PENDING");
        Booking saved = bookingRepository.save(booking);
        if (quizDiscount) {
            quizService.markDiscountUsed(userId);
        }
        return saved;
    }

    @Override
    public Booking payBalance(Long bookingId, LocalDate today) {
        Booking booking = findBooking(bookingId);
        if (!booking.getStatus().equals("PENDING")) {
            throw new IllegalStateException("Only pending bookings have a balance to pay");
        }
        if (booking.getComplianceStatus() == ComplianceStatus.PENDING) {
            throw new IllegalStateException("Compliance review must be approved before the balance can be paid");
        }
        // BR2: missing the balance deadline cancels the slot and the deposit is lost
        if (today.isAfter(booking.getBalanceDueDate())) {
            booking.setStatus("CANCELLED");
            booking.setRefundAmount(0);
            bookingRepository.save(booking);
            throw new IllegalStateException("Balance was due " + booking.getBalanceDueDate()
                    + ". The booking was cancelled and the deposit is kept.");
        }
        booking.setAmountPaid(booking.getTotalPrice());
        booking.setStatus("PAID");
        return bookingRepository.save(booking);
    }

    @Override
    public Booking cancelBooking(Long bookingId, LocalDate today) {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus().equals("CANCELLED") || booking.getStatus().equals("COMPLETED")) {
            throw new IllegalStateException("This booking can no longer be cancelled");
        }
        Launch launch = booking.getLaunch();
        long daysBeforeLaunch = ChronoUnit.DAYS.between(today, launch.getLaunchDate());
        double refund = cancellationService.calculateRefund(booking.getTotalPrice(), booking.getAmountPaid(),
                daysBeforeLaunch, launch.getDelayDays());
        booking.setRefundAmount(refund);
        booking.setStatus("CANCELLED");
        if (booking.getComplianceStatus() == ComplianceStatus.PENDING) {
            booking.setComplianceStatus(ComplianceStatus.CANCELLED);
        }
        booking.setComplianceReviewDeadline(null);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking rebook(Long bookingId, Long newLaunchId, LocalDate today) {
        Booking booking = findBooking(bookingId);
        // BR6: free rebooking is only offered when the launch slipped more than 14 days
        if (booking.getLaunch().getDelayDays() <= FREE_REBOOK_DELAY_DAYS) {
            throw new IllegalStateException("Free rebooking is only allowed when the launch is delayed more than "
                    + FREE_REBOOK_DELAY_DAYS + " days");
        }
        Launch newLaunch = findLaunch(newLaunchId);
        checkLaunchIsOpen(newLaunch, today);
        checkCapacity(newLaunch, booking.getMassKg());
        booking.setLaunch(newLaunch);
        return bookingRepository.save(booking);
    }

    // BR2: 20% deposit now, balance due 90 days before launch (or right away if that date has passed)
    private void setDepositAndDueDate(Booking booking, LocalDate today) {
        double deposit = Math.round(booking.getTotalPrice() * DEPOSIT_RATE * 100) / 100.0;
        booking.setDepositAmount(deposit);
        booking.setAmountPaid(deposit);
        LocalDate dueDate = booking.getLaunch().getLaunchDate().minusDays(BALANCE_DUE_DAYS_BEFORE_LAUNCH);
        if (dueDate.isBefore(today)) {
            dueDate = today;
        }
        booking.setBalanceDueDate(dueDate);
    }

    private void checkLaunchIsOpen(Launch launch, LocalDate today) {
        if (launch.getStatus().equals("SCRUBBED")) {
            throw new IllegalStateException("This launch has been scrubbed");
        }
        if (!launch.getLaunchDate().isAfter(today)) {
            throw new IllegalStateException("This launch is no longer taking bookings");
        }
    }

    // BR8: a rocket cannot go over its mass limit
    private void checkCapacity(Launch launch, double massKg) {
        double bookedMass = 0;
        for (Booking existing : bookingRepository.findByLaunch(launch)) {
            if (!existing.getStatus().equals("CANCELLED")) {
                bookedMass += existing.getMassKg();
            }
        }
        if (bookedMass + massKg > launch.getMaxMassKg()) {
            throw new IllegalStateException("Booking declined: only " + (launch.getMaxMassKg() - bookedMass)
                    + " kg of capacity left on " + launch.getName());
        }
    }

    private Launch findLaunch(Long launchId) {
        return launchRepository.findById(launchId)
                .orElseThrow(() -> new IllegalArgumentException("Launch not found"));
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }
}
