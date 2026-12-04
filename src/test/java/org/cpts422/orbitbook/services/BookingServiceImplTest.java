package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for BookingServiceImpl: quotes (UC-005), creating bookings (UC-006),
 * paying the balance (UC-007) and listing/filtering (UC-016).
 * The repositories and the collaborating services are mocked.
 * Cancel and rebook are in BookingServiceCancelRebookTest.
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 12);
    private static final LocalDate FAR_LAUNCH = LocalDate.of(2027, 6, 1);
    private static final Long USER_ID = 7L;
    private static final Long LAUNCH_ID = 3L;
    private static final Long BOOKING_ID = 11L;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private LaunchRepository launchRepository;

    @Mock
    private PricingService pricingService;

    @Mock
    private CancellationService cancellationService;

    @Mock
    private QuizService quizService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Launch launch(LocalDate date, double maxMass, String status) {
        Launch launch = new Launch("Falcon Test", date, maxMass);
        launch.setStatus(status);
        return launch;
    }

    private Booking existingBooking(double massKg, String status) {
        Booking booking = new Booking();
        booking.setMassKg(massKg);
        booking.setStatus(status);
        return booking;
    }

    private Booking bookingToPay(String status, ComplianceStatus compliance, LocalDate dueDate) {
        Booking booking = new Booking();
        booking.setStatus(status);
        booking.setComplianceStatus(compliance);
        booking.setBalanceDueDate(dueDate);
        booking.setTotalPrice(500_000);
        booking.setAmountPaid(100_000);
        return booking;
    }

    /** Lets createBooking succeed: the launch exists, has plenty of room, and save returns what it was given. */
    private Launch stubOpenLaunchWithRoom() {
        Launch launch = launch(FAR_LAUNCH, 1000, "SCHEDULED");
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(bookingRepository.findByLaunch(launch)).thenReturn(List.of());
        when(pricingService.calculateTotalPrice(anyDouble(), anyInt(), anyString(), anyInt(), anyBoolean(), any(LocalDate.class)))
                .thenReturn(500_000.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));
        return launch;
    }

    // ---------- UC-016 View and filter bookings ----------

    @Test
    @DisplayName("UC-016-TC-001 findAll returns every booking from the repository")
    void findAllReturnsRepositoryBookings() {
        List<Booking> bookings = List.of(new Booking(), new Booking());
        when(bookingRepository.findAll()).thenReturn(bookings);

        assertSame(bookings, bookingService.findAll());
    }

    @Test
    @DisplayName("UC-016-TC-002 findByCustomer filters by customer name")
    void findByCustomerFiltersByName() {
        List<Booking> bookings = List.of(new Booking());
        when(bookingRepository.findByCustomerName("Acme")).thenReturn(bookings);

        assertSame(bookings, bookingService.findByCustomer("Acme"));
    }

    // ---------- UC-005 Request booking quote ----------

    @Test
    @DisplayName("UC-005-TC-022 Quote passes the loyalty count and quiz discount to pricing")
    void quoteUsesLoyaltyAndQuizDiscount() {
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(true);
        when(bookingRepository.countByCustomerNameAndStatus("Acme", "COMPLETED")).thenReturn(4);
        when(pricingService.calculateTotalPrice(100, 2, "GTO", 4, true, TODAY)).thenReturn(1_365_078.75);

        double quote = bookingService.getQuote("Acme", USER_ID, 100, 2, "GTO", TODAY);

        assertEquals(1_365_078.75, quote, 0.001);
    }

    @Test
    @DisplayName("UC-005-TC-023 Quote for a visitor with no quiz discount and no history")
    void quoteForNewCustomer() {
        when(quizService.hasUnusedDiscount(null)).thenReturn(false);
        when(bookingRepository.countByCustomerNameAndStatus("Newbie", "COMPLETED")).thenReturn(0);
        when(pricingService.calculateTotalPrice(50, 1, "LEO", 0, false, TODAY)).thenReturn(500_000.0);

        assertEquals(500_000.0, bookingService.getQuote("Newbie", null, 50, 1, "LEO", TODAY), 0.001);
    }

    // ---------- UC-006 Create payload booking ----------

    @Test
    @DisplayName("UC-006-TC-001 Valid booking is saved as PENDING with a 20% deposit and due date 90 days before launch")
    void createsPendingBookingWithDeposit() {
        Launch launch = stubOpenLaunchWithRoom();
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(false);

        Booking saved = bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "leo", true, false, false, TODAY);

        assertEquals("PENDING", saved.getStatus());
        assertEquals("LEO", saved.getOrbit());
        assertEquals(500_000.0, saved.getTotalPrice(), 0.001);
        assertEquals(100_000.0, saved.getDepositAmount(), 0.001);
        assertEquals(100_000.0, saved.getAmountPaid(), 0.001);
        assertEquals(FAR_LAUNCH.minusDays(90), saved.getBalanceDueDate());
        assertEquals(TODAY, saved.getBookingDate());
        assertSame(launch, saved.getLaunch());
        assertTrue(saved.isInsured());
        assertEquals(ComplianceStatus.NOT_REQUIRED, saved.getComplianceStatus());
        assertNull(saved.getComplianceReviewDeadline());
        verify(quizService, never()).markDiscountUsed(any());
    }

    @Test
    @DisplayName("UC-006-TC-002 Export-controlled payload needs compliance review with a deadline")
    void exportControlledNeedsComplianceReview() {
        stubOpenLaunchWithRoom();
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(false);

        Booking saved = bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, true, false, TODAY);

        assertEquals(ComplianceStatus.PENDING, saved.getComplianceStatus());
        assertNotNull(saved.getComplianceReviewDeadline());
    }

    @Test
    @DisplayName("UC-006-TC-003 Hazardous payload needs compliance review with a deadline")
    void hazardousNeedsComplianceReview() {
        stubOpenLaunchWithRoom();
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(false);

        Booking saved = bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, true, TODAY);

        assertEquals(ComplianceStatus.PENDING, saved.getComplianceStatus());
        assertNotNull(saved.getComplianceReviewDeadline());
    }

    @Test
    @DisplayName("UC-006-TC-004 An unused quiz discount is applied and then marked used")
    void quizDiscountMarkedUsedAfterSave() {
        stubOpenLaunchWithRoom();
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(true);

        bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY);

        verify(quizService).markDiscountUsed(USER_ID);
    }

    @Test
    @DisplayName("UC-006-TC-005 Balance is due today when 90 days before launch has already passed")
    void balanceDueTodayWhenLaunchIsSoon() {
        Launch launch = launch(TODAY.plusDays(40), 1000, "SCHEDULED");
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(bookingRepository.findByLaunch(launch)).thenReturn(List.of());
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(false);
        when(pricingService.calculateTotalPrice(anyDouble(), anyInt(), anyString(), anyInt(), anyBoolean(), any(LocalDate.class)))
                .thenReturn(500_000.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        Booking saved = bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY);

        assertEquals(TODAY, saved.getBalanceDueDate());
    }

    @Test
    @DisplayName("UC-006-TC-006 Booking is rejected when the launch does not exist")
    void rejectsUnknownLaunch() {
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY));
        assertEquals("Launch not found", e.getMessage());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("UC-006-TC-007 Booking is rejected when the launch is scrubbed")
    void rejectsScrubbedLaunch() {
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch(FAR_LAUNCH, 1000, "SCRUBBED")));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY));
        assertEquals("This launch has been scrubbed", e.getMessage());
    }

    @Test
    @DisplayName("UC-006-TC-008 Booking is rejected when the launch date is today (not in the future)")
    void rejectsLaunchHappeningToday() {
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch(TODAY, 1000, "SCHEDULED")));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY));
        assertEquals("This launch is no longer taking bookings", e.getMessage());
    }

    @Test
    @DisplayName("UC-006-TC-009 Booking is rejected when it would exceed the mass limit; cancelled bookings do not count")
    void rejectsWhenOverCapacity() {
        Launch launch = launch(FAR_LAUNCH, 500, "SCHEDULED");
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(bookingRepository.findByLaunch(launch)).thenReturn(List.of(
                existingBooking(300, "PAID"),
                existingBooking(150, "PENDING"),
                existingBooking(400, "CANCELLED")));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY));
        assertEquals("Booking declined: only 50.0 kg of capacity left on Falcon Test", e.getMessage());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("UC-006-TC-010 Booking exactly filling the remaining capacity is accepted")
    void acceptsBookingThatExactlyFillsCapacity() {
        Launch launch = launch(FAR_LAUNCH, 500, "SCHEDULED");
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(bookingRepository.findByLaunch(launch)).thenReturn(List.of(existingBooking(400, "PAID")));
        when(quizService.hasUnusedDiscount(USER_ID)).thenReturn(false);
        when(pricingService.calculateTotalPrice(anyDouble(), anyInt(), anyString(), anyInt(), anyBoolean(), any(LocalDate.class)))
                .thenReturn(500_000.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        Booking saved = bookingService.createBooking("Acme", USER_ID, LAUNCH_ID, 100, 1, "LEO", false, false, false, TODAY);

        assertEquals("PENDING", saved.getStatus());
    }

    // ---------- UC-007 Pay booking balance ----------

    @Test
    @DisplayName("UC-007-TC-001 Paying on time pays the full price and marks the booking PAID")
    void payBalanceBeforeDueDate() {
        Booking booking = bookingToPay("PENDING", ComplianceStatus.NOT_REQUIRED, TODAY.plusDays(10));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.payBalance(BOOKING_ID, TODAY);

        assertEquals("PAID", result.getStatus());
        assertEquals(500_000.0, result.getAmountPaid(), 0.001);
    }

    @Test
    @DisplayName("UC-007-TC-002 Paying on the due date itself is still on time")
    void payBalanceOnDueDate() {
        Booking booking = bookingToPay("PENDING", ComplianceStatus.APPROVED, TODAY);
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        assertEquals("PAID", bookingService.payBalance(BOOKING_ID, TODAY).getStatus());
    }

    @Test
    @DisplayName("UC-007-TC-003 Paying after the due date cancels the booking and keeps the deposit")
    void payBalanceAfterDueDateCancels() {
        Booking booking = bookingToPay("PENDING", ComplianceStatus.NOT_REQUIRED, TODAY.minusDays(1));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        BalanceDeadlineMissedException e = assertThrows(BalanceDeadlineMissedException.class,
                () -> bookingService.payBalance(BOOKING_ID, TODAY));

        assertEquals("Balance was due 2026-11-11. The booking was cancelled and the deposit is kept.", e.getMessage());
        assertEquals("CANCELLED", booking.getStatus());
        assertEquals(0.0, booking.getRefundAmount(), 0.001);
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("UC-007-TC-004 Paying is rejected while compliance review is pending")
    void payBalanceRejectedWhilePendingCompliance() {
        Booking booking = bookingToPay("PENDING", ComplianceStatus.PENDING, TODAY.plusDays(10));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.payBalance(BOOKING_ID, TODAY));
        assertEquals("Compliance review must be approved before the balance can be paid", e.getMessage());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("UC-007-TC-005 Paying is rejected when the booking is not PENDING")
    void payBalanceRejectedWhenNotPending() {
        Booking booking = bookingToPay("PAID", ComplianceStatus.NOT_REQUIRED, TODAY.plusDays(10));
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> bookingService.payBalance(BOOKING_ID, TODAY));
        assertEquals("Only pending bookings have a balance to pay", e.getMessage());
    }

    @Test
    @DisplayName("UC-007-TC-006 Paying is rejected when the booking does not exist")
    void payBalanceRejectedForUnknownBooking() {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> bookingService.payBalance(BOOKING_ID, TODAY));
        assertEquals("Booking not found", e.getMessage());
    }
}
