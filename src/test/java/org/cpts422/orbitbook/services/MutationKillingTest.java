package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.entities.QuizResult;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.cpts422.orbitbook.repositories.QuizResultRepository;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests added specifically to kill the mutants that survived the first PIT run
 * over the service layer. Each test names the mutant it targets.
 * Note: CancellationServiceImpl's old "if (refund < 0) refund = 0" check produced an
 * equivalent mutant (refund <= 0 behaves identically), so it was rewritten as Math.max(0, ...).
 */
@ExtendWith(MockitoExtension.class)
class MutationKillingTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 12);
    private static final Long USER_ID = 7L;
    private static final Long LAUNCH_ID = 3L;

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

    @Mock
    private QuizResultRepository quizResultRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CapacityCalculator capacityCalculator;

    @Mock
    private RoleGuard roleGuard;

    // ---------- BookingServiceImpl lines 73, 75, 76, 78, 79 ----------

    @Test
    @DisplayName("Kills BookingServiceImpl:73,75,76,78,79 setCustomerName/setMassKg/setSizeUnits/setExportControlled/setHazardousMaterial removed")
    void createBookingStoresRequestFields() {
        BookingServiceImpl service = new BookingServiceImpl(bookingRepository, launchRepository,
                pricingService, cancellationService, quizService);
        Launch launch = new Launch("Falcon Test", LocalDate.of(2027, 6, 1), 1000);
        launch.setStatus("SCHEDULED");
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(bookingRepository.findByLaunch(launch)).thenReturn(List.of());
        when(pricingService.calculateTotalPrice(anyDouble(), anyInt(), anyString(), anyInt(), anyBoolean(), any(LocalDate.class)))
                .thenReturn(500_000.0);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        Booking saved = service.createBooking("Ada Lovelace", USER_ID, LAUNCH_ID, 123.5, 4, "leo",
                true, true, true, TODAY);

        assertEquals("Ada Lovelace", saved.getCustomerName());
        assertEquals(123.5, saved.getMassKg());
        assertEquals(4, saved.getSizeUnits());
        assertTrue(saved.isExportControlled());
        assertTrue(saved.isHazardousMaterial());
        assertEquals(ComplianceStatus.PENDING, saved.getComplianceStatus());
    }

    // ---------- BookingServiceImpl line 108 ----------

    @Test
    @DisplayName("Kills BookingServiceImpl:108 setRefundAmount(0) removed on a late balance payment")
    void latePaymentResetsRefundAmountToZero() {
        BookingServiceImpl service = new BookingServiceImpl(bookingRepository, launchRepository,
                pricingService, cancellationService, quizService);
        Booking booking = new Booking();
        booking.setStatus("PENDING");
        booking.setComplianceStatus(ComplianceStatus.NOT_REQUIRED);
        booking.setBalanceDueDate(TODAY.minusDays(1));
        booking.setRefundAmount(99.0);
        when(bookingRepository.findById(11L)).thenReturn(Optional.of(booking));

        BalanceDeadlineMissedException e = assertThrows(BalanceDeadlineMissedException.class,
                () -> service.payBalance(11L, TODAY));

        assertEquals("Balance was due " + TODAY.minusDays(1)
                + ". The booking was cancelled and the deposit is kept.", e.getMessage());
        assertInstanceOf(IllegalStateException.class, e);
        assertEquals("CANCELLED", booking.getStatus());
        assertEquals(0.0, booking.getRefundAmount());
    }

    // ---------- QuizServiceImpl line 105 ----------

    @Test
    @DisplayName("Kills QuizServiceImpl:105 findUser returning null: the saved result must belong to the user")
    void submitAnswersSavesResultForTheLoadedUser() {
        QuizServiceImpl service = new QuizServiceImpl(quizResultRepository, userRepository);
        User user = new User("Test User", "test@email.com", UserRole.CUSTOMER);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(quizResultRepository.existsByUserIdAndDiscountUsedTrue(USER_ID)).thenReturn(false);
        when(quizResultRepository.findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(USER_ID))
                .thenReturn(Optional.empty());

        service.submitAnswers(USER_ID, List.of(3, 5, 1, 4, 2));

        ArgumentCaptor<QuizResult> captor = ArgumentCaptor.forClass(QuizResult.class);
        verify(quizResultRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
    }

    // ---------- ManifestServiceImpl line 133 ----------

    @Test
    @DisplayName("Kills ManifestServiceImpl:133 boundary: mass used exactly equal to max is not over capacity")
    void confirmBookingAllowedWhenMassUsedEqualsMax() {
        ManifestServiceImpl service = new ManifestServiceImpl(bookingRepository, launchRepository,
                capacityCalculator, roleGuard);
        Launch launch = new Launch();
        launch.setId(10L);
        launch.setMaxMassKg(1000.0);
        launch.setStatus("SCHEDULED");
        Booking booking = new Booking();
        booking.setId(100L);
        booking.setLaunch(launch);
        booking.setManifestStatus(StatusNames.REVIEW_AWAITING);
        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(capacityCalculator.massUsedKg(10L)).thenReturn(1000.0);

        assertDoesNotThrow(() -> service.confirmBooking(1L, 100L));
        assertEquals(StatusNames.REVIEW_CONFIRMED, booking.getManifestStatus());
    }

    // ---------- LaunchStatusServiceImpl line 79 (both boundary mutants) ----------

    private LaunchStatusServiceImpl launchStatusService(Launch launch) {
        when(launchRepository.findById(LAUNCH_ID)).thenReturn(Optional.of(launch));
        when(launchRepository.save(any(Launch.class))).thenAnswer(call -> call.getArgument(0));
        return new LaunchStatusServiceImpl(launchRepository, bookingRepository, capacityCalculator, roleGuard);
    }

    @Test
    @DisplayName("Kills LaunchStatusServiceImpl:79 (days < 1 -> days <= 1): a 1-day delay is valid")
    void delayOfOneDayIsAccepted() {
        Launch launch = new Launch("Falcon Test", LocalDate.of(2027, 6, 1), 1000);
        LaunchStatusServiceImpl service = launchStatusService(launch);

        Launch result = service.delayLaunch(1L, LAUNCH_ID, 1);

        assertEquals(1, result.getDelayDays());
    }

    @Test
    @DisplayName("Kills LaunchStatusServiceImpl:79 (days > 365 -> days >= 365): a 365-day delay is valid")
    void delayOfMaximumDaysIsAccepted() {
        Launch launch = new Launch("Falcon Test", LocalDate.of(2027, 6, 1), 1000);
        LaunchStatusServiceImpl service = launchStatusService(launch);

        Launch result = service.delayLaunch(1L, LAUNCH_ID, 365);

        assertEquals(365, result.getDelayDays());
    }

    // ---------- PasswordHasher line 44 ----------

    @Test
    @DisplayName("Kills PasswordHasher:44 MessageDigest.update removed: the salt must affect the hash")
    void hashDependsOnSalt() {
        PasswordHasher hasher = new PasswordHasher();

        String[] first = hasher.hash("samePassword1").split(":");
        String[] second = hasher.hash("samePassword1").split(":");

        assertNotEquals(first[0], second[0]);
        assertNotEquals(first[1], second[1]);
        assertFalse(hasher.matches("samePassword1", first[0] + ":" + second[1]));
    }

    @Test
    @DisplayName("Kills CancellationServiceImpl:38 refund boundary: a refund of exactly 0 and a negative refund both return 0")
    void refundIsZeroAtAndBelowTheDepositBoundary() {
        CancellationServiceImpl service = new CancellationServiceImpl();

        // fee 10% of 200 = 20, deposit 20% of 1000 = 200, so amount kept equals amount paid
        assertEquals(0.0, service.calculateRefund(1000, 200, 200, 0));
        // amount paid is below the deposit, so the raw refund is negative
        assertEquals(0.0, service.calculateRefund(1000, 100, 200, 0));
        // one dollar above the deposit refunds that dollar
        assertEquals(1.0, service.calculateRefund(1000, 201, 200, 0));
    }
}
